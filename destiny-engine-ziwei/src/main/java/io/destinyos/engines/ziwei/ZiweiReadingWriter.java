package io.destinyos.engines.ziwei;

import io.destinyos.calendar.FiveElement;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import io.destinyos.core.signal.Signal;
import io.destinyos.core.signal.Strength;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Turns a chart into the written reading and the signals that cite it. */
final class ZiweiReadingWriter {

    static final ContentTable CONTENT = ContentTable.load(ZiweiReadingWriter.class,
            "/content/ziwei-a.txt", "/content/ziwei-b.txt");

    static final String BASIS = "Luận theo phái Tử Vi Thiên Lương. Tháng nhuận tính như tháng cùng số, "
            + "sinh từ 23 giờ tính sang ngày hôm sau.";

    private static final Map<Palace, Dimension> SIGNAL_PALACES = new LinkedHashMap<>();
    static {
        SIGNAL_PALACES.put(Palace.QUAN_LOC, Dimension.CAREER);
        SIGNAL_PALACES.put(Palace.TAI_BACH, Dimension.FINANCE);
        SIGNAL_PALACES.put(Palace.PHU_THE, Dimension.RELATIONSHIP);
        SIGNAL_PALACES.put(Palace.DIEN_TRACH, Dimension.HOME);
        SIGNAL_PALACES.put(Palace.THIEN_DI, Dimension.TRAVEL);
        SIGNAL_PALACES.put(Palace.TAT_ACH, Dimension.HEALTH_REFLECTION);
    }

    private static final Set<String> HARSH = Set.of("Kình Dương", "Đà La", "Hỏa Tinh", "Linh Tinh",
            "Địa Không", "Địa Kiếp");

    /** Content key to the stars that must all sit in Mệnh or its trine. */
    private static final Map<String, List<String>> PAIRS = new LinkedHashMap<>();
    static {
        PAIRS.put("TA_HUU", List.of("Tả Phù", "Hữu Bật"));
        PAIRS.put("XUONG_KHUC", List.of("Văn Xương", "Văn Khúc"));
        PAIRS.put("KHOI_VIET", List.of("Thiên Khôi", "Thiên Việt"));
        PAIRS.put("KINH_DA", List.of("Kình Dương", "Đà La"));
        PAIRS.put("HOA_LINH", List.of("Hỏa Tinh", "Linh Tinh"));
        PAIRS.put("KHONG_KIEP", List.of("Địa Không", "Địa Kiếp"));
        PAIRS.put("DAO_HONG", List.of("Đào Hoa", "Hồng Loan"));
        PAIRS.put("LOC_TON", List.of("Lộc Tồn"));
        PAIRS.put("THIEN_MA", List.of("Thiên Mã"));
    }

    private ZiweiReadingWriter() {
    }

    static Evidence write(ZiweiChart chart, Integer year) {
        ZiweiChart.Cell menh = chart.cell(Palace.MENH);
        String menhStars = starNames(menh);

        List<String> portrait = new ArrayList<>(palace(chart, Palace.MENH));
        menh.majors().values().stream().filter(java.util.Objects::nonNull).findFirst()
                .ifPresent(b -> portrait.add(CONTENT.get("bright." + b)));
        Palace body = chart.cells().stream().filter(ZiweiChart.Cell::body).findFirst().orElseThrow().palace();
        portrait.add(CONTENT.get("than." + body));

        Reading reading = new Reading("Mệnh " + (menhStars.isEmpty() ? "vô chính diệu" : menhStars), BASIS)
                .section("Chân dung: cung Mệnh " + (menhStars.isEmpty() ? "vô chính diệu" : "có " + menhStars),
                        Dimension.OTHER, portrait)
                .section(Names.cuc(chart) + ", bản mệnh " + Names.element(chart.destiny()), Dimension.OTHER,
                        CONTENT.get("cuc." + Names.elementKey(chart.cuc())),
                        CONTENT.get("menhcuc." + relation(chart.destiny(), chart.cuc())))
                .section("Những sao đi theo Mệnh", Dimension.OTHER, companions(chart, menh));
        section(reading, chart, Palace.QUAN_LOC, "Sự nghiệp", Dimension.CAREER);
        section(reading, chart, Palace.TAI_BACH, "Tiền bạc", Dimension.FINANCE);
        section(reading, chart, Palace.PHU_THE, "Tình cảm", Dimension.RELATIONSHIP);
        section(reading, chart, Palace.DIEN_TRACH, "Nhà cửa", Dimension.HOME);
        section(reading, chart, Palace.THIEN_DI, "Ra ngoài", Dimension.TRAVEL);
        section(reading, chart, Palace.TAT_ACH, "Sức bền và thói quen", Dimension.HEALTH_REFLECTION);
        section(reading, chart, Palace.PHUC_DUC, "Đời sống tinh thần", Dimension.OTHER);
        section(reading, chart, Palace.PHU_MAU, "Cha mẹ và cấp trên", Dimension.OTHER);
        section(reading, chart, Palace.HUYNH_DE, "Anh chị em", Dimension.OTHER);
        section(reading, chart, Palace.NO_BOC, "Bạn bè và đồng nghiệp", Dimension.OTHER);
        section(reading, chart, Palace.TU_TUC, "Con cái và những gì bạn tạo ra", Dimension.OTHER);

        SIGNAL_PALACES.forEach((p, d) -> reading.meaning(d, String.join(" ", palace(chart, p))));
        if (year != null) {
            int age = chart.ageIn(year);
            ZiweiChart.Cell decade = chart.decadeAt(age);
            if (decade != null) {
                String text = CONTENT.get("daihan." + decade.palace());
                reading.section("Đại Hạn " + decade.decadeStart() + " đến " + (decade.decadeStart() + 9)
                        + " tuổi, ở cung " + decade.palace().displayName(), Dimension.TIMING, text);
                reading.meaning(Dimension.TIMING, text);
            }
            String text = CONTENT.get("luunien." + yearCell(chart, year).palace());
            reading.section("Năm " + year + ", bạn " + age + " tuổi âm", Dimension.TIMING, text);
            reading.meaning(Dimension.DECISION, "Năm nay của bạn xoay quanh cung "
                    + yearCell(chart, year).palace().displayName() + ". " + text);
        }
        return reading.toEvidence(ZiweiEngine.ENGINE_ID, ZiweiEngine.SCHOOL, ZiweiEngine.RULE_VERSION);
    }

    static List<Signal> signals(ZiweiChart chart, Integer year, String evidenceId) {
        List<Signal> signals = new ArrayList<>();
        SIGNAL_PALACES.forEach((p, d) -> signals.add(signal(d, tone(chart, chart.cell(p)), evidenceId)));
        if (year != null) {
            ZiweiChart.Cell decade = chart.decadeAt(chart.ageIn(year));
            if (decade != null) {
                signals.add(signal(Dimension.TIMING, tone(chart, decade), evidenceId));
            }
            signals.add(signal(Dimension.DECISION, tone(chart, yearCell(chart, year)), evidenceId));
        }
        return List.copyOf(signals);
    }

    /**
     * How a palace leans: bright chính tinh, Lộc Tồn, Hóa Lộc/Quyền/Khoa lift
     * it, hãm chính tinh, Hóa Kỵ and the six harsh stars weigh it down.
     * ponytail: every star counts the same; weigh them if readers find the
     * leaning too blunt.
     */
    private static int tone(ZiweiChart chart, ZiweiChart.Cell cell) {
        int tone = 0;
        for (String b : borrowed(chart, cell).majors().values()) {
            tone += "H".equals(b) ? -1 : "B".equals(b) ? 0 : 1;
        }
        for (String t : cell.transforms()) {
            tone += t.equals("KY") ? -1 : 1;
        }
        for (String s : cell.minors()) {
            tone += s.equals("Lộc Tồn") ? 1 : HARSH.contains(s) ? -1 : 0;
        }
        return tone;
    }

    private static Signal signal(Dimension dimension, int tone, String evidenceId) {
        return new Signal(UUID.randomUUID().toString(), ZiweiEngine.ENGINE_ID, ZiweiEngine.SCHOOL,
                dimension, "ZIWEI_" + dimension,
                tone > 0 ? Polarity.SUPPORT : tone < 0 ? Polarity.CAUTION : Polarity.NEUTRAL,
                Math.abs(tone) >= 2 ? Strength.STRONG : Strength.MEDIUM,
                Applicability.HIGH, false, List.of(evidenceId), null);
    }

    private static void section(Reading reading, ZiweiChart chart, Palace palace, String title, Dimension d) {
        String stars = starNames(chart.cell(palace));
        reading.section(title + ": cung " + palace.displayName() + " "
                + (stars.isEmpty() ? "vô chính diệu" : "có " + stars), d, palace(chart, palace));
    }

    /** Stars of the palace, or of the facing one when it is empty, then any Tứ Hóa falling here. */
    private static List<String> palace(ZiweiChart chart, Palace palace) {
        ZiweiChart.Cell cell = chart.cell(palace);
        List<String> texts = new ArrayList<>();
        if (cell.majors().isEmpty()) {
            texts.add(CONTENT.get("vcd." + palace));
        }
        borrowed(chart, cell).majors().keySet()
                .forEach(s -> texts.add(CONTENT.get("star." + s + "." + palace)));
        cell.transforms().forEach(t -> texts.add(CONTENT.get("hoa." + t + "." + palace)));
        return texts;
    }

    private static ZiweiChart.Cell borrowed(ZiweiChart chart, ZiweiChart.Cell cell) {
        return cell.majors().isEmpty() ? chart.opposite(cell) : cell;
    }

    private static List<String> companions(ZiweiChart chart, ZiweiChart.Cell menh) {
        List<String> trine = new ArrayList<>(menh.minors());
        trine.addAll(chart.cell(Palace.QUAN_LOC).minors());
        trine.addAll(chart.cell(Palace.TAI_BACH).minors());
        trine.addAll(chart.cell(Palace.THIEN_DI).minors());
        List<String> texts = new ArrayList<>();
        PAIRS.forEach((key, stars) -> {
            // a lone star must sit in Mệnh itself, a pair may gather from the trine
            if ((stars.size() == 1 ? menh.minors() : trine).containsAll(stars)) {
                texts.add(CONTENT.get("aux." + key));
            }
        });
        if (menh.tuan()) {
            texts.add(CONTENT.get("aux.TUAN"));
        }
        if (menh.triet()) {
            texts.add(CONTENT.get("aux.TRIET"));
        }
        return texts;
    }

    private static ZiweiChart.Cell yearCell(ZiweiChart chart, int lunarYear) {
        return chart.at(Math.floorMod(lunarYear + 8, 12) + 1);
    }

    private static String starNames(ZiweiChart.Cell cell) {
        return String.join(", ", cell.majors().keySet().stream().map(MajorStar::displayName).toList());
    }

    private static String relation(FiveElement menh, FiveElement cuc) {
        return menh == cuc ? "HOA"
                : menh.generates() == cuc ? "MENH_SINH_CUC"
                : cuc.generates() == menh ? "CUC_SINH_MENH"
                : menh.controls() == cuc ? "MENH_KHAC_CUC" : "CUC_KHAC_MENH";
    }
}
