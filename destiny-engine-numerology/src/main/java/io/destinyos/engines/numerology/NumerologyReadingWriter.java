package io.destinyos.engines.numerology;

import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import io.destinyos.core.signal.Signal;
import io.destinyos.core.signal.Strength;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

/** Turns the numbers into the written reading and the signals per life area that cite it. */
final class NumerologyReadingWriter {

    static final String BASIS = "Luận theo thần số học Pythagoras. Tên được bỏ dấu, chữ Y tính là nguyên âm "
            + "khi không đứng cạnh nguyên âm khác.";

    private static final ContentTable CONTENT = NumerologyNumberMeanings.CONTENT;

    /** A short name misses most digits; more than this many paragraphs reads like a scolding. */
    private static final int MISSING_SHOWN = 3;

    /**
     * Leaning of personal years 1 to 9 (S support, N neutral, C caution),
     * matching what the authored text of that year says.
     */
    private static final Map<Dimension, String> YEAR_TONE = Map.of(
            Dimension.TIMING, "SNSNCNCSC",
            Dimension.CAREER, "SNSNSNNSC",
            Dimension.FINANCE, "NNCSCCCSC",
            Dimension.RELATIONSHIP, "NSSCCSCCN");

    private NumerologyReadingWriter() {
    }

    /** @param today null when the run has no date; the parts about the present are then left out */
    static Evidence write(NumerologyProfile p, LocalDate birthDate, LocalDate today) {
        String path = "LIFE_PATH." + p.lifePath().value();
        int maturity = NumerologyReduction.reduce(p.lifePath().value() + p.expression().value());

        Reading reading = new Reading("Số Chủ Đạo " + p.lifePath().value(), BASIS + " " + arithmetic(birthDate))
                .section("CHAN_DUNG", "Số Chủ Đạo " + p.lifePath().value(), Dimension.OTHER, CONTENT.get(path))
                .because("Ngày sinh dương lịch " + birthDate.getDayOfMonth() + "/" + birthDate.getMonthValue() + "/"
                        + birthDate.getYear());
        number(reading, "Số Sứ Mệnh", p.expression());
        number(reading, "Số Linh Hồn", p.soulUrge());
        number(reading, "Số Nhân Cách", p.personality());
        number(reading, "Số Ngày Sinh", p.birthday());

        pairs(reading, p);

        Integer year = today == null ? null : PythagoreanCalculator.personalYear(birthDate, today.getYear());
        area(reading, "NGHE", "Sự nghiệp", Dimension.CAREER, path + ".career", year, "career");
        area(reading, "TIEN_VAO", "Tiền bạc", Dimension.FINANCE, path + ".finance", year, "finance");
        area(reading, "CACH_YEU", "Tình cảm", Dimension.RELATIONSHIP, path + ".relationship", year, "relationship");

        if (today != null) {
            String general = CONTENT.get("PERSONAL_YEAR." + year + ".general");
            reading.section("NAM_NAY", "Năm " + today.getYear() + " là năm cá nhân số " + year, Dimension.TIMING, general)
                    .because("Ngày và tháng sinh cộng với năm " + today.getYear());
            reading.meaning(Dimension.TIMING, general);
            PythagoreanCalculator.Pinnacle pinnacle = PythagoreanCalculator.pinnacleAt(birthDate,
                    today.getYear() - birthDate.getYear());
            reading.section("DINH_CAO", "Đỉnh cao thứ " + pinnacle.order() + ", số " + pinnacle.value()
                            + " (" + pinnacle.ages() + ")", Dimension.TIMING,
                    CONTENT.get("PINNACLE." + pinnacle.value()))
                    .because("Ngày, tháng, năm sinh; mốc tuổi tính từ Số Chủ Đạo");
            otherPinnacles(reading, birthDate, pinnacle);
            cycle(reading, birthDate, today);
        }
        reading.section("NUA_DOI_SAU", "Số Trưởng Thành " + maturity, Dimension.OTHER, CONTENT.get("MATURITY." + maturity))
                .because("Số Chủ Đạo " + p.lifePath().value() + " cộng Số Sứ Mệnh " + p.expression().value());

        List<Integer> missing = PythagoreanCalculator.missingDigits(p.normalizedName().lettersOnly());
        if (!missing.isEmpty()) {
            reading.section("SO_VANG", "Số vắng trong tên: "
                            + missing.stream().map(String::valueOf).collect(Collectors.joining(", ")), Dimension.OTHER,
                            missing.stream().limit(MISSING_SHOWN).map(n -> CONTENT.get("MISSING." + n)).toList())
                    .because("Các chữ cái trong tên, đổi ra số từ 1 đến 9");
        }

        String advice = CONTENT.get(path + ".advice");
        reading.section("NEN_LAM", "Lời nhắn cho bạn", Dimension.DECISION, advice).because("Số Chủ Đạo " + p.lifePath().value());
        reading.meaning(Dimension.DECISION, advice);
        return reading.toEvidence(NumerologyEngine.ENGINE_ID, "Pythagorean", "2.1");
    }

    /** How the main numbers get on with one another; the same pair is told once. */
    private static void pairs(Reading reading, NumerologyProfile p) {
        Map<String, String> met = new LinkedHashMap<>();
        pair(met, "Số Chủ Đạo và Số Sứ Mệnh", p.lifePath().value(), p.expression().value());
        pair(met, "Số Linh Hồn và Số Nhân Cách", p.soulUrge().value(), p.personality().value());
        pair(met, "Số Chủ Đạo và Số Linh Hồn", p.lifePath().value(), p.soulUrge().value());
        reading.deep("GAP_NHAU", "Khi các con số gặp nhau", Dimension.OTHER, String.join("; ", met.values()),
                met.entrySet().stream().map(e -> e.getValue() + ". " + CONTENT.get(e.getKey())).toList());
    }

    private static void pair(Map<String, String> met, String who, int one, int other) {
        int a = PythagoreanCalculator.singleDigit(one);
        int b = PythagoreanCalculator.singleDigit(other);
        // A name without vowels, or without consonants, leaves one of its numbers at 0.
        if (a > 0 && b > 0) {
            met.putIfAbsent("CAP." + Math.min(a, b) + "_" + Math.max(a, b), who);
        }
    }

    private static void otherPinnacles(Reading reading, LocalDate birthDate, PythagoreanCalculator.Pinnacle now) {
        Map<Integer, Integer> told = new HashMap<>(Map.of(now.value(), now.order()));
        List<String> texts = new ArrayList<>();
        for (PythagoreanCalculator.Pinnacle p : PythagoreanCalculator.pinnacles(birthDate)) {
            if (p.order() != now.order()) {
                Integer same = told.putIfAbsent(p.value(), p.order());
                texts.add("Đỉnh cao thứ " + p.order() + ", số " + p.value() + " (" + p.ages() + "). "
                        + (same == null ? CONTENT.get("PINNACLE." + p.value())
                        : "Cùng con số với đỉnh cao thứ " + same + ", nên bài học ấy đi với bạn qua cả hai chặng."));
            }
        }
        reading.deep("DINH_CAO", "Ba đỉnh cao còn lại", Dimension.TIMING, "Ngày, tháng, năm sinh", texts);
    }

    /** Ten years from this one, then the twelve months of this year; the volume only. */
    private static void cycle(Reading reading, LocalDate birthDate, LocalDate today) {
        int now = today.getYear();
        for (int year = now; year < now + 10; year++) {
            int n = PythagoreanCalculator.personalYear(birthDate, year);
            String key = "PERSONAL_YEAR." + n + ".";
            List<String> texts = year == now
                    ? List.of("Bạn đang ở số " + n + " của vòng chín năm. Lời của năm này có chương riêng ở trên.")
                    : year == now + 9
                    ? List.of("Vòng chín năm khép lại và số " + n + " trở về. Mở lại chương của năm " + now
                            + ", xem điều gì đã khác.")
                    : Stream.of(CONTENT.get(key + "general"), "Nghề\n" + CONTENT.get(key + "career"),
                            "Tiền\n" + CONTENT.get(key + "finance"), "Tình cảm\n" + CONTENT.get(key + "relationship"))
                            // Written for the running year; the others are not "năm nay".
                            .map(t -> t.replace("ăm nay", "ăm này")).toList();
            reading.period("Mười năm tới, trọn một vòng số", String.valueOf(year), year + ", năm cá nhân số " + n,
                    year == now, lean(n), List.of(), texts);
        }
        for (int month = 1; month <= 12; month++) {
            int n = PythagoreanCalculator.personalMonth(birthDate, now, month);
            reading.period("Mười hai tháng dương lịch năm " + now, "Tháng " + month,
                    "Tháng " + month + " dương lịch, số " + n, month == today.getMonthValue(), lean(n), List.of(),
                    List.of(CONTENT.get("THANG." + n + (month > 9 ? ".LAI" : ".DAU"))));
        }
    }

    private static int lean(int number) {
        Polarity tone = tone(YEAR_TONE.get(Dimension.TIMING), number);
        return tone == Polarity.SUPPORT ? 1 : tone == Polarity.CAUTION ? -1 : 0;
    }

    /** The Life Path sum spelled out, so a birthday entered in the wrong calendar is easy to spot. */
    private static String arithmetic(LocalDate birthDate) {
        int month = NumerologyReduction.reduce(birthDate.getMonthValue());
        int day = NumerologyReduction.reduce(birthDate.getDayOfMonth());
        int year = NumerologyReduction.reduce(birthDate.getYear());
        int sum = month + day + year;
        int reduced = NumerologyReduction.reduce(sum);
        return "Số Chủ Đạo tính từ ngày dương lịch %d/%d/%d: ngày rút gọn còn %d, tháng còn %d, năm còn %d; %d + %d + %d = %d%s."
                .formatted(birthDate.getDayOfMonth(), birthDate.getMonthValue(), birthDate.getYear(),
                        day, month, year, day, month, year, sum,
                        reduced == sum ? "" : ", rút gọn còn " + reduced);
    }

    /** One signal per life area. Without a date there is no personal year, so nothing leans either way. */
    static List<Signal> signals(LocalDate birthDate, LocalDate today, String evidenceId) {
        List<Signal> signals = new ArrayList<>();
        if (today == null) {
            for (Dimension d : List.of(Dimension.CAREER, Dimension.FINANCE, Dimension.RELATIONSHIP, Dimension.DECISION)) {
                signals.add(signal(d, Polarity.NEUTRAL, evidenceId));
            }
            return signals;
        }
        int year = PythagoreanCalculator.personalYear(birthDate, today.getYear());
        YEAR_TONE.forEach((d, tones) -> signals.add(signal(d, tone(tones, year), evidenceId)));
        signals.add(signal(Dimension.DECISION, tone(YEAR_TONE.get(Dimension.TIMING), year), evidenceId));
        return signals;
    }

    private static Polarity tone(String tones, int year) {
        return switch (tones.charAt(year - 1)) {
            case 'S' -> Polarity.SUPPORT;
            case 'C' -> Polarity.CAUTION;
            default -> Polarity.NEUTRAL;
        };
    }

    private static Signal signal(Dimension dimension, Polarity polarity, String evidenceId) {
        return new Signal(UUID.randomUUID().toString(), NumerologyEngine.ENGINE_ID, "Pythagorean", dimension,
                "NUMEROLOGY_" + dimension, polarity, Strength.MEDIUM, Applicability.HIGH, false,
                List.of(evidenceId), null);
    }

    private static void number(Reading reading, String title, NumerologyResult r) {
        NumerologyNumberMeanings.of(r.type(), r.value())
                .ifPresent(m -> reading.section("CON_SO", title + " " + r.value(), Dimension.OTHER, m.meaning())
                        .because(switch (r.type()) {
                            case EXPRESSION -> "Mọi chữ cái trong tên";
                            case SOUL_URGE -> "Các nguyên âm trong tên";
                            case PERSONALITY -> "Các phụ âm trong tên";
                            default -> "Ngày sinh";
                        }));
    }

    private static void area(Reading reading, String topic, String title, Dimension dimension, String key,
                             Integer year, String part) {
        String nature = CONTENT.get(key);
        String now = year == null ? "" : CONTENT.get("PERSONAL_YEAR." + year + "." + part);
        reading.section(topic, title, dimension, nature, now)
                .because(year == null ? "Số Chủ Đạo" : "Số Chủ Đạo và năm cá nhân số " + year);
        reading.meaning(dimension, (nature + " " + now).trim());
    }
}
