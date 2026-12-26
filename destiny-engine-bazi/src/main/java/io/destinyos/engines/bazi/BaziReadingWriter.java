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
import java.util.EnumMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/** Turns a finished chart into the written reading and the signals that cite it. */
final class BaziReadingWriter {

    static final ContentTable CONTENT = ContentTable.load(BaziReadingWriter.class,
            "/content/bazi.txt", "/content/bazi-tru.txt", "/content/bazi-van.txt", "/content/bazi-doi.txt");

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
        strength.elementDegrees().entrySet().stream().sorted(Map.Entry.comparingByKey())
                .forEach(e -> {
                    if (e.getValue() == 0) {
                        needTexts.add(CONTENT.get("element." + key(e.getKey()) + ".missing"));
                    } else if (5L * e.getValue() >= 2L * strength.totalDegrees()) {
                        needTexts.add(CONTENT.get("element." + key(e.getKey()) + ".excess"));
                    }
                });

        String dayMasterName = name(dm) + " " + name(dm.element());
        String byDayMaster = "Nhật Chủ " + dayMasterName;
        String byLeading = star + " đứng đầu lá số";
        String byNeed = "Dụng Thần " + name(chart.dungThan().dungThan());
        String byPower = "Nhật Chủ " + (strength.vuong() ? "vượng" : "nhược");
        String bySpouse = "Chi ngày " + name(chart.dayPillar().branch()) + ", ẩn " + name(outlook.spouseGod());
        Reading reading = new Reading("Nhật Chủ " + dayMasterName, BASIS)
                .section("CHAN_DUNG", "Chân dung: Nhật Chủ " + dayMasterName, Dimension.OTHER,
                        CONTENT.get(stem + "portrait"))
                .because(byDayMaster)
                .section("MUA_SINH", "Mùa sinh của Nhật Chủ " + dayMasterName, Dimension.OTHER,
                        CONTENT.get("season." + dm + "." + season(chart.monthPillar().branch())))
                .because(byDayMaster + ", sinh tháng " + name(chart.monthPillar().branch()))
                .section("SUC_LUC", "Nhật Chủ " + (strength.vuong() ? "vượng" : "nhược"), Dimension.OTHER,
                        CONTENT.get(power + "general"), nearBoundary(strength) ? CONTENT.get("strength.near") : "")
                .because(byPower + ", xét tháng sinh và các can chi cùng phe")
                .section("NOI_BAT", "Nét nổi bật: " + star, Dimension.OTHER, godTexts)
                .because(byLeading)
                .section("GOC_KHUAT", "Góc khuất, theo " + star, Dimension.OTHER, CONTENT.get("goc." + leading))
                .because(byLeading)
                .section("CAN_GI", "Lá số này cần " + name(chart.dungThan().dungThan()), Dimension.OTHER, needTexts)
                .because(byNeed)
                .section("NGHE", "Sự nghiệp", Dimension.CAREER, CONTENT.get(stem + "career"),
                        CONTENT.get(need + "career"))
                .because(byDayMaster + ", " + byNeed)
                .section("CACH_LAM", "Cách làm việc, theo " + star, Dimension.CAREER,
                        CONTENT.get(god + "career"), CONTENT.get(power + "career"))
                .close(CONTENT.get(close + "career"))
                .because(byLeading + ", " + byPower)
                .section("SAI_CHO", "Dấu hiệu bạn đang ở sai chỗ", Dimension.CAREER, CONTENT.get("saicho." + dm))
                .because(byDayMaster)
                .section("TIEN_VAO", "Tiền bạc", Dimension.FINANCE, CONTENT.get(stem + "finance"),
                        CONTENT.get(god + "finance"), CONTENT.get(need + "finance"))
                .because(byDayMaster + ", " + star + ", " + byNeed)
                .section("TIEN_RA", "Tiền rời đi, theo " + star, Dimension.FINANCE,
                        CONTENT.get("tienra." + leading), CONTENT.get(power + "finance"))
                .close(CONTENT.get(close + "finance"))
                .because(byLeading + ", " + byPower)
                .section("BAN_DOI", "Cung phu thê", Dimension.RELATIONSHIP, spouse)
                .because(bySpouse)
                .section("CACH_YEU", "Cách bạn yêu", Dimension.RELATIONSHIP, CONTENT.get(stem + "relationship"),
                        CONTENT.get(god + "relationship"))
                .close(CONTENT.get(close + "relationship"))
                .because(byDayMaster + ", " + star)
                .section("XUNG_DOT", "Xung đột hay lặp lại, theo " + star, Dimension.RELATIONSHIP,
                        CONTENT.get("xungdot." + leading), CONTENT.get(power + "relationship"))
                .because(byLeading + ", " + byPower)
                .section("NGUOI_NEN_GAN", "Người nên ở gần", Dimension.RELATIONSHIP,
                        CONTENT.get(need + "relationship"))
                .because(byNeed);
        pillarSections(reading, chart);
        needSections(reading, chart);
        lifeSections(reading, chart);

        int birthYear = chart.localSolarDateTime().getYear();
        BaziOutlook.Period luck = outlook.luck();
        if (luck != null) {
            reading.meaning(Dimension.TIMING, periodText("daivan", luck));
        }
        for (BaziOutlook.Period p : outlook.decades()) {
            reading.period("Đại Vận, mỗi chặng mười năm", p.fromYear() + " đến " + p.toYear(),
                    "Vận " + name(p.stem()) + " " + name(p.branch()) + ", " + name(p.god()),
                    p.equals(luck), p.lean(), meetings(p, periodText("daivan", p)),
                    // Work and marriage mean nothing to a child's decade, nor a career to a very old one.
                    p.fromYear() - birthYear < 15 || p.fromYear() - birthYear > 65 ? List.of()
                            : java.util.stream.Stream.concat(areas("van", p).stream(), java.util.stream.Stream.of(
                                    "Nửa sau của chặng\n" + CONTENT.get("vanchi." + p.branchGod() + lean(p.branchLean()))))
                            .toList());
        }
        BaziOutlook.Period year = outlook.year();
        if (year != null) {
            List<String> texts = new ArrayList<>(List.of(periodText("luunien", year)));
            year.clashes().forEach(p -> texts.add(CONTENT.get("yearxung." + p)));
            year.combines().forEach(p -> texts.add(CONTENT.get("yearhop." + p)));
            reading.section("NAM_NAY", "Năm " + year.fromYear() + " " + name(year.stem()) + " "
                    + name(year.branch()), Dimension.TIMING, texts)
                    .because("Can năm " + name(year.stem()) + " là " + name(year.god()));
            reading.meaning(Dimension.DECISION, texts.get(0));
            if (luck == null) {
                reading.meaning(Dimension.TIMING, texts.get(0));
            }
        }
        for (BaziOutlook.Period p : outlook.years()) {
            // The first of the ten is this year, already told in NAM_NAY.
            List<String> deep = new ArrayList<>(p.equals(year) ? List.of() : meetings(p, periodText("luunien", p), "year"));
            if (p.fromYear() - birthYear >= 16) {
                deep.addAll(areas("nam", p));
            }
            if (!deep.isEmpty()) {
                reading.period("Mười năm tới, từng năm một", String.valueOf(p.fromYear()),
                        p.fromYear() + " " + name(p.stem()) + " " + name(p.branch()) + ", " + name(p.god()),
                        p.equals(year), p.lean(), List.of(), p.equals(year) ? deep
                                // Written for the running year; the other nine are not "năm nay".
                                : deep.stream().map(t -> t.replace("ăm nay", "ăm này")).toList());
            }
        }
        Set<String> toldMonths = new HashSet<>();
        if (monthNow > 0 && monthNow <= outlook.months().size()) {
            toldMonths.add(periodText("thangsau", outlook.months().get(monthNow - 1)));
        }
        for (int i = 0; i < outlook.months().size(); i++) {
            BaziOutlook.Period p = outlook.months().get(i);
            reading.period("Mười hai tháng tiết khí năm " + p.fromYear(), MONTH_SPANS.get(i),
                    "Tháng " + name(p.stem()) + " " + name(p.branch()) + ", " + name(p.god()),
                    i + 1 == monthNow, p.lean(), List.of(periodText("thang", p)),
                    // Twelve months share ten gods; the longer passage is told once, in the running month if it can be.
                    i + 1 == monthNow || toldMonths.add(periodText("thangsau", p)) ? List.of(periodText("thangsau", p)) : List.of());
        }
        reading.section("MAU_HUONG", "Màu, hướng, giờ hợp hành " + name(chart.dungThan().dungThan()),
                        Dimension.DAILY, CONTENT.get(need + "daily"))
                .because(byNeed)
                .section("NEN_LAM", "Lời khuyên", Dimension.DECISION, CONTENT.get(power + "advice"))
                .because(byPower);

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
        return meetings(period, text, "van");
    }

    private static List<String> meetings(BaziOutlook.Period period, String text, String table) {
        List<String> texts = new ArrayList<>(List.of(text));
        period.clashes().forEach(p -> texts.add(CONTENT.get(table + "xung." + p)));
        period.combines().forEach(p -> texts.add(CONTENT.get(table + "hop." + p)));
        return texts;
    }

    /** The same stretch of time read for work, money and love, each under its label. */
    private static List<String> areas(String table, BaziOutlook.Period p) {
        String key = table + "." + p.god() + lean(p) + ".";
        return List.of("Nghề\n" + CONTENT.get(key + "career"), "Tiền\n" + CONTENT.get(key + "finance"),
                "Tình cảm\n" + CONTENT.get(key + "relationship"));
    }

    /** The four pillars one by one, how they meet, and all ten gods; the volume only. */
    private static void pillarSections(Reading reading, BaziChart chart) {
        BaziPillar day = chart.dayPillar();
        reading.deep("NHAT_TRU", "Nhật trụ " + name(day.stem()) + " " + name(day.branch()), Dimension.OTHER,
                "Trụ ngày " + name(day.stem()) + " " + name(day.branch()) + ", chi ẩn " + name(principal(day)),
                List.of(CONTENT.get("ngay." + day.stem() + "_" + day.branch())));
        for (BaziPillar p : chart.pillars()) {
            if (p.position() == PillarPosition.DAY) {
                continue;
            }
            String where = name(p.position());
            reading.deep("TRU_" + (p.position() == PillarPosition.YEAR ? "NAM"
                            : p.position() == PillarPosition.MONTH ? "THANG" : "GIO"),
                    "Trụ " + where + " " + name(p.stem()) + " " + name(p.branch()) + switch (p.position()) {
                        case YEAR -> ": gốc gác và tuổi nhỏ";
                        case MONTH -> ": nghề và quãng trẻ";
                        default -> ": con cái và quãng sau";
                    }, Dimension.OTHER,
                    name(p.stemTenGod()) + " ở can " + where + ", " + name(principal(p)) + " ẩn trong chi " + where,
                    List.of(CONTENT.get("tru." + p.position() + "." + p.stemTenGod()),
                            CONTENT.get("chi." + p.position() + "." + principal(p))));
        }

        List<String> meet = new ArrayList<>();
        List<String> meetWhy = new ArrayList<>();
        List<BaziPillar> pillars = chart.pillars();
        for (int i = 0; i < pillars.size(); i++) {
            for (int j = i + 1; j < pillars.size(); j++) {
                EarthlyBranch a = pillars.get(i).branch();
                EarthlyBranch b = pillars.get(j).branch();
                String kind = BranchRelations.isLucXung(a, b) ? "xung"
                        : BranchRelations.LUC_HOP.stream().anyMatch(h -> h.matches(a, b)) ? "hop" : null;
                if (kind != null) {
                    meet.add(CONTENT.get("gap." + kind + "." + pillars.get(i).position() + "_"
                            + pillars.get(j).position()));
                    meetWhy.add(name(a) + " (" + name(pillars.get(i).position()) + ") "
                            + (kind.equals("hop") ? "hợp " : "xung ") + name(b) + " ("
                            + name(pillars.get(j).position()) + ")");
                }
            }
        }
        reading.deep("GAP_NHAU", "Các trụ gặp nhau", Dimension.OTHER, String.join(", ", meetWhy), meet);

        Map<TenGod, Integer> count = godCount(chart);
        godsBy(reading, "Thập Thần có nhiều", "many", count);
        godsBy(reading, "Thập Thần vừa phải", "some", count);
        godsBy(reading, "Thập Thần vắng mặt", "none", count);

        DayMasterStrength strength = chart.dayMasterStrength();
        List<FiveElement> mid = strength.elementDegrees().entrySet().stream()
                .filter(e -> e.getValue() > 0 && 5L * e.getValue() < 2L * strength.totalDegrees())
                .map(Map.Entry::getKey).sorted().toList();
        reading.deep("HANH_VUA", "Những hành ở mức vừa", Dimension.OTHER,
                String.join(", ", mid.stream().map(BaziReadingWriter::name).toList())
                        + " có mặt mà không lấn các hành khác",
                mid.stream().map(e -> CONTENT.get("hanh." + key(e) + ".mid")).toList());
    }

    /** The pattern, the season's own need, and the elements that help or crowd; the volume only. */
    private static void needSections(Reading reading, BaziChart chart) {
        var need = chart.dungThan();
        reading.deep("CACH_CUC", "Cách cục của lá số", Dimension.OTHER,
                "Cách " + name(need.pattern()) + ", lấy từ chi tháng " + name(chart.monthPillar().branch()),
                List.of(CONTENT.get("cach." + need.pattern())));
        if (need.climate() != null) {
            reading.deep("DIEU_HAU", "Lá số xin thêm " + name(need.climate()) + " vì mùa sinh", Dimension.OTHER,
                    "Điều Hầu, sinh tháng " + name(chart.monthPillar().branch()),
                    List.of(CONTENT.get("dieuhau." + key(need.climate()))));
        }
        reading.deep("HY_THAN", "Hành đi cùng bạn", Dimension.OTHER, "Hỷ Thần " + names(need.hyThan()),
                need.hyThan().stream().map(e -> CONTENT.get("hy." + key(e))).toList());
        reading.deep("KY_THAN", "Phần nên bớt", Dimension.OTHER, "Kỵ Thần " + names(need.kyThan()),
                need.kyThan().stream().map(e -> CONTENT.get("ky." + key(e))).toList());
    }

    private static String names(List<FiveElement> elements) {
        return String.join(", ", elements.stream().map(BaziReadingWriter::name).toList());
    }

    private static String name(BaziDungThanResolver.Pattern p) {
        return switch (p) {
            case KIEN_LOC -> "Kiến Lộc";
            case KINH_DUONG -> "Kình Dương";
            default -> name(TenGod.valueOf(p.name()));
        };
    }

    private static void godsBy(Reading reading, String title, String level, Map<TenGod, Integer> count) {
        List<TenGod> gods = java.util.Arrays.stream(TenGod.values())
                .filter(g -> level(count.getOrDefault(g, 0)).equals(level)).toList();
        reading.deep("MUOI_THAN", title, Dimension.OTHER, "Đếm trên can lộ và tàng can: "
                        + String.join(", ", gods.stream().map(g -> name(g) + " " + count.getOrDefault(g, 0)).toList()),
                gods.stream().map(g -> CONTENT.get("dem." + g + "." + level)).toList());
    }

    /** Eight matters of life, each read from one fact of the chart; the volume only. */
    private static void lifeSections(Reading reading, BaziChart chart) {
        Map<TenGod, Integer> count = godCount(chart);
        String tai = level(sum(count, "TAI"));
        String an = level(sum(count, "AN"));
        String ty = level(sum(count, "TY"));
        String leading = group(chart.outlook().leadingGod());
        String byLeading = name(chart.outlook().leadingGod()) + " đứng đầu lá số";
        boolean strong = chart.dayMasterStrength().vuong();
        String power = strong ? "VUONG" : "NHUOC";
        String need = key(chart.dungThan().dungThan());
        String byNeed = "Dụng Thần " + name(chart.dungThan().dungThan());
        FiveElement self = chart.dayPillar().stem().element();

        reading.deep("CHA_ME", "Cha mẹ", Dimension.RELATIONSHIP,
                "Tài tinh " + sum(count, "TAI") + ", Ấn tinh " + sum(count, "AN"),
                List.of(CONTENT.get("chame.TAI." + tai), CONTENT.get("chame.AN." + an)));
        reading.deep("ANH_CHI_EM", "Anh chị em và bạn thân", Dimension.RELATIONSHIP,
                "Tỷ Kiếp " + sum(count, "TY") + ", Nhật Chủ " + (strong ? "vượng" : "nhược"),
                List.of(CONTENT.get("anhem." + ty + "." + power)));
        if (chart.hourPillar() != null) {
            TenGod hour = chart.hourPillar().stemTenGod();
            reading.deep("CON_CAI", "Con cái và người nhỏ hơn bạn", Dimension.RELATIONSHIP,
                    name(hour) + " ở can giờ", List.of(CONTENT.get("concai." + group(hour))));
        }
        reading.deep("HOC_HANH", "Học hành", Dimension.OTHER, "Ấn tinh " + sum(count, "AN") + ", " + byLeading,
                List.of(CONTENT.get("hoc.AN." + an), CONTENT.get("hoc." + leading)));
        reading.deep("NHA_CUA", "Nhà cửa và chốn ở", Dimension.OTHER, byNeed, List.of(CONTENT.get("nhacua." + need)));
        boolean horse = chart.outlook().stars().contains(BaziOutlook.ShenSha.DICH_MA);
        reading.deep("DI_XA", "Những chuyến đi xa", Dimension.OTHER,
                (horse ? "Có" : "Không có") + " Dịch Mã, " + byLeading,
                List.of(CONTENT.get("dixa." + (horse ? "co" : "khong")), CONTENT.get("dixa." + leading)));
        reading.deep("SUC_BEN", "Sức bền và nhịp sống", Dimension.OTHER,
                "Nhật Chủ " + name(self) + ", " + (strong ? "vượng" : "nhược"),
                List.of(CONTENT.get("sucben." + key(self)), CONTENT.get("sucben." + power)));
        boolean noble = chart.outlook().stars().contains(BaziOutlook.ShenSha.THIEN_AT);
        reading.deep("QUY_NHAN", "Người đỡ đường", Dimension.RELATIONSHIP,
                (noble ? "Có" : "Không có") + " Thiên Ất Quý Nhân, " + byNeed,
                List.of(CONTENT.get("quynhan." + (noble ? "co" : "khong")), CONTENT.get("quynhan." + need)));
    }

    /** Visible stems and every hidden stem; the day stem is the reader and has no role. */
    private static Map<TenGod, Integer> godCount(BaziChart chart) {
        Map<TenGod, Integer> count = new EnumMap<>(TenGod.class);
        for (BaziPillar p : chart.pillars()) {
            if (p.position() != PillarPosition.DAY) {
                count.merge(p.stemTenGod(), 1, Integer::sum);
            }
            p.hiddenStemTenGods().forEach(g -> count.merge(g, 1, Integer::sum));
        }
        return count;
    }

    private static int sum(Map<TenGod, Integer> count, String group) {
        return count.entrySet().stream().filter(e -> group(e.getKey()).equals(group))
                .mapToInt(Map.Entry::getValue).sum();
    }

    /** Three or more reads as many: this project's own line, it changes no result. */
    private static String level(int count) {
        return count == 0 ? "none" : count < 3 ? "some" : "many";
    }

    private static String group(TenGod god) {
        return List.of("TY", "THUC", "TAI", "QUAN", "AN").get(god.ordinal() / 2);
    }

    private static TenGod principal(BaziPillar p) {
        return p.hiddenStemTenGods().get(0);
    }

    private static String periodText(String table, BaziOutlook.Period period) {
        return CONTENT.get(table + "." + period.god() + lean(period));
    }

    private static String lean(BaziOutlook.Period period) {
        return lean(period.lean());
    }

    private static String lean(int lean) {
        return lean > 0 ? ".good" : lean < 0 ? ".bad" : ".mid";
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

    private static String name(PillarPosition p) {
        return List.of("năm", "tháng", "ngày", "giờ").get(p.ordinal());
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
