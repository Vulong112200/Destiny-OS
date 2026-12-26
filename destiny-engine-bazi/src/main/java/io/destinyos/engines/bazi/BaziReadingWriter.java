package io.destinyos.engines.bazi;

import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.HeavenlyStem;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import io.destinyos.core.signal.Signal;
import io.destinyos.core.signal.Strength;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/** Turns a finished chart into the written reading and the signals that cite it. */
final class BaziReadingWriter {

    static final ContentTable CONTENT = ContentTable.load(BaziReadingWriter.class, "/content/bazi.txt");

    static final String BASIS = "Luận theo phái Tử Bình: năm tính từ Lập Xuân, tháng theo tiết khí, "
            + "Dụng Thần theo Thiệu Vĩ Hoa và có xét Điều Hầu theo mùa sinh.";

    private BaziReadingWriter() {
    }

    /** Usual start and end of each solar-term month, Dần first; the real instants move by a day or so. */
    private static final List<String> MONTH_SPANS = List.of("4/2 đến 5/3", "6/3 đến 4/4", "5/4 đến 5/5",
            "6/5 đến 5/6", "6/6 đến 6/7", "7/7 đến 7/8", "8/8 đến 7/9", "8/9 đến 7/10", "8/10 đến 6/11",
            "7/11 đến 6/12", "7/12 đến 5/1", "6/1 đến 3/2");

    /**
     * Whether the vượng/nhược share is within three points of the 40% line.
     * The three is this project's own margin for a caution; it changes no result.
     */
    static boolean nearBoundary(DayMasterStrength s) {
        return Math.abs(100L * s.ownSideDegrees() - 40L * s.totalDegrees()) <= 3L * s.totalDegrees();
    }

    /** @param monthNow solar-term month at the time of reading, Dần = 1; 0 when unknown */
    static Evidence write(BaziChart chart, int monthNow) {
        HeavenlyStem dm = chart.dayPillar().stem();
        BaziOutlook outlook = chart.outlook();
        DayMasterStrength strength = chart.dayMasterStrength();
        String stem = "dm." + dm + ".";
        String power = "strength." + (strength.vuong() ? "VUONG" : "NHUOC") + ".";
        TenGod leading = outlook.leadingGod();
        String star = name(leading);
        String god = "god." + leading + ".";
        String need = "dungthan." + key(chart.dungThan().dungThan()) + ".";
        String close = "close." + key(chart.dungThan().dungThan()) + ".";
        String spouse = CONTENT.get("spouse." + outlook.spouseGod());

        List<String> godTexts = new ArrayList<>(List.of(CONTENT.get(god + "general")));
        outlook.stars().forEach(s -> godTexts.add(CONTENT.get("shensha." + s)));

        List<String> needTexts = new ArrayList<>(List.of(CONTENT.get(need + "general")));
        strength.elementDegrees().entrySet().stream().sorted(java.util.Map.Entry.comparingByKey())
                .forEach(e -> {
                    if (e.getValue() == 0) {
                        needTexts.add(CONTENT.get("element." + key(e.getKey()) + ".missing"));
                    } else if (5L * e.getValue() >= 2L * strength.totalDegrees()) {
                        needTexts.add(CONTENT.get("element." + key(e.getKey()) + ".excess"));
                    }
                });

        String dayMasterName = name(dm) + " " + name(dm.element());
        Reading reading = new Reading("Nhật Chủ " + dayMasterName, BASIS)
                .section("CHAN_DUNG", "Chân dung: Nhật Chủ " + dayMasterName, Dimension.OTHER,
                        CONTENT.get(stem + "portrait"))
                .section("MUA_SINH", "Mùa sinh của Nhật Chủ " + dayMasterName, Dimension.OTHER,
                        CONTENT.get("season." + dm + "." + season(chart.monthPillar().branch())))
                .section("SUC_LUC", "Nhật Chủ " + (strength.vuong() ? "vượng" : "nhược"), Dimension.OTHER,
                        CONTENT.get(power + "general"), nearBoundary(strength) ? CONTENT.get("strength.near") : "")
                .section("NOI_BAT", "Nét nổi bật: " + star, Dimension.OTHER, godTexts)
                .section("GOC_KHUAT", "Góc khuất, theo " + star, Dimension.OTHER, CONTENT.get("goc." + leading))
                .section("CAN_GI", "Lá số này cần " + name(chart.dungThan().dungThan()), Dimension.OTHER, needTexts)
                .section("NGHE", "Sự nghiệp", Dimension.CAREER, CONTENT.get(stem + "career"),
                        CONTENT.get(need + "career"))
                .section("CACH_LAM", "Cách làm việc, theo " + star, Dimension.CAREER,
                        CONTENT.get(god + "career"), CONTENT.get(power + "career"))
                .close(CONTENT.get(close + "career"))
                .section("SAI_CHO", "Dấu hiệu bạn đang ở sai chỗ", Dimension.CAREER, CONTENT.get("saicho." + dm))
                .section("TIEN_VAO", "Tiền bạc", Dimension.FINANCE, CONTENT.get(stem + "finance"),
                        CONTENT.get(god + "finance"), CONTENT.get(need + "finance"))
                .section("TIEN_RA", "Tiền rời đi, theo " + star, Dimension.FINANCE,
                        CONTENT.get("tienra." + leading), CONTENT.get(power + "finance"))
                .close(CONTENT.get(close + "finance"))
                .section("BAN_DOI", "Cung phu thê", Dimension.RELATIONSHIP, spouse)
                .section("CACH_YEU", "Cách bạn yêu", Dimension.RELATIONSHIP, CONTENT.get(stem + "relationship"),
                        CONTENT.get(god + "relationship"))
                .close(CONTENT.get(close + "relationship"))
                .section("XUNG_DOT", "Xung đột hay lặp lại, theo " + star, Dimension.RELATIONSHIP,
                        CONTENT.get("xungdot." + leading), CONTENT.get(power + "relationship"))
                .section("NGUOI_NEN_GAN", "Người nên ở gần", Dimension.RELATIONSHIP,
                        CONTENT.get(need + "relationship"));

        BaziOutlook.Period luck = outlook.luck();
        if (luck != null) {
            reading.meaning(Dimension.TIMING, periodText("daivan", luck));
        }
        for (BaziOutlook.Period p : outlook.decades()) {
            reading.period("Đại Vận, mỗi chặng mười năm", p.fromYear() + " đến " + p.toYear(),
                    "Vận " + name(p.stem()) + " " + name(p.branch()) + ", " + name(p.god()),
                    p.equals(luck), p.lean(), meetings(p, periodText("daivan", p)));
        }
        BaziOutlook.Period year = outlook.year();
        if (year != null) {
            List<String> texts = new ArrayList<>(List.of(periodText("luunien", year)));
            year.clashes().forEach(p -> texts.add(CONTENT.get("yearxung." + p)));
            year.combines().forEach(p -> texts.add(CONTENT.get("yearhop." + p)));
            reading.section("NAM_NAY", "Năm " + year.fromYear() + " " + name(year.stem()) + " "
                    + name(year.branch()), Dimension.TIMING, texts);
            reading.meaning(Dimension.DECISION, texts.get(0));
            if (luck == null) {
                reading.meaning(Dimension.TIMING, texts.get(0));
            }
        }
        for (int i = 0; i < outlook.months().size(); i++) {
            BaziOutlook.Period p = outlook.months().get(i);
            reading.period("Mười hai tháng tiết khí năm " + p.fromYear(), MONTH_SPANS.get(i),
                    "Tháng " + name(p.stem()) + " " + name(p.branch()) + ", " + name(p.god()),
                    i + 1 == monthNow, p.lean(), List.of(periodText("thang", p)));
        }
        reading.section("MAU_HUONG", "Màu, hướng, giờ hợp hành " + name(chart.dungThan().dungThan()),
                        Dimension.DAILY, CONTENT.get(need + "daily"))
                .section("NEN_LAM", "Lời khuyên", Dimension.DECISION, CONTENT.get(power + "advice"));

        return reading
                .meaning(Dimension.CAREER, CONTENT.get(god + "career"))
                .meaning(Dimension.FINANCE, CONTENT.get(god + "finance"))
                .meaning(Dimension.RELATIONSHIP, spouse)
                .meaning(Dimension.DAILY, CONTENT.get(need + "daily"))
                .toEvidence(BaziEngine.ENGINE_ID, BaziEngine.SCHOOL, BaziEngine.RULE_VERSION);
    }

    /**
     * One signal per life area. The natal element behind the area (Quan Sát
     * for career, Tài for money, the spouse palace for love) and the current
     * period each push one way; when they disagree the area reads as neutral.
     */
    static List<Signal> signals(BaziChart chart, String evidenceId) {
        FiveElement dm = chart.dayPillar().stem().element();
        BaziOutlook outlook = chart.outlook();
        int luck = push(outlook.luck());
        int year = push(outlook.year());
        int spouse = Integer.signum(BaziOutlook.leaning(chart.dayPillar().branchElement(), chart.dungThan()));
        if (outlook.year() != null) {
            spouse -= outlook.year().clashes().contains(PillarPosition.DAY) ? 1 : 0;
            spouse += outlook.year().combines().contains(PillarPosition.DAY) ? 1 : 0;
        }
        List<Signal> signals = new ArrayList<>();
        signals.add(signal(Dimension.CAREER, natal(dm.controlledBy(), chart) + luck, evidenceId));
        signals.add(signal(Dimension.FINANCE, natal(dm.controls(), chart) + luck, evidenceId));
        signals.add(signal(Dimension.RELATIONSHIP, spouse, evidenceId));
        if (outlook.year() != null) {
            signals.add(signal(Dimension.TIMING, luck == 0 ? year : 2 * luck, evidenceId));
            signals.add(signal(Dimension.DECISION, year, evidenceId));
        }
        signals.add(signal(Dimension.DAILY, 0, evidenceId));
        return List.copyOf(signals);
    }

    private static int natal(FiveElement element, BaziChart chart) {
        return Integer.signum(BaziOutlook.leaning(element, chart.dungThan()));
    }

    private static int push(BaziOutlook.Period period) {
        return period == null ? 0 : period.lean();
    }

    private static Signal signal(Dimension dimension, int push, String evidenceId) {
        return new Signal(UUID.randomUUID().toString(), BaziEngine.ENGINE_ID, BaziEngine.SCHOOL,
                dimension, "BAZI_" + dimension,
                push > 0 ? Polarity.SUPPORT : push < 0 ? Polarity.CAUTION : Polarity.NEUTRAL,
                Math.abs(push) >= 2 ? Strength.STRONG : Strength.MEDIUM,
                Applicability.HIGH, false, List.of(evidenceId), null);
    }

    private static List<String> meetings(BaziOutlook.Period period, String text) {
        List<String> texts = new ArrayList<>(List.of(text));
        period.clashes().forEach(p -> texts.add(CONTENT.get("vanxung." + p)));
        period.combines().forEach(p -> texts.add(CONTENT.get("vanhop." + p)));
        return texts;
    }

    private static String periodText(String table, BaziOutlook.Period period) {
        return CONTENT.get(table + "." + period.god() + (period.lean() > 0 ? ".good" : period.lean() < 0 ? ".bad" : ".mid"));
    }

    private static String season(EarthlyBranch month) {
        return switch (month) {
            case TIGER, RABBIT, DRAGON -> "XUAN";
            case SNAKE, HORSE, GOAT -> "HA";
            case MONKEY, ROOSTER, DOG -> "THU";
            case PIG, RAT, OX -> "DONG";
        };
    }

    private static String key(FiveElement e) {
        return switch (e) {
            case WOOD -> "MOC";
            case FIRE -> "HOA";
            case EARTH -> "THO";
            case METAL -> "KIM";
            case WATER -> "THUY";
        };
    }

    // Engines may not depend on destiny-i18n, and section titles are prose.
    private static String name(FiveElement e) {
        return switch (e) {
            case WOOD -> "Mộc";
            case FIRE -> "Hỏa";
            case EARTH -> "Thổ";
            case METAL -> "Kim";
            case WATER -> "Thủy";
        };
    }

    private static String name(HeavenlyStem s) {
        return List.of("Giáp", "Ất", "Bính", "Đinh", "Mậu", "Kỷ", "Canh", "Tân", "Nhâm", "Quý")
                .get(s.ordinal());
    }

    private static String name(EarthlyBranch b) {
        return List.of("Tý", "Sửu", "Dần", "Mão", "Thìn", "Tỵ", "Ngọ", "Mùi", "Thân", "Dậu", "Tuất",
                "Hợi").get(b.ordinal());
    }

    private static String name(TenGod g) {
        return switch (g) {
            case TY_KIEN -> "Tỷ Kiên";
            case KIEP_TAI -> "Kiếp Tài";
            case THUC_THAN -> "Thực Thần";
            case THUONG_QUAN -> "Thương Quan";
            case THIEN_TAI -> "Thiên Tài";
            case CHINH_TAI -> "Chính Tài";
            case THAT_SAT -> "Thất Sát";
            case CHINH_QUAN -> "Chính Quan";
            case THIEN_AN -> "Thiên Ấn";
            case CHINH_AN -> "Chính Ấn";
        };
    }
}
