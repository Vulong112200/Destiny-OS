package io.destinyos.scenario.compat;

import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.HeavenlyStem;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.i18n.VietnameseLabels;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import java.util.stream.Stream;

/**
 * Compares two people from the evidence their own charts already produced.
 *
 * <p>Reads facts only and never an engine, so each system still computes one
 * chart at a time. There is no percentage: every aspect says which way it
 * leans, and the result counts them, all with the same weight.
 *
 * <p>Between two branches only Lục Hợp, Tam Hợp and Lục Xung are read. Hình and
 * Hại stay out while research item R20 is open.
 */
public final class Compatibility {

    /**
     * What the first person wants the second to be. The voice picks the wording; the
     * focus lists the aspects to read first, an editorial choice and not a tradition.
     */
    public enum Relation {
        FRIEND("friend", "SO_CHU_DAO", "MERCURY", "TUOI"),
        LOVER("love", "NHAT_CHU", "VENUS", "MOON"),
        SPOUSE("love", "CHI_NGAY", "CUNG_PHI", "TUOI"),
        COLLEAGUE("work", "MERCURY", "MARS", "BU_KHUYET"),
        MENTOR("mentor", "BU_KHUYET", "NHAT_CHU", "MENH"),
        CHILD("family", "TUOI", "MENH", "MOON"),
        PARENT("family", "TUOI", "MENH", "MOON");

        private final String voice;
        private final List<String> focus;

        Relation(String voice, String... focus) {
            this.voice = voice;
            this.focus = List.of(focus);
        }
    }

    /** One person: what to call them, and the evidence of their charts. */
    public record Party(String name, List<Evidence> evidence) {
    }

    /**
     * @param outcome the traditional name of what the two sides make, e.g. "Lục Hợp"
     * @param lean    1 with, 0 neither, -1 needs care
     */
    public record Aspect(String id, String system, String title, String first, String second,
                         String outcome, int lean, List<String> text) {
    }

    /**
     * @param focus the aspects this relation is read by first
     * @param topic why those come first
     */
    public record Result(String headline, String summary, String topic, List<String> focus,
                         List<Aspect> aspects, List<String> missing) {
    }

    /** What to look for in someone else, read off one chart. */
    public record Trait(String title, String value) {
    }

    static final ContentTable CONTENT = ContentTable.load(Compatibility.class, "/content/tuong-hop.txt");

    /** Direction each trigram owns, the key into the other person's table of eight. */
    private static final Map<String, String> SEAT = Map.of("KHAM", "NORTH", "KHON", "SOUTHWEST", "CHAN", "EAST",
            "TON", "SOUTHEAST", "KIEN", "NORTHWEST", "DOAI", "WEST", "CAN", "NORTHEAST", "LY", "SOUTH");
    private static final Set<String> GOOD_STARS = Set.of("SINH_KHI", "DIEN_NIEN", "THIEN_Y", "PHUC_VI");
    private static final List<String> SIGNS = List.of("ARIES", "TAURUS", "GEMINI", "CANCER", "LEO", "VIRGO",
            "LIBRA", "SCORPIO", "SAGITTARIUS", "CAPRICORN", "AQUARIUS", "PISCES");
    private static final Map<String, String> PLANETS = Map.of("SUN", "Điều làm hai người sống", "MOON", "Lúc buồn",
            "MERCURY", "Khi nói chuyện", "VENUS", "Cách quý mến", "MARS", "Khi làm và khi giận");
    /** An element this large a share of the chart is one the person can lend. */
    private static final double THICK = 0.25;

    private Compatibility() {
    }

    public static Result read(Relation relation, Party a, Party b) {
        List<Aspect> aspects = new ArrayList<>(byYear(relation, a, b));
        List<String> missing = new ArrayList<>();
        for (Party p : List.of(a, b)) {
            if (fact(p, "FENGSHUI_BAT_TRACH_DIRECTIONS") == null) {
                missing.add("Cung phi: " + p.name() + " sinh giữa Tết và Lập Xuân, hai cách đổi năm cho hai cung khác nhau.");
            }
            if (needs(p) == null) {
                missing.add("Ngũ Hành cần thêm của " + p.name() + ": lá số này chưa kết luận được Dụng Thần.");
            }
        }
        dayPillars(relation, a, b, aspects);
        lending(relation, a, b, aspects);
        numbers(a, b, aspects);
        if (fact(a, "ASTROLOGY_SUN") != null && fact(b, "ASTROLOGY_SUN") != null) {
            for (String planet : List.of("SUN", "MOON", "MERCURY", "VENUS", "MARS")) {
                aspects.add(planet(planet, a, b));
            }
        } else {
            missing.add("Chiêm tinh: cần giờ sinh của cả hai người.");
        }

        // Cut so that random pairs fall into all four; see CompatibilityApiTest.
        int net = aspects.stream().mapToInt(Aspect::lean).sum();
        String level = net >= 5 ? "MANH" : net >= 2 ? "THUAN" : net >= -1 ? "CAN" : "KHO";
        return new Result(CONTENT.get("ket." + level),
                fill(CONTENT.get("ket." + level + suffix(relation)), names(a, b)),
                topicLine(relation), relation.focus, aspects, missing);
    }

    /** The part a birth year and gender settle: tuổi, bản mệnh, cung phi. */
    public static List<Aspect> byYear(Relation relation, Party a, Party b) {
        List<Aspect> out = new ArrayList<>();
        int yearA = lunarYear(a);
        int yearB = lunarYear(b);
        EarthlyBranch branchA = branchOf(yearA);
        EarthlyBranch branchB = branchOf(yearB);
        String pair = branchPair(branchA, branchB);
        out.add(aspect("TUOI", "Tuổi", "Tuổi với tuổi", yearName(yearA), yearName(yearB), PAIR_NAMES.get(pair),
                PAIR_LEANS.get(pair), relation, "tuoi." + pair, names(a, b)));

        out.add(elements("MENH", "Bản mệnh", "Mệnh với mệnh", "menh", napAm(yearA), napAm(yearB), a, b, relation,
                "Mệnh " + label(napAm(yearA)), "Mệnh " + label(napAm(yearB))));

        Map<String, Object> directions = fact(a, "FENGSHUI_BAT_TRACH_DIRECTIONS");
        if (directions != null && fact(b, "FENGSHUI_BAT_TRACH_DIRECTIONS") != null) {
            String star = String.valueOf(directions.get(SEAT.get(trigram(b))));
            out.add(aspect("CUNG_PHI", "Cung phi", "Cung phi gặp cung phi", "Cung " + TRIGRAM_NAMES.get(trigram(a)),
                    "Cung " + TRIGRAM_NAMES.get(trigram(b)), STAR_NAMES.get(star), GOOD_STARS.contains(star) ? 1 : -1,
                    relation, "cung." + star, names(a, b)));
        }
        return out;
    }

    public static String topicLine(Relation relation) {
        return CONTENT.get("chude." + relation);
    }

    /** Whether the birth year could be settled, without which nothing here can be read. */
    public static boolean hasYear(Party p) {
        return fact(p, "FENGSHUI_KUA_NUMBER") != null;
    }

    /** Lunar year of birth, counted from Tết. */
    public static int lunarYear(Party p) {
        return ((Number) fact(p, "FENGSHUI_KUA_NUMBER").get("tetYear")).intValue();
    }

    public static String yearName(int year) {
        return VietnameseLabels.of(HeavenlyStem.fromIndex(Math.floorMod(year - 4, 10) + 1)) + " "
                + VietnameseLabels.of(branchOf(year));
    }

    public static EarthlyBranch branchOf(int year) {
        return EarthlyBranch.fromIndex(Math.floorMod(year - 4, 12) + 1);
    }

    /** Traits the tables call a match for this chart. */
    public static List<Trait> lookFor(Party me) {
        List<Trait> out = new ArrayList<>();
        EarthlyBranch year = branchOf(lunarYear(me));
        out.add(new Trait("Tuổi con giáp", matching(year)));
        if (fact(me, "FENGSHUI_BAT_TRACH_DIRECTIONS") instanceof Map<String, Object> directions) {
            out.add(new Trait("Cung phi", SEAT.keySet().stream()
                    .filter(t -> GOOD_STARS.contains(String.valueOf(directions.get(SEAT.get(t)))))
                    .map(TRIGRAM_NAMES::get).sorted().collect(Collectors.joining(", "))));
        }
        Map<String, Object> day = fact(me, "BAZI_PILLAR_DAY");
        if (day != null) {
            HeavenlyStem stem = HeavenlyStem.valueOf(String.valueOf(day.get("stem")));
            HeavenlyStem partner = HeavenlyStem.fromIndex((stem.index() + 4) % 10 + 1);
            out.add(new Trait("Nhật Chủ", VietnameseLabels.of(partner) + " " + label(partner.element())
                    + ", Ngũ Hợp với " + VietnameseLabels.of(stem) + " của bạn"));
            out.add(new Trait("Chi ngày sinh", matching(EarthlyBranch.valueOf(String.valueOf(day.get("branch"))))));
        }
        if (needs(me) != null) {
            out.add(new Trait("Ngũ Hành", "Lá số dày " + label(needs(me)) + ", hành bạn đang cần"));
        }
        int n = lifePath(me);
        out.add(new Trait("Số Chủ Đạo", IntStream.rangeClosed(1, 9).filter(o -> triad(o) == triad(n))
                .mapToObj(String::valueOf).collect(Collectors.joining(", "))));
        return out;
    }

    private static void dayPillars(Relation relation, Party a, Party b, List<Aspect> out) {
        Map<String, Object> dayA = fact(a, "BAZI_PILLAR_DAY");
        Map<String, Object> dayB = fact(b, "BAZI_PILLAR_DAY");
        if (dayA == null || dayB == null) {
            return;
        }
        HeavenlyStem stemA = HeavenlyStem.valueOf(String.valueOf(dayA.get("stem")));
        HeavenlyStem stemB = HeavenlyStem.valueOf(String.valueOf(dayB.get("stem")));
        String nameA = VietnameseLabels.of(stemA) + " " + label(stemA.element());
        String nameB = VietnameseLabels.of(stemB) + " " + label(stemB.element());
        // Ngũ Hợp pairs the stems five apart, which would otherwise read as khắc.
        out.add(Math.abs(stemA.index() - stemB.index()) == 5
                ? aspect("NHAT_CHU", "Bát Tự", "Nhật Chủ gặp Nhật Chủ", nameA, nameB, "Ngũ Hợp", 1, relation, "can.HOP",
                        names(a, b, "ca", nameA, "cb", nameB))
                : elements("NHAT_CHU", "Bát Tự", "Nhật Chủ gặp Nhật Chủ", "can", stemA.element(), stemB.element(), a, b,
                        relation, nameA, nameB));

        EarthlyBranch branchA = EarthlyBranch.valueOf(String.valueOf(dayA.get("branch")));
        EarthlyBranch branchB = EarthlyBranch.valueOf(String.valueOf(dayB.get("branch")));
        String pair = branchPair(branchA, branchB);
        out.add(aspect("CHI_NGAY", "Bát Tự", relation.voice.equals("love") ? "Cung phối ngẫu" : "Nếp sống hằng ngày",
                "Ngày " + VietnameseLabels.of(branchA), "Ngày " + VietnameseLabels.of(branchB),
                PAIR_NAMES.get(pair), PAIR_LEANS.get(pair), relation, "chi." + pair, names(a, b)));
    }

    /** Whether each chart is thick in what the other one is short of. */
    private static void lending(Relation relation, Party a, Party b, List<Aspect> out) {
        List<String> text = new ArrayList<>();
        int sum = 0;
        Party[][] sides = relation == Relation.MENTOR ? new Party[][] {{a, b}} : new Party[][] {{a, b}, {b, a}};
        for (Party[] side : sides) {
            FiveElement need = needs(side[0]);
            Set<String> thick = thick(side[1]);
            if (need == null || thick.isEmpty()) {
                continue;
            }
            Object avoid = fact(side[0], "BAZI_DUNG_THAN").get("kyThan");
            String key = thick.contains(need.name()) ? "GIUP"
                    : avoid instanceof List<?> list
                    && list.stream().map(String::valueOf).collect(Collectors.toSet()).containsAll(thick) ? "NGUOC" : "VUA";
            sum += key.equals("GIUP") ? 1 : key.equals("NGUOC") ? -1 : 0;
            text.add(fill(CONTENT.get("bu." + key), "can", side[0].name(), "co", side[1].name(), "hanh", label(need)));
        }
        if (text.isEmpty()) {
            return;
        }
        int lean = Integer.signum(sum);
        String tone = lean > 0 ? "THUAN" : lean < 0 ? "NANG" : "LUNG";
        text.add(fill(CONTENT.get("bu." + tone + suffix(relation)), names(a, b)));
        out.add(new Aspect("BU_KHUYET", "Ngũ Hành", "Người này có thứ người kia cần không", needName(a), needName(b),
                lean > 0 ? "Bù nhau" : lean < 0 ? "Dồn thêm" : "Bù một phần", lean, text));
    }

    private static void numbers(Party a, Party b, List<Aspect> out) {
        int x = lifePath(a);
        int y = lifePath(b);
        boolean same = triad(x) == triad(y);
        out.add(new Aspect("SO_CHU_DAO", "Thần số học", "Hai Số Chủ Đạo", "Số " + x, "Số " + y,
                same ? "Cùng nhóm" : "Khác nhóm", same ? 1 : 0,
                List.of(CONTENT.get("so." + Math.min(x, y) + "_" + Math.max(x, y)))));
    }

    private static Aspect planet(String planet, Party a, Party b) {
        String signA = String.valueOf(fact(a, "ASTROLOGY_" + planet).get("sign"));
        String signB = String.valueOf(fact(b, "ASTROLOGY_" + planet).get("sign"));
        // Signs run Lửa, Đất, Khí, Nước; two steps apart are the pairs that feed each other.
        int apart = Math.abs(SIGNS.indexOf(signA) % 4 - SIGNS.indexOf(signB) % 4);
        String key = apart == 0 ? "CUNG" : apart == 2 ? "HOP" : "KHAC";
        String nameA = SIGN_NAMES.get(signA);
        String nameB = SIGN_NAMES.get(signB);
        return new Aspect(planet, "Chiêm tinh", PLANETS.get(planet), nameA, nameB,
                apart == 0 ? "Cùng nguyên tố" : apart == 2 ? "Nguyên tố hợp" : "Nguyên tố khác",
                apart == 0 || apart == 2 ? 1 : -1,
                List.of(fill(CONTENT.get("sao." + planet + "." + key), "ka", nameA, "kb", nameB)));
    }

    private static Aspect elements(String id, String system, String title, String key, FiveElement x, FiveElement y,
                                   Party a, Party b, Relation relation, String first, String second) {
        boolean aLeads = x.generates() == y || x.controls() == y;
        Party from = aLeads || x == y ? a : b;
        Party to = from == a ? b : a;
        FiveElement lead = from == a ? x : y;
        FiveElement other = from == a ? y : x;
        boolean feeds = lead.generates() == other;
        String outcome = x == y ? "Cùng hành" : label(lead) + (feeds ? " sinh " : " khắc ") + label(other);
        String kind = x == y ? (key.equals("menh") ? "HOA" : "CUNG") : feeds ? "SINH" : "KHAC";
        // A mentor lifts the asker; the asker lifting the mentor is kind, but not what was asked.
        int lean = x == y || (feeds && relation == Relation.MENTOR && from == a) ? 0 : feeds ? 1 : -1;
        return aspect(id, system, title, first, second, outcome, lean, relation, key + "." + kind,
                names(a, b, "cho", from.name(), "nhan", to.name(), "hcho", label(lead), "hnhan", label(other)));
    }

    private static Aspect aspect(String id, String system, String title, String first, String second, String outcome,
                                 int lean, Relation relation, String key, String[] names) {
        return new Aspect(id, system, title, first, second, outcome, lean,
                List.of(fill(CONTENT.get(key), names), fill(CONTENT.get(key + suffix(relation)), names)));
    }

    private static String[] names(Party a, Party b, String... more) {
        return Stream.concat(Stream.of("a", a.name(), "b", b.name()), Stream.of(more)).toArray(String[]::new);
    }

    static String branchPair(EarthlyBranch a, EarthlyBranch b) {
        int apart = Math.abs(a.index() - b.index());
        // The six Lục Hợp pairs (Tý-Sửu, Dần-Hợi, Mão-Tuất, ...) are those whose places add up to 3 or 15.
        return apart == 0 ? "CUNG"
                : apart == 6 ? "LUC_XUNG"
                : (a.index() + b.index()) % 12 == 3 ? "LUC_HOP"
                : apart % 4 == 0 ? "TAM_HOP" : "BINH";
    }

    /** Bản mệnh of a lunar year: the usual shortcut that adds a value for the stem and one for the branch. */
    static FiveElement napAm(int year) {
        int stem = Math.floorMod(year - 4, 10) / 2 + 1;
        int branch = Math.floorMod(year - 4, 12) / 2 % 3;
        return List.of(FiveElement.METAL, FiveElement.WATER, FiveElement.FIRE, FiveElement.EARTH, FiveElement.WOOD)
                .get((stem + branch - 1) % 5);
    }

    private static String matching(EarthlyBranch mine) {
        return java.util.Arrays.stream(EarthlyBranch.values())
                .filter(o -> PAIR_LEANS.get(branchPair(mine, o)) > 0)
                .map(o -> VietnameseLabels.of(o) + (branchPair(mine, o).equals("LUC_HOP") ? " (Lục Hợp)" : " (Tam Hợp)"))
                .collect(Collectors.joining(", "));
    }

    private static int lifePath(Party p) {
        int n = ((Number) fact(p, "NUMEROLOGY_LIFE_PATH").get("value")).intValue();
        return n > 9 ? n / 10 + n % 10 : n;
    }

    /** 1-5-7, 2-4-8 and 3-6-9, the three families numerology calls natural matches. */
    private static int triad(int n) {
        return n == 1 || n == 5 || n == 7 ? 0 : n == 2 || n == 4 || n == 8 ? 1 : 2;
    }

    private static FiveElement needs(Party p) {
        Map<String, Object> fact = fact(p, "BAZI_DUNG_THAN");
        return fact == null || fact.get("dungThan") == null ? null : FiveElement.valueOf(String.valueOf(fact.get("dungThan")));
    }

    private static String needName(Party p) {
        return needs(p) == null ? "Chưa rõ" : "Cần " + label(needs(p));
    }

    private static Set<String> thick(Party p) {
        Map<String, Object> fact = fact(p, "BAZI_DAY_MASTER_STRENGTH");
        if (fact == null || !(fact.get("elementDegrees") instanceof Map<?, ?> degrees)) {
            return Set.of();
        }
        double total = degrees.values().stream().mapToDouble(v -> ((Number) v).doubleValue()).sum();
        return degrees.entrySet().stream().filter(e -> ((Number) e.getValue()).doubleValue() >= THICK * total)
                .map(e -> String.valueOf(e.getKey())).collect(Collectors.toSet());
    }

    private static String trigram(Party p) {
        return String.valueOf(fact(p, "FENGSHUI_KUA_NUMBER").get("trigram"));
    }

    private static Map<String, Object> fact(Party p, String ruleId) {
        return p.evidence().stream().filter(e -> e.ruleId().equals(ruleId)).map(Evidence::fact).findFirst().orElse(null);
    }

    private static String label(FiveElement element) {
        return VietnameseLabels.of(element);
    }

    private static String suffix(Relation relation) {
        return "." + relation.voice;
    }

    /** One pass, so a name that itself looks like a placeholder is left alone. */
    private static String fill(String text, String... pairs) {
        return java.util.regex.Pattern.compile("\\{(\\w+)}").matcher(text).replaceAll(m -> {
            for (int i = 0; i < pairs.length; i += 2) {
                if (pairs[i].equals(m.group(1))) {
                    return java.util.regex.Matcher.quoteReplacement(pairs[i + 1]);
                }
            }
            throw new IllegalStateException("No value for {" + m.group(1) + "} in: " + text);
        });
    }

    private static final Map<String, String> PAIR_NAMES = Map.of("LUC_HOP", "Lục Hợp", "TAM_HOP", "Tam Hợp",
            "LUC_XUNG", "Lục Xung", "CUNG", "Cùng chi", "BINH", "Bình hòa");
    private static final Map<String, Integer> PAIR_LEANS = Map.of("LUC_HOP", 1, "TAM_HOP", 1, "LUC_XUNG", -1,
            "CUNG", 0, "BINH", 0);
    // The engines own these enums and a scenario may not import an engine, so their names are kept here.
    private static final Map<String, String> TRIGRAM_NAMES = Map.of("KHAM", "Khảm", "KHON", "Khôn", "CHAN", "Chấn",
            "TON", "Tốn", "KIEN", "Càn", "DOAI", "Đoài", "CAN", "Cấn", "LY", "Ly");
    private static final Map<String, String> STAR_NAMES = Map.of("SINH_KHI", "Sinh Khí", "DIEN_NIEN", "Diên Niên",
            "THIEN_Y", "Thiên Y", "PHUC_VI", "Phục Vị", "HOA_HAI", "Họa Hại", "LUC_SAT", "Lục Sát",
            "NGU_QUY", "Ngũ Quỷ", "TUYET_MENH", "Tuyệt Mệnh");
    private static final Map<String, String> SIGN_NAMES = VietnameseLabels.asStringRegistries().get("ZodiacSign");
}
