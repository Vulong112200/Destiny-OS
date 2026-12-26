package io.destinyos.engines.astrology;

import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Dimension;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * The written reading of a birth chart: each body by its sign and Whole Sign
 * house, then the aspects, tightest first. It describes a temperament and
 * leans no question either way, so the engine still emits no signal.
 */
final class AstrologyReadingWriter {

    static final ContentTable CONTENT = ContentTable.load(AstrologyReadingWriter.class,
            "/content/astrology-cung.txt", "/content/astrology-nha.txt", "/content/astrology-goc.txt");

    static final String BASIS = "Hoàng đạo Tropical, hệ Nhà Whole Sign, năm góc chiếu chính. "
            + "Chưa tính Sao Diêm Vương. Phần này nói về tính người, không đoán việc sẽ xảy ra.";

    private static final Map<String, String> BODY = Map.of("SUN", "Mặt Trời", "MOON", "Mặt Trăng",
            "MERCURY", "Sao Thủy", "VENUS", "Sao Kim", "MARS", "Sao Hỏa", "JUPITER", "Sao Mộc",
            "SATURN", "Sao Thổ", "URANUS", "Sao Thiên Vương", "NEPTUNE", "Sao Hải Vương");

    private static final List<String> SIGN = List.of("Bạch Dương", "Kim Ngưu", "Song Tử", "Cự Giải", "Sư Tử",
            "Xử Nữ", "Thiên Bình", "Bọ Cạp", "Nhân Mã", "Ma Kết", "Bảo Bình", "Song Ngư");

    /** Signs take turns through these from Bạch Dương on. */
    private static final List<String> ELEMENT = List.of("FIRE", "EARTH", "AIR", "WATER");
    private static final List<String> ELEMENT_NAME = List.of("Lửa", "Đất", "Khí", "Nước");

    private static final Map<Integer, String> HOUSE = Map.of(2, "tiền và của", 3, "học hỏi và anh chị em",
            4, "gia đình", 5, "niềm vui và con cái", 6, "việc hằng ngày", 7, "người đi cùng",
            8, "những khúc đổi và của chung", 9, "đường xa và niềm tin", 11, "bạn bè", 12, "cõi riêng");

    private AstrologyReadingWriter() {
    }

    static Evidence write(WesternAstrologyChart chart) {
        Reading reading = new Reading("Mặt Trời " + name(chart.sun().sign()) + ", Mặt Trăng "
                + name(point(chart, "MOON").sign()) + ", Cung Mọc " + name(chart.ascendant().sign()), BASIS);
        // The merged book takes one passage each on self, love and work; the volume prints them all.
        body(reading, chart, "SUN", "CHAN_DUNG", "Con người bạn", Dimension.OTHER, false);
        body(reading, chart, "MOON", "MAT_TRANG", "Điều làm bạn yên", Dimension.OTHER, true);
        reading.deep("CUNG_MOC", "Ấn tượng đầu tiên: Cung Mọc " + name(chart.ascendant().sign()), Dimension.OTHER,
                "Cung Mọc ở " + where(chart.ascendant()),
                List.of(CONTENT.get("cung.ASC." + chart.ascendant().sign())));
        elements(reading, chart);
        body(reading, chart, "MERCURY", "SAO_THUY", "Cách bạn nghĩ và nói", Dimension.OTHER, true);
        body(reading, chart, "VENUS", "CACH_YEU", "Cách bạn yêu", Dimension.RELATIONSHIP, false);
        body(reading, chart, "MARS", "SAO_HOA", "Cách bạn hành động", Dimension.OTHER, true);
        reading.section("NGHE", "Đường đời ngoài kia: Thiên Đỉnh ở " + name(chart.midheaven().sign()), Dimension.CAREER,
                        CONTENT.get("cung.MC." + chart.midheaven().sign()))
                .because("Thiên Đỉnh ở " + where(chart.midheaven()));
        body(reading, chart, "JUPITER", "SAO_MOC", "Chỗ đời rộng tay với bạn", Dimension.OTHER, true);
        body(reading, chart, "SATURN", "SAO_THO", "Bài học dài", Dimension.OTHER, true);
        body(reading, chart, "URANUS", "SAO_THIEN_VUONG", "Chỗ bạn khác người", Dimension.OTHER, true);
        body(reading, chart, "NEPTUNE", "SAO_HAI_VUONG", "Chỗ bạn hay mơ", Dimension.OTHER, true);
        houses(reading, chart, "Của cải, gốc rễ và niềm vui", 2, 3, 4, 5);
        houses(reading, chart, "Việc hằng ngày, người đi cùng, khúc đổi", 6, 7, 8);
        houses(reading, chart, "Đường xa, bạn bè, cõi riêng", 9, 11, 12);
        aspects(reading, chart, "HOP", "GOC_HOP", "Những sao đứng chung một chỗ");
        aspects(reading, chart, "THUAN", "GOC_THUAN", "Những góc nâng đỡ");
        aspects(reading, chart, "CANG", "GOC_CANG", "Những góc giằng co");
        return reading.toEvidence(WesternAstrologyEngine.ENGINE_ID, WesternAstrologyEngine.SCHOOL,
                WesternAstrologyEngine.RULE_VERSION);
    }

    private static void body(Reading reading, WesternAstrologyChart chart, String body, String topic, String title,
                             Dimension dimension, boolean deep) {
        ChartPoint point = point(chart, body);
        int house = chart.houseOf(point.sign()).number();
        List<String> texts = new ArrayList<>();
        // The two slowest stay years in one sign, which then speaks for a generation, not a person.
        if (!body.equals("URANUS") && !body.equals("NEPTUNE")) {
            texts.add(CONTENT.get("cung." + body + "." + point.sign()));
        }
        texts.add(CONTENT.get("nha." + body + "." + house));
        String full = title + ": " + BODY.get(body) + " ở " + name(point.sign());
        String because = BODY.get(body) + " ở " + where(point) + ", Nhà " + house;
        if (deep) {
            reading.deep(topic, full, dimension, because, texts);
        } else {
            reading.section(topic, full, dimension, texts).because(because);
        }
    }

    /** Counts the nine bodies and the Ascendant; a tie for the most names no leader. */
    private static void elements(Reading reading, WesternAstrologyChart chart) {
        int[] count = new int[4];
        BODY.keySet().forEach(b -> count[point(chart, b).sign().ordinal() % 4]++);
        count[chart.ascendant().sign().ordinal() % 4]++;
        int most = java.util.Arrays.stream(count).max().orElseThrow();
        boolean oneLeads = java.util.Arrays.stream(count).filter(c -> c == most).count() == 1;
        List<String> texts = new ArrayList<>();
        List<String> tally = new ArrayList<>();
        for (int i = 0; i < 4; i++) {
            tally.add(ELEMENT_NAME.get(i) + " " + count[i]);
            if (count[i] == most && oneLeads) {
                texts.add(0, CONTENT.get("nguyento." + ELEMENT.get(i) + ".many"));
            } else if (count[i] == 0) {
                texts.add(CONTENT.get("nguyento." + ELEMENT.get(i) + ".none"));
            }
        }
        if (!texts.isEmpty()) {
            reading.deep("NGUYEN_TO", "Lửa, Đất, Khí, Nước trong bạn", Dimension.OTHER, String.join(", ", tally), texts);
        }
    }

    /** Houses 1 and 10 are left to the Ascendant and the Midheaven, which speak of the same matters. */
    private static void houses(Reading reading, WesternAstrologyChart chart, String title, int... numbers) {
        List<String> texts = new ArrayList<>();
        List<String> facts = new ArrayList<>();
        for (int n : numbers) {
            ZodiacSign sign = chart.houses().get(AstrologicalHouse.fromNumber(n));
            texts.add("Nhà " + n + ", " + HOUSE.get(n) + ", ở " + name(sign) + ". " + CONTENT.get("o." + n + "." + sign));
            facts.add("Nhà " + n + " " + name(sign));
        }
        reading.deep("CAC_NHA", title, Dimension.OTHER, String.join(", ", facts), texts);
    }

    private static void aspects(Reading reading, WesternAstrologyChart chart, String kind, String topic, String title) {
        List<Aspect> found = chart.aspects().stream().filter(a -> kind(a.type()).equals(kind))
                .sorted(Comparator.comparingDouble(Aspect::orbDegrees)).toList();
        reading.deep(topic, title, Dimension.OTHER, found.size() + " góc, xếp từ khít nhất tới lỏng nhất",
                found.stream().map(a -> BODY.get(a.bodyA()) + " " + name(a.type()) + " " + BODY.get(a.bodyB())
                        + String.format(Locale.forLanguageTag("vi"), ", lệch %.1f độ. ", a.orbDegrees())
                        + CONTENT.get("goc." + a.bodyA() + "_" + a.bodyB() + "." + kind)).toList());
    }

    private static String kind(AspectType type) {
        return switch (type) {
            case CONJUNCTION -> "HOP";
            case SEXTILE, TRINE -> "THUAN";
            case SQUARE, OPPOSITION -> "CANG";
        };
    }

    private static String name(AspectType type) {
        return switch (type) {
            case CONJUNCTION -> "trùng tụ";
            case SEXTILE -> "lục hợp";
            case TRINE -> "tam hợp";
            case SQUARE -> "vuông góc";
            case OPPOSITION -> "đối đỉnh";
        };
    }

    private static ChartPoint point(WesternAstrologyChart chart, String body) {
        return body.equals("SUN") ? chart.sun() : chart.bodies().get(body).point();
    }

    private static String where(ChartPoint point) {
        return (int) point.degreesIntoSign() + " độ " + name(point.sign());
    }

    private static String name(ZodiacSign sign) {
        return SIGN.get(sign.ordinal());
    }
}
