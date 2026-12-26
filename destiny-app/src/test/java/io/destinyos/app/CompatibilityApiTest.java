package io.destinyos.app;

import io.destinyos.api.dto.CompatibilityRequest;
import io.destinyos.api.dto.CompatibilityRequest.Person;
import io.destinyos.api.service.CompatibilityService;
import io.destinyos.persistence.calculation.CalculationRepository;
import io.destinyos.scenario.compat.Compatibility.Aspect;
import io.destinyos.scenario.compat.Compatibility.Relation;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.test.context.ActiveProfiles;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Map;
import java.util.Random;
import java.util.TreeMap;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

/** Two real charts compared through the whole application. */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@ActiveProfiles("test")
class CompatibilityApiTest {

    @Autowired
    private TestRestTemplate rest;
    @Autowired
    private CompatibilityService service;
    @Autowired
    private CalculationRepository calculations;

    private static final Person AN = new Person("An", LocalDate.of(1990, 5, 20), LocalTime.of(9, 30), "MALE", null);
    private static final Person BINH = new Person("Bình", LocalDate.of(1992, 8, 15), LocalTime.of(14, 0), "FEMALE", null);

    @Test
    @DisplayName("Two people with birth times get every aspect, the same whoever is named first, and nothing is stored")
    void comparesTwoPeople() {
        long before = calculations.count();
        for (String relation : List.of("FRIEND", "LOVER", "SPOUSE", "COLLEAGUE")) {
            var one = service.compare(new CompatibilityRequest(relation, AN, BINH, null));
            var two = service.compare(new CompatibilityRequest(relation, BINH, AN, null));
            assertThat(one.result().aspects()).extracting(Aspect::id).containsExactly("TUOI", "MENH", "CUNG_PHI",
                    "NHAT_CHU", "CHI_NGAY", "BU_KHUYET", "SO_CHU_DAO", "SUN", "MOON", "MERCURY", "VENUS", "MARS");
            assertThat(two.result().aspects()).extracting(Aspect::lean)
                    .isEqualTo(one.result().aspects().stream().map(Aspect::lean).toList());
            assertThat(two.result().headline()).isEqualTo(one.result().headline());
            assertThat(one.own()).allSatisfy(o -> assertThat(o.readings()).isNotEmpty());
            assertThat(one.toString()).doesNotContain("{").doesNotContain("null");
        }
        assertThat(calculations.count()).isEqualTo(before);
    }

    @Test
    @DisplayName("Every relation answers in its own words, reads its focus and quotes both people's readings")
    void everyRelation() {
        var summaries = new java.util.HashSet<String>();
        for (Relation relation : Relation.values()) {
            var answer = service.compare(new CompatibilityRequest(relation.name(), AN, BINH, null));
            assertThat(answer.result().aspects()).extracting(Aspect::id).containsAll(answer.result().focus());
            assertThat(answer.own()).allSatisfy(o -> assertThat(o.readings()).as(relation.name()).isNotEmpty());
            summaries.add(answer.result().topic());
            var found = service.search(new CompatibilityRequest(relation.name(), AN, null, "FEMALE"));
            assertThat(found.years()).as(relation.name()).hasSizeGreaterThan(15);
            assertThat(found.readings()).as(relation.name()).isNotEmpty();
        }
        assertThat(summaries).hasSize(Relation.values().length);
    }

    @Test
    @DisplayName("A mentor is someone who feeds the asker, so the two directions differ")
    void mentorHasADirection() {
        // Bản mệnh: 1990 Thổ feeds 1992 Kim.
        assertThat(menhLean("MENTOR", BINH, AN)).isEqualTo(1);
        assertThat(menhLean("MENTOR", AN, BINH)).isZero();
        assertThat(menhLean("FRIEND", AN, BINH)).isEqualTo(1);
    }

    private int menhLean(String relation, Person first, Person second) {
        return service.compare(new CompatibilityRequest(relation, first, second, null)).result().aspects().stream()
                .filter(a -> a.id().equals("MENH")).findFirst().orElseThrow().lean();
    }

    @Test
    @DisplayName("Without a birth time the planets are left out and the answer says so")
    void withoutBirthTime() {
        var result = service.compare(new CompatibilityRequest("LOVER", AN,
                new Person("Bình", BINH.birthDate(), null, "FEMALE", null), null)).result();
        assertThat(result.aspects()).extracting(Aspect::id).contains("TUOI", "NHAT_CHU").doesNotContain("MOON");
        assertThat(result.missing()).anyMatch(m -> m.startsWith("Chiêm tinh"));
    }

    @Test
    @DisplayName("The search ranks years by match and never offers anyone under eighteen")
    void searchesYears() {
        var found = service.search(new CompatibilityRequest("LOVER",
                new Person("An", LocalDate.now().minusYears(20), null, "MALE", null), null, "FEMALE"));
        assertThat(found.years()).isNotEmpty()
                .allSatisfy(y -> assertThat(y.year()).isLessThan(LocalDate.now().getYear() - 18));
        assertThat(found.years()).extracting(y -> -y.aspects().stream().mapToInt(Aspect::lean).sum()).isSorted();
        assertThat(found.traits()).extracting("title").contains("Tuổi con giáp", "Cung phi", "Số Chủ Đạo");
        assertThat(found.readings()).isNotEmpty();
    }

    @Test
    @DisplayName("Minors, missing gender and unknown relations are refused in Vietnamese")
    void refusals() {
        var child = new Person("Bé", LocalDate.now().minusYears(17), null, "FEMALE", null);
        assertThatThrownBy(() -> service.compare(new CompatibilityRequest("LOVER", AN, child, null)))
                .hasMessageContaining("18 tuổi");
        assertThatThrownBy(() -> service.search(new CompatibilityRequest("LOVER", child, null, "MALE")))
                .hasMessageContaining("18 tuổi");
        assertThatThrownBy(() -> service.compare(new CompatibilityRequest("LOVER", AN,
                new Person("Tư", LocalDate.of(1969, 3, 1), null, "FEMALE", null), null))).hasMessageContaining("miền");
        assertThatThrownBy(() -> service.search(new CompatibilityRequest("FRIEND", child, null, "MALE")))
                .hasMessageContaining("18 tuổi");
        assertThat(service.compare(new CompatibilityRequest("CHILD", AN, child, null)).result().aspects()).isNotEmpty();
        var response = rest.postForEntity("/api/v1/compatibility",
                new CompatibilityRequest("LOVER", AN, new Person("Bình", BINH.birthDate(), null, null, null), null), Map.class);
        assertThat(response.getStatusCode().value()).isEqualTo(400);
        assertThat(String.valueOf(response.getBody().get("message"))).contains("giới tính");
        assertThatThrownBy(() -> service.compare(new CompatibilityRequest(null, AN, BINH, null)))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    @DisplayName("Across random pairs every verdict occurs and none swallows the rest")
    void verdictsAreSpread() {
        var random = new Random(7);
        var seen = new TreeMap<String, Integer>();
        var nets = new TreeMap<Integer, Integer>();
        int pairs = 150;
        for (int i = 0; i < pairs; i++) {
            var result = service.compare(new CompatibilityRequest("LOVER", someone(random), someone(random), null)).result();
            seen.merge(result.headline(), 1, Integer::sum);
            nets.merge(result.aspects().stream().mapToInt(Aspect::lean).sum(), 1, Integer::sum);
        }
        System.out.println("VERDICTS " + seen + nets);
        assertThat(seen).hasSize(4).allSatisfy((k, n) -> assertThat(n).isBetween(pairs / 20, pairs / 2));
    }

    private static Person someone(Random random) {
        return new Person("X", LocalDate.of(1960, 1, 1).plusDays(random.nextInt(16_000)),
                LocalTime.of(random.nextInt(24), 15), random.nextBoolean() ? "MALE" : "FEMALE", random.nextBoolean() ? "NORTH" : "SOUTH");
    }
}
