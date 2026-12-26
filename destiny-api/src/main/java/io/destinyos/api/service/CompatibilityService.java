package io.destinyos.api.service;

import io.destinyos.api.dto.AstrologyRequest;
import io.destinyos.api.dto.BaziRequest;
import io.destinyos.api.dto.CompatibilityRequest;
import io.destinyos.api.dto.CompatibilityRequest.Person;
import io.destinyos.api.dto.CompatibilityResponse;
import io.destinyos.api.dto.FengShuiRequest;
import io.destinyos.api.dto.NumerologyRequest;
import io.destinyos.api.dto.PartnerSearchResponse;
import io.destinyos.api.dto.PartnerSearchResponse.Passage;
import io.destinyos.api.dto.PartnerSearchResponse.Year;
import io.destinyos.api.dto.ScenarioRunRequest;
import io.destinyos.api.dto.ZiweiRequest;
import io.destinyos.core.context.BirthTimePrecision;
import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.version.MethodologyVersions;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.execution.EngineTask;
import io.destinyos.scenario.ScenarioEngine;
import io.destinyos.scenario.ScenarioType;
import io.destinyos.scenario.compat.Compatibility;
import io.destinyos.scenario.compat.Compatibility.Aspect;
import io.destinyos.scenario.compat.Compatibility.Party;
import io.destinyos.scenario.compat.Compatibility.Relation;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.stream.IntStream;

/**
 * Compares two people, and lists the birth years that suit one.
 *
 * <p>Nothing here is recorded: the second person did not ask to be stored, so
 * their birth details live only as long as the request.
 */
@Service
public class CompatibilityService {

    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");
    private static final int ADULT = 18;
    private static final int NAME_MAX = 40;
    /** Planet signs do not depend on the birthplace; only the houses do, and those are not read. */
    private static final double HANOI_LATITUDE = 21.03;
    private static final double HANOI_LONGITUDE = 105.85;

    /** Where a person's own reading speaks about this kind of person. */
    private static final Map<Relation, Set<String>> TOPICS = Map.of(
            Relation.FRIEND, Set.of("BAN_BE", "NGUOI_NEN_GAN"),
            Relation.LOVER, Set.of("CACH_YEU", "BAN_DOI"),
            Relation.SPOUSE, Set.of("BAN_DOI", "XUNG_DOT"),
            Relation.COLLEAGUE, Set.of("CACH_LAM", "BAN_BE"),
            Relation.MENTOR, Set.of("QUY_NHAN", "NGUOI_NEN_GAN"),
            Relation.CHILD, Set.of("CON_CAI"),
            Relation.PARENT, Set.of("CHA_ME"));
    /** What the first person is to the second. A mentor's side is read as a colleague's. */
    private static final Map<Relation, Relation> BACK = Map.of(Relation.CHILD, Relation.PARENT,
            Relation.PARENT, Relation.CHILD, Relation.MENTOR, Relation.COLLEAGUE);
    /** Birth years searched, counted from the asker's own. */
    private static final Map<Relation, int[]> SPAN = Map.of(
            Relation.FRIEND, new int[] {-12, 12}, Relation.LOVER, new int[] {-12, 12},
            Relation.SPOUSE, new int[] {-12, 12}, Relation.COLLEAGUE, new int[] {-15, 15},
            Relation.MENTOR, new int[] {-30, 5}, Relation.CHILD, new int[] {18, 45},
            Relation.PARENT, new int[] {-45, -18});
    /** How far ahead a child's birth year may be looked up. */
    private static final int YEARS_AHEAD = 10;

    private final ScenarioEngine scenarioEngine;
    private final EngineTaskFactoryRegistry taskFactories;

    public CompatibilityService(ScenarioEngine scenarioEngine, EngineTaskFactoryRegistry taskFactories) {
        this.scenarioEngine = scenarioEngine;
        this.taskFactories = taskFactories;
    }

    public CompatibilityResponse compare(CompatibilityRequest request) {
        Relation relation = relation(request.relation());
        Party first = party(request.first(), "Người thứ nhất", relation);
        Party second = party(request.second(), "Người thứ hai", relation);
        return new CompatibilityResponse(Compatibility.read(relation, first, second),
                List.of(new CompatibilityResponse.Own(first.name(), passages(first, relation)),
                        new CompatibilityResponse.Own(second.name(), passages(second, BACK.getOrDefault(relation, relation)))));
    }

    public PartnerSearchResponse search(CompatibilityRequest request) {
        Relation relation = relation(request.relation());
        Party me = party(request.first(), "Bạn", relation);
        LocalDate today = LocalDate.now(VIETNAM);
        if (relation != Relation.PARENT && request.first().birthDate().plusYears(ADULT).isAfter(today)) {
            throw new IllegalArgumentException("Tìm người hợp chỉ dành cho người đủ 18 tuổi. "
                    + "Bạn vẫn xem được hai người cụ thể, hoặc tìm theo chủ đề cha mẹ.");
        }
        String partnerGender = gender(request.partnerGender(), "Người cần tìm");
        int own = Compatibility.lunarYear(me);
        // Nobody under eighteen is ever suggested, except as the asker's own child.
        int[] span = SPAN.get(relation);
        int last = Math.min(own + span[1],
                today.getYear() + (relation == Relation.CHILD ? YEARS_AHEAD : -ADULT - 1));
        List<Year> years = IntStream.rangeClosed(own + span[0], last).mapToObj(year -> {
            // Mid-year, where Tết and Lập Xuân agree on the year whichever region's clock is used.
            Party other = new Party("người sinh năm " + year, run(new ScenarioRunRequest(null, null, null, null,
                    new FengShuiRequest(LocalDate.of(year, 7, 1), null, partnerGender, "SOUTH", null, null),
                    null, null, null)));
            return new Year(year, Compatibility.yearName(year), Compatibility.branchOf(year).name(),
                    Compatibility.byYear(relation, me, other));
        }).sorted(Comparator.comparingInt((Year y) -> -y.aspects().stream().mapToInt(Aspect::lean).sum())
                .thenComparingInt(y -> Math.abs(y.year() - own))).toList();
        return new PartnerSearchResponse(Compatibility.topicLine(relation), Compatibility.lookFor(me),
                passages(me, relation), years);
    }

    private Party party(Person person, String who, Relation relation) {
        if (person == null || person.birthDate() == null) {
            throw new IllegalArgumentException(who + ": cần ngày sinh.");
        }
        LocalDate today = LocalDate.now(VIETNAM);
        LocalDate born = person.birthDate();
        if (born.getYear() < 1900 || born.isAfter(today)) {
            throw new IllegalArgumentException(who + ": ngày sinh phải từ năm 1900 đến hôm nay.");
        }
        if ((relation == Relation.LOVER || relation == Relation.SPOUSE) && born.plusYears(ADULT).isAfter(today)) {
            throw new IllegalArgumentException("Xem người yêu, vợ chồng chỉ dành cho người đủ 18 tuổi.");
        }
        String gender = gender(person.gender(), who);
        String name = person.name() == null || person.name().isBlank() ? who : person.name().strip();
        if (name.length() > NAME_MAX) {
            throw new IllegalArgumentException(who + ": tên gọi dài tối đa " + NAME_MAX + " ký tự.");
        }
        // Only the Life Path is read, and that comes from the date; the name is there because the engine asks for one.
        String region = person.region();
        Party party = new Party(name, run(new ScenarioRunRequest(null,
                new NumerologyRequest("An", born), null,
                new BaziRequest(born, person.birthTime(), region, null, gender),
                new FengShuiRequest(born, person.birthTime(), gender, region, null, null),
                person.birthTime() == null ? null
                        : new AstrologyRequest(born, person.birthTime(), HANOI_LATITUDE, HANOI_LONGITUDE),
                null,
                person.birthTime() == null ? null : new ZiweiRequest(born, person.birthTime(), gender, region, null))));
        if (!Compatibility.hasYear(party)) {
            throw new IllegalArgumentException(who + ": sinh từ 1955 đến 1975 thì chọn thêm miền Bắc hay miền Nam, "
                    + "vì hai miền khi ấy dùng giờ khác nhau.");
        }
        return party;
    }

    private List<Evidence> run(ScenarioRunRequest request) {
        Map<String, EngineTask<?, ?>> tasks = new LinkedHashMap<>();
        taskFactories.all().forEach((id, factory) -> factory.createTask(request).ifPresent(task -> tasks.put(id, task)));
        CalculationContext context = new CalculationContext("compat-" + UUID.randomUUID(), null,
                new MethodologyVersions("1.0", "1.0", "1.0", null), VIETNAM, Locale.forLanguageTag("vi-VN"),
                null, Instant.now(), null, null, BirthTimePrecision.UNKNOWN, List.of());
        return scenarioEngine.run(ScenarioType.LIFE_READING, tasks, context).execution()
                .flatMap(exec -> exec.result().evidence());
    }

    /** The person's own reading on this relation. Tử Vi's volume-only part is a list of small stars, left out here. */
    private static List<Passage> passages(Party person, Relation relation) {
        Set<String> topics = TOPICS.get(relation);
        List<Passage> out = new ArrayList<>();
        for (Evidence e : person.evidence()) {
            if (e.ruleId().endsWith("_READING") && Set.of("BAZI", "ZIWEI").contains(e.engine())
                    && e.fact().get("sections") instanceof List<?> sections) {
                for (Object section : sections) {
                    if (section instanceof Map<?, ?> s && topics.contains(String.valueOf(s.get("topic")))
                            && (s.get("deep") == null || e.engine().equals("BAZI"))) {
                        out.add(new Passage(String.valueOf(s.get("title")), String.valueOf(s.get("text"))));
                    }
                }
            }
        }
        return out;
    }

    private static Relation relation(String relation) {
        return Arrays.stream(Relation.values()).filter(r -> r.name().equals(relation)).findFirst()
                .orElseThrow(() -> new IllegalArgumentException("Chọn người kia là ai với bạn."));
    }

    private static String gender(String gender, String who) {
        if (gender == null || !Set.of("MALE", "FEMALE").contains(gender)) {
            throw new IllegalArgumentException(who + ": cần chọn giới tính, vì cung phi tính theo giới tính.");
        }
        return gender;
    }
}
