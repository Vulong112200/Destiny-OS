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
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;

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
                .section("CHAN_DUNG", "Số Chủ Đạo " + p.lifePath().value(), Dimension.OTHER, CONTENT.get(path));
        number(reading, "Số Sứ Mệnh", p.expression());
        number(reading, "Số Linh Hồn", p.soulUrge());
        number(reading, "Số Nhân Cách", p.personality());
        number(reading, "Số Ngày Sinh", p.birthday());

        Integer year = today == null ? null : PythagoreanCalculator.personalYear(birthDate, today.getYear());
        area(reading, "NGHE", "Sự nghiệp", Dimension.CAREER, path + ".career", year, "career");
        area(reading, "TIEN_VAO", "Tiền bạc", Dimension.FINANCE, path + ".finance", year, "finance");
        area(reading, "CACH_YEU", "Tình cảm", Dimension.RELATIONSHIP, path + ".relationship", year, "relationship");

        if (today != null) {
            String general = CONTENT.get("PERSONAL_YEAR." + year + ".general");
            reading.section("NAM_NAY", "Năm " + today.getYear() + " là năm cá nhân số " + year, Dimension.TIMING, general);
            reading.meaning(Dimension.TIMING, general);
            PythagoreanCalculator.Pinnacle pinnacle = PythagoreanCalculator.pinnacleAt(birthDate,
                    today.getYear() - birthDate.getYear());
            reading.section("DINH_CAO", "Đỉnh cao thứ " + pinnacle.order() + ", số " + pinnacle.value()
                            + " (" + pinnacle.ages() + ")", Dimension.TIMING,
                    CONTENT.get("PINNACLE." + pinnacle.value()));
        }
        reading.section("NUA_DOI_SAU", "Số Trưởng Thành " + maturity, Dimension.OTHER, CONTENT.get("MATURITY." + maturity));

        List<Integer> missing = PythagoreanCalculator.missingDigits(p.normalizedName().lettersOnly());
        reading.section("SO_VANG", "Số vắng trong tên: "
                        + missing.stream().map(String::valueOf).collect(Collectors.joining(", ")),
                Dimension.OTHER, missing.stream().limit(MISSING_SHOWN).map(n -> CONTENT.get("MISSING." + n)).toList());

        String advice = CONTENT.get(path + ".advice");
        reading.section("NEN_LAM", "Lời nhắn cho bạn", Dimension.DECISION, advice);
        reading.meaning(Dimension.DECISION, advice);
        return reading.toEvidence(NumerologyEngine.ENGINE_ID, "Pythagorean", "2.0");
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
                .ifPresent(m -> reading.section("CON_SO", title + " " + r.value(), Dimension.OTHER, m.meaning()));
    }

    private static void area(Reading reading, String topic, String title, Dimension dimension, String key,
                             Integer year, String part) {
        String nature = CONTENT.get(key);
        String now = year == null ? "" : CONTENT.get("PERSONAL_YEAR." + year + "." + part);
        reading.section(topic, title, dimension, nature, now);
        reading.meaning(dimension, (nature + " " + now).trim());
    }
}
