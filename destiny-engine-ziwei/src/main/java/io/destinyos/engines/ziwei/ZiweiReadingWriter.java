package io.destinyos.engines.ziwei;

import static io.destinyos.engines.ziwei.MajorStar.*;

import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.LunarDate;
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
            "/content/ziwei-a.txt", "/content/ziwei-b.txt", "/content/ziwei-c.txt",
            "/content/ziwei-d.txt");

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

    private static final Set<String> HELPFUL = Set.of("Tả Phù", "Hữu Bật", "Văn Xương", "Văn Khúc",
            "Thiên Khôi", "Thiên Việt", "Lộc Tồn");

    /** Decades are read up to about this age. */
    private static final int LAST_DECADE = 80;

    /** Content key to the stars that must all sit in Mệnh or its trine. */
    private static final Map<String, List<String>> PAIRS = new LinkedHashMap<>();
    static {
        PAIRS.put("TA_HUU", List.of("Tả Phù", "Hữu Bật"));
        PAIRS.put("XUONG_KHUC", List.of("Văn Xương", "Văn Khúc"));
        PAIRS.put("KHOI_VIET", List.of("Thiên Khôi", "Thiên Việt"));
        PAIRS.put("HOA_LINH", List.of("Hỏa Tinh", "Linh Tinh"));
        PAIRS.put("KHONG_KIEP", List.of("Địa Không", "Địa Kiếp"));
        PAIRS.put("DAO_HONG", List.of("Đào Hoa", "Hồng Loan"));
        PAIRS.put("LOC_TON", List.of("Lộc Tồn"));
        PAIRS.put("THIEN_MA", List.of("Thiên Mã"));
    }

    private ZiweiReadingWriter() {
    }

    static Evidence write(ZiweiChart chart, LunarDate today) {
        ZiweiChart.Cell menh = chart.cell(Palace.MENH);
        String menhStars = starNames(menh);

        Palace body = chart.cells().stream().filter(ZiweiChart.Cell::body).findFirst().orElseThrow().palace();
        Set<MajorStar> self = borrowed(chart, menh).majors().keySet();

        Reading reading = new Reading("Mệnh " + (menhStars.isEmpty() ? "vô chính diệu" : menhStars), BASIS)
                .section("CHAN_DUNG", "Chân dung: cung Mệnh "
                        + (menhStars.isEmpty() ? "vô chính diệu" : "có " + menhStars), Dimension.OTHER,
                        told(chart, Palace.MENH)).close(closing(chart, Palace.MENH))
                .section("GOC_KHUAT", "Góc khuất, theo " + names(self), Dimension.OTHER, each("goc.", self))
                .section("NANG_KHIEU", "Năng khiếu, theo " + names(self), Dimension.OTHER, each("khieu.", self))
                .section("MENH_CUC", Names.cuc(chart) + ", bản mệnh " + Names.element(chart.destiny()), Dimension.OTHER,
                        CONTENT.get("cuc." + Names.elementKey(chart.cuc())),
                        CONTENT.get("menhcuc." + relation(chart.destiny(), chart.cuc())))
                .section("CACH_CUC", "Cách cục của lá số", Dimension.OTHER,
                        patterns(chart).stream().map(p -> CONTENT.get("cach." + p)).toList())
                .section("SAO_THEO_MENH", "Những sao đi theo Mệnh", Dimension.OTHER, companions(chart, menh))
                .section("NUA_DOI_SAU", "Thân cư " + body.displayName(), Dimension.OTHER,
                        CONTENT.get("than." + body));
        section(reading, chart, Palace.QUAN_LOC, "Sự nghiệp", Dimension.CAREER);
        ZiweiChart.Cell work = chart.cell(Palace.QUAN_LOC);
        Set<MajorStar> trade = borrowed(chart, work).majors().keySet();
        reading.section("LAM_CHU", "Làm thuê hay làm chủ, theo " + names(trade), Dimension.CAREER,
                each("lamchu.", trade));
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
        chart.cells().stream().filter(c -> c.transforms().contains("KY")).forEach(c ->
                reading.section("NOI_LO", "Hóa Kỵ ở cung " + c.palace().displayName(),
                        SIGNAL_PALACES.getOrDefault(c.palace(), Dimension.OTHER),
                        CONTENT.get("hoa.KY." + c.palace())));
        List<ZiweiChart.Cell> ranked = chart.cells().stream().sorted(java.util.Comparator
                .comparingInt((ZiweiChart.Cell c) -> balance(chart, c).tone())
                .thenComparingInt(c -> balance(chart, c).lifts().size() - balance(chart, c).weighs().size())
                .thenComparing(ZiweiChart.Cell::palace)).toList();
        ZiweiChart.Cell thick = ranked.get(ranked.size() - 1);
        ZiweiChart.Cell thin = ranked.get(0);
        reading.section("MANH_NHAT", "Chỗ dày nhất: cung " + thick.palace().displayName(), Dimension.OTHER,
                        CONTENT.get("manh." + thick.palace()))
                .section("MONG_NHAT", "Chỗ mỏng nhất: cung " + thin.palace().displayName(), Dimension.OTHER,
                        CONTENT.get("mong." + thin.palace()));

        SIGNAL_PALACES.forEach((p, d) -> reading.meaning(d, String.join(" ", core(chart, p))));
        ZiweiChart.Cell decadeNow = today == null ? null : chart.decadeAt(chart.ageIn(today.year()));
        chart.cells().stream().filter(c -> c.decadeStart() < LAST_DECADE)
                .sorted(java.util.Comparator.comparingInt(ZiweiChart.Cell::decadeStart))
                .forEach(c -> decade(reading, chart, c, c == decadeNow));
        if (today != null) {
            year(reading, chart, today);
        }
        return reading.toEvidence(ZiweiEngine.ENGINE_ID, ZiweiEngine.SCHOOL, ZiweiEngine.RULE_VERSION);
    }

    private static void decade(Reading reading, ZiweiChart chart, ZiweiChart.Cell cell, boolean current) {
        List<String> texts = new ArrayList<>(List.of(CONTENT.get("daihan." + cell.palace())));
        borrowed(chart, cell).majors().forEach((star, bright) ->
                texts.add(CONTENT.get("han." + star + (light(bright) < 0 ? ".TOI" : ".SANG"))));
        Balance balance = balance(chart, cell);
        if (current) {
            reading.meaning(Dimension.TIMING, String.join(" ", texts));
        }
        texts.add(balance.sentence());
        int from = chart.lunarBirth().year() + cell.decadeStart() - 1;
        reading.period("Đại Hạn, mỗi chặng mười năm", cell.decadeStart() + " đến " + (cell.decadeStart() + 9) + " tuổi",
                from + " đến " + (from + 9) + ", ở cung " + cell.palace().displayName(), current, balance.tone(), texts);
    }

    private static void year(Reading reading, ZiweiChart chart, LunarDate today) {
        int year = today.year();
        ZiweiChart.Cell here = yearCell(chart, year);
        String text = CONTENT.get("luunien." + here.palace());
        List<String> texts = new ArrayList<>(List.of(text,
                CONTENT.get("tieuhan." + chart.smallYearCell(year).palace())));
        ZiweiCalculator.transformsOf(chart, Math.floorMod(year + 6, 10) + 1).forEach((hoa, branch) ->
                texts.add(about("luuhoa." + hoa, chart.at(branch).palace())));
        reading.section("NAM_NAY", "Năm " + year + ", bạn " + chart.ageIn(year) + " tuổi âm", Dimension.TIMING, texts);
        reading.meaning(Dimension.DECISION, "Năm nay của bạn xoay quanh cung "
                + here.palace().displayName() + ". " + text);
        for (int month = 1; month <= 12; month++) {
            ZiweiChart.Cell cell = chart.monthCell(year, month);
            Balance balance = balance(chart, cell);
            reading.period("Mười hai tháng âm lịch năm " + year, "Tháng " + month,
                    "Tháng " + month + " âm lịch, ở cung " + cell.palace().displayName(),
                    month == today.month(), balance.tone(),
                    List.of(CONTENT.get("thang." + cell.palace()), balance.sentence()));
        }
    }

    static List<Signal> signals(ZiweiChart chart, Integer year, String evidenceId) {
        List<Signal> signals = new ArrayList<>();
        SIGNAL_PALACES.forEach((p, d) -> signals.add(signal(d, balance(chart, chart.cell(p)).tone(), evidenceId)));
        if (year != null) {
            ZiweiChart.Cell decade = chart.decadeAt(chart.ageIn(year));
            if (decade != null) {
                signals.add(signal(Dimension.TIMING, balance(chart, decade).tone(), evidenceId));
            }
            signals.add(signal(Dimension.DECISION, balance(chart, yearCell(chart, year)).tone(), evidenceId));
        }
        return List.copyOf(signals);
    }

    /** What lifts a palace, what weighs on it, and which way the two come out. */
    record Balance(List<String> lifts, List<String> weighs, String seenFrom, int tone) {

        /** The working behind the lean, so the prose never says one thing and the signal another. */
        String sentence() {
            return "Xét cả ba cung chiếu về là " + seenFrom + ": "
                    + (lifts.isEmpty() ? "chưa thấy sao nào nâng đỡ" : "nâng đỡ có " + String.join(", ", lifts))
                    + (weighs.isEmpty() ? ", và không có sao nào cản" : "; cản trở có " + String.join(", ", weighs))
                    + ". Tính chung, chỗ này " + (tone > 0 ? "thuận nhiều hơn khó."
                    : tone < 0 ? "khó nhiều hơn thuận." : "nửa thuận nửa khó.");
        }
    }

    /**
     * Bright chính tinh, the six cát tinh, Lộc Tồn and Hóa Lộc/Quyền/Khoa lift a
     * palace; hãm chính tinh, the six sát tinh and Hóa Kỵ weigh on it. The three
     * palaces that face it together count as one voice. Tuần or Triệt dulls the
     * result by one step, good or bad.
     * ponytail: every star counts the same; weigh them if readers find the
     * leaning too blunt.
     */
    static Balance balance(ZiweiChart chart, ZiweiChart.Cell cell) {
        List<String> lifts = new ArrayList<>();
        List<String> weighs = new ArrayList<>();
        borrowed(chart, cell).majors().forEach((star, bright) -> {
            if (light(bright) != 0) {
                (light(bright) > 0 ? lifts : weighs).add(star.displayName()
                        + (bright == null ? "" : " " + Names.brightness(bright).toLowerCase(java.util.Locale.ROOT)));
            }
        });
        sort(cell, lifts, weighs);
        int own = lifts.size() - weighs.size();
        List<ZiweiChart.Cell> others = chart.frame(cell).subList(1, 4);
        others.forEach(c -> sort(c, lifts, weighs));
        int tone = own + Integer.signum(lifts.size() - weighs.size() - own);
        if (cell.tuan() || cell.triet()) {
            tone -= Integer.signum(tone);
        }
        return new Balance(lifts, weighs,
                String.join(", ", others.stream().map(c -> c.palace().displayName()).toList()), tone);
    }

    private static void sort(ZiweiChart.Cell cell, List<String> lifts, List<String> weighs) {
        cell.minors().stream().filter(HELPFUL::contains).forEach(lifts::add);
        cell.minors().stream().filter(HARSH::contains).forEach(weighs::add);
        cell.transforms().forEach(t -> (t.equals("KY") ? weighs : lifts).add(Names.transform(t)));
    }

    /** 1 bright, 0 level, -1 hãm; Thiên Phủ has no table because it is never hãm. */
    private static int light(String brightness) {
        return "H".equals(brightness) ? -1 : "B".equals(brightness) ? 0 : 1;
    }

    private static Signal signal(Dimension dimension, int tone, String evidenceId) {
        return new Signal(UUID.randomUUID().toString(), ZiweiEngine.ENGINE_ID, ZiweiEngine.SCHOOL,
                dimension, "ZIWEI_" + dimension,
                tone > 0 ? Polarity.SUPPORT : tone < 0 ? Polarity.CAUTION : Polarity.NEUTRAL,
                Math.abs(tone) >= 2 ? Strength.STRONG : Strength.MEDIUM,
                Applicability.HIGH, false, List.of(evidenceId), null);
    }

    private static void section(Reading reading, ZiweiChart chart, Palace palace, String title, Dimension d) {
        ZiweiChart.Cell cell = chart.cell(palace);
        String stars = starNames(cell);
        List<String> texts = new ArrayList<>(told(chart, palace));
        cell.minors().stream().filter(s -> HELPFUL.contains(s) || HARSH.contains(s))
                .forEach(s -> texts.add(about("sao." + s, palace)));
        if (cell.tuan()) {
            texts.add(about("khong.TUAN." + cell.branch() % 2, palace));
        }
        if (cell.triet()) {
            texts.add(about("khong.TRIET." + cell.branch() % 2, palace));
        }
        texts.add(balance(chart, cell).sentence());
        reading.section(topic(palace), title + ": cung " + palace.displayName() + " "
                + (stars.isEmpty() ? "vô chính diệu" : "có " + stars), d, texts)
                .close(closing(chart, palace));
    }

    private static String topic(Palace palace) {
        return switch (palace) {
            case MENH -> "CHAN_DUNG";
            case PHU_MAU -> "CHA_ME";
            case PHUC_DUC -> "TINH_THAN";
            case DIEN_TRACH -> "NHA_CUA";
            case QUAN_LOC -> "NGHE";
            case NO_BOC -> "BAN_BE";
            case THIEN_DI -> "RA_NGOAI";
            case TAT_ACH -> "SUC_BEN";
            case TAI_BACH -> "TIEN_VAO";
            case TU_TUC -> "CON_CAI";
            case PHU_THE -> "BAN_DOI";
            case HUYNH_DE -> "ANH_CHI_EM";
        };
    }

    private static String closing(ZiweiChart chart, Palace palace) {
        int tone = balance(chart, chart.cell(palace)).tone();
        return CONTENT.get("close." + palace + (tone > 0 ? ".THUAN" : tone < 0 ? ".KHO" : ".VUA"));
    }

    private static List<String> each(String key, Set<MajorStar> stars) {
        return stars.stream().map(s -> CONTENT.get(key + s)).toList();
    }

    private static String names(Set<MajorStar> stars) {
        return String.join(" và ", stars.stream().map(MajorStar::displayName).toList());
    }

    /** {@link #core} without Hóa Kỵ, which the reading tells once, in a section of its own. */
    private static List<String> told(ZiweiChart chart, Palace palace) {
        String worry = CONTENT.get("hoa.KY." + palace);
        return core(chart, palace).stream().filter(p -> !p.equals(worry)).toList();
    }

    /**
     * Stars of the palace, or of the facing one when it is empty, any Tứ Hóa
     * falling here, then how bright those stars are.
     */
    private static List<String> core(ZiweiChart chart, Palace palace) {
        ZiweiChart.Cell cell = chart.cell(palace);
        List<String> texts = new ArrayList<>();
        if (cell.majors().isEmpty()) {
            texts.add(CONTENT.get("vcd." + palace));
        }
        Map<MajorStar, String> majors = borrowed(chart, cell).majors();
        majors.keySet().forEach(s -> texts.add(CONTENT.get("star." + s + "." + palace)));
        cell.transforms().forEach(t -> texts.add(CONTENT.get("hoa." + t + "." + palace)));
        if (palace == Palace.MENH) {
            cell.majors().values().stream().filter(java.util.Objects::nonNull).findFirst()
                    .ifPresent(b -> texts.add(CONTENT.get("bright." + b)));
        } else {
            int light = majors.values().stream().mapToInt(ZiweiReadingWriter::light).sum();
            texts.add(CONTENT.get("sang." + (light > 0 ? "SANG." : light < 0 ? "TOI." : "VUA.") + palace));
        }
        return texts;
    }

    /** A passage that names the palace it is about. */
    private static String about(String key, Palace palace) {
        return CONTENT.get(key).replace("{cung}", palace.displayName()).replace("{viec}", matter(palace));
    }

    private static String matter(Palace palace) {
        return switch (palace) {
            case MENH -> "bản thân bạn";
            case PHU_MAU -> "chuyện cha mẹ và người trên";
            case PHUC_DUC -> "đời sống tinh thần";
            case DIEN_TRACH -> "chuyện nhà cửa";
            case QUAN_LOC -> "chuyện công việc";
            case NO_BOC -> "chuyện bạn bè và đồng nghiệp";
            case THIEN_DI -> "việc đi lại và ra ngoài";
            case TAT_ACH -> "nếp sinh hoạt và sức bền";
            case TAI_BACH -> "chuyện tiền bạc";
            case TU_TUC -> "chuyện con cái";
            case PHU_THE -> "chuyện tình cảm";
            case HUYNH_DE -> "chuyện anh chị em";
        };
    }

    private static ZiweiChart.Cell borrowed(ZiweiChart chart, ZiweiChart.Cell cell) {
        return cell.majors().isEmpty() ? chart.opposite(cell) : cell;
    }

    /** Named configurations around Mệnh; each condition is cited in SOURCES.md. */
    static List<String> patterns(ZiweiChart chart) {
        ZiweiChart.Cell menh = chart.cell(Palace.MENH);
        List<ZiweiChart.Cell> frame = chart.frame(menh);
        Set<MajorStar> own = menh.majors().keySet();
        Set<MajorStar> seen = new java.util.HashSet<>();
        Set<String> hoa = new java.util.HashSet<>();
        frame.forEach(c -> {
            seen.addAll(c.majors().keySet());
            hoa.addAll(c.transforms());
        });
        int branch = menh.branch();
        List<String> found = new ArrayList<>();
        java.util.function.BiConsumer<String, Boolean> add = (key, holds) -> {
            if (holds) {
                found.add(key);
            }
        };
        add.accept("TU_PHU", seen.containsAll(Set.of(TU_VI, THIEN_PHU)));
        add.accept("PHU_TUONG", seen.containsAll(Set.of(THIEN_PHU, THIEN_TUONG)));
        add.accept("SAT_PHA_THAM", own.stream().anyMatch(Set.of(THAT_SAT, PHA_QUAN, THAM_LANG)::contains));
        add.accept("CO_NGUYET_DONG_LUONG", seen.containsAll(Set.of(THIEN_CO, THAI_AM, THIEN_DONG, THIEN_LUONG)));
        add.accept("CU_NHAT", own.containsAll(Set.of(CU_MON, THAI_DUONG)));
        add.accept("NHAT_NGUYET", frame.subList(1, 4).stream().flatMap(c -> c.majors().entrySet().stream())
                .filter(e -> (e.getKey() == THAI_DUONG || e.getKey() == THAI_AM) && light(e.getValue()) > 0)
                .count() == 2);
        add.accept("SAT_DAU", own.contains(THAT_SAT) && Set.of(1, 3, 7, 9).contains(branch));
        add.accept("THAM_HOA", own.contains(THAM_LANG)
                && (menh.minors().contains("Hỏa Tinh") || menh.minors().contains("Linh Tinh")));
        add.accept("THAM_VU", own.containsAll(Set.of(THAM_LANG, VU_KHUC)));
        List<String> beside = new ArrayList<>(chart.at(branch % 12 + 1).minors());
        beside.addAll(chart.at((branch + 10) % 12 + 1).minors());
        add.accept("GIAP_TA_HUU", beside.containsAll(List.of("Tả Phù", "Hữu Bật")));
        add.accept("LOC_MA", frame.stream().anyMatch(c -> c.minors().contains("Thiên Mã")
                && (c.minors().contains("Lộc Tồn") || c.transforms().contains("LOC"))));
        add.accept("KHOA_QUYEN_LOC", hoa.containsAll(Set.of("KHOA", "QUYEN", "LOC")));
        return found;
    }

    private static List<String> companions(ZiweiChart chart, ZiweiChart.Cell menh) {
        List<String> trine = chart.frame(menh).stream().flatMap(c -> c.minors().stream()).toList();
        List<String> texts = new ArrayList<>();
        Set<String> told = new java.util.HashSet<>();
        PAIRS.forEach((key, stars) -> {
            // a lone star must sit in Mệnh itself, a pair may gather from the trine
            if ((stars.size() == 1 ? menh.minors() : trine).containsAll(stars)) {
                texts.add(CONTENT.get("aux." + key));
                told.addAll(stars);
            }
        });
        menh.minors().stream().filter(s -> (HELPFUL.contains(s) || HARSH.contains(s)) && !told.contains(s))
                .forEach(s -> texts.add(about("sao." + s, Palace.MENH)));
        if (menh.tuan()) {
            texts.add(CONTENT.get("aux.TUAN"));
        }
        if (menh.triet()) {
            texts.add(CONTENT.get("aux.TRIET"));
        }
        texts.add(balance(chart, menh).sentence());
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
