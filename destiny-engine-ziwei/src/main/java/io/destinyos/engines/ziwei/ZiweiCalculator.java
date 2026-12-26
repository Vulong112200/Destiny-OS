package io.destinyos.engines.ziwei;

import static io.destinyos.engines.ziwei.MajorStar.*;

import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.LunarDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * An sao by the Thiên Lương school, following doanguyen/lasotuvi (MIT, © 2016
 * doanguyen); {@code ZiweiReferenceTest} pins charts that program produced.
 * Positions run Tý = 1 … Hợi = 12 and stems Giáp = 1 … Quý = 10, as in the
 * reference, so the two can be read side by side.
 *
 * <p>A leap month counts as the month it repeats.
 */
final class ZiweiCalculator {

    private static final String[] TRANSFORM_KEYS = {"LOC", "QUYEN", "KHOA", "KY"};
    private static final String VAN_XUONG = "Văn Xương";
    private static final String VAN_KHUC = "Văn Khúc";
    private static final String HUU_BAT = "Hữu Bật";

    /** Stars that receive Lộc, Quyền, Khoa, Kỵ, one row per year stem from Giáp. */
    private static final Object[][] TRANSFORMS = {
            {LIEM_TRINH, PHA_QUAN, VU_KHUC, THAI_DUONG},
            {THIEN_CO, THIEN_LUONG, TU_VI, THAI_AM},
            {THIEN_DONG, THIEN_CO, VAN_XUONG, LIEM_TRINH},
            {THAI_AM, THIEN_DONG, THIEN_CO, CU_MON},
            {THAM_LANG, THAI_AM, HUU_BAT, THIEN_CO},
            {VU_KHUC, THAM_LANG, THIEN_LUONG, VAN_KHUC},
            {THAI_DUONG, VU_KHUC, THIEN_DONG, THAI_AM},
            {CU_MON, THAI_DUONG, VAN_KHUC, VAN_XUONG},
            {THIEN_LUONG, TU_VI, THIEN_PHU, VU_KHUC},
            {PHA_QUAN, CU_MON, THAI_AM, THAM_LANG}};

    private static final String[] LOC_TON_RING = {"Bác Sỹ", "Lực Sĩ", "Thanh Long", "Tiểu Hao",
            "Tướng Quân", "Tấu Thư", "Phi Liêm", "Hỷ Thần", "Bệnh Phù", "Đại Hao", "Phục Binh", "Quan Phủ"};
    private static final String[] THAI_TUE_RING = {"Thái Tuế", "Thiếu Dương", "Tang Môn", "Thiếu Âm",
            "Quan Phù", "Tử Phù", "Tuế Phá", "Long Đức", "Bạch Hổ", "Phúc Đức", "Điếu Khách", "Trực Phù"};
    private static final String[] TRANG_SINH_RING = {"Tràng Sinh", "Mộc Dục", "Quan Đới", "Lâm Quan",
            "Đế Vượng", "Suy", "Bệnh", "Tử", "Mộ", "Tuyệt", "Thai", "Dưỡng"};

    private ZiweiCalculator() {
    }

    /** Which natal branch the Tứ Hóa of a year stem falls on, by LOC, QUYEN, KHOA, KY. */
    static Map<String, Integer> transformsOf(ZiweiChart chart, int stem) {
        Map<String, Integer> where = new java.util.LinkedHashMap<>();
        for (int i = 0; i < 4; i++) {
            Object star = TRANSFORMS[stem - 1][i];
            where.put(TRANSFORM_KEYS[i], chart.cells().stream()
                    .filter(c -> star instanceof MajorStar m ? c.majors().containsKey(m) : c.minors().contains(star))
                    .findFirst().orElseThrow().branch());
        }
        return where;
    }

    static ZiweiChart compute(LunarDate lunar, int hour, boolean male) {
        int day = lunar.day();
        int month = lunar.month();
        int can = Math.floorMod(lunar.year() + 6, 10) + 1;
        int chi = Math.floorMod(lunar.year() + 8, 12) + 1;
        int sex = male ? 1 : -1;
        int way = chi % 2 == 1 ? sex : -sex; // Dương nam, âm nữ go forward

        int menh = shift(3 + month - 1 - hour + 1);
        int than = shift(3 + month - 1 + hour - 1);
        FiveElement cuc = napAm(stemOf(menh, can), menh);
        int cucNumber = switch (cuc) {
            case WATER -> 2;
            case WOOD -> 3;
            case METAL -> 4;
            case EARTH -> 5;
            case FIRE -> 6;
        };

        Map<MajorStar, Integer> major = new EnumMap<>(MajorStar.class);
        int tuVi = tuVi(cucNumber, day);
        major.put(TU_VI, tuVi);
        major.put(LIEM_TRINH, shift(tuVi + 4));
        major.put(THIEN_DONG, shift(tuVi + 7));
        major.put(VU_KHUC, shift(tuVi + 8));
        major.put(THAI_DUONG, shift(tuVi + 9));
        major.put(THIEN_CO, shift(tuVi + 11));
        int thienPhu = shift(6 - tuVi);
        major.put(THIEN_PHU, thienPhu);
        major.put(THAI_AM, shift(thienPhu + 1));
        major.put(THAM_LANG, shift(thienPhu + 2));
        major.put(CU_MON, shift(thienPhu + 3));
        major.put(THIEN_TUONG, shift(thienPhu + 4));
        major.put(THIEN_LUONG, shift(thienPhu + 5));
        major.put(THAT_SAT, shift(thienPhu + 6));
        major.put(PHA_QUAN, shift(thienPhu + 10));

        List<List<String>> minor = new ArrayList<>();
        for (int i = 0; i <= 12; i++) {
            minor.add(new ArrayList<>());
        }
        int locTon = pick(can, 3, 4, 6, 7, 6, 7, 9, 10, 12, 1);
        put(minor, locTon, "Lộc Tồn");
        put(minor, locTon + 1, "Kình Dương");
        put(minor, locTon - 1, "Đà La");
        int hopChi = (chi - 1) % 4; // the four Tam Hợp groups: Thân Tý Thìn, Tỵ Dậu Sửu, Dần Ngọ Tuất, Hợi Mão Mùi
        placeFireAndBell(minor, hopChi, hour, way);
        int diaKiep = shift(11 + hour);
        put(minor, diaKiep, "Địa Kiếp");
        put(minor, 24 - diaKiep, "Địa Không");
        int vanKhuc = shift(5 + hour - 1);
        int vanXuong = shift(4 - vanKhuc);
        put(minor, vanXuong, VAN_XUONG);
        put(minor, vanKhuc, VAN_KHUC);
        int taPhu = shift(5 + month - 1);
        int huuBat = shift(4 - taPhu);
        put(minor, taPhu, "Tả Phù");
        put(minor, huuBat, HUU_BAT);
        int thienKhoi = pick(can, 2, 1, 12, 10, 8, 1, 8, 7, 6, 4);
        put(minor, thienKhoi, "Thiên Khôi");
        put(minor, 10 - thienKhoi, "Thiên Việt");
        int hongLoan = shift(4 - chi + 1);
        put(minor, hongLoan, "Hồng Loan");
        put(minor, hongLoan + 6, "Thiên Hỷ");
        int thienMa = pick(hopChi + 1, 3, 12, 9, 6);
        put(minor, thienMa, "Thiên Mã");
        put(minor, thienMa + 2, "Hoa Cái");
        put(minor, thienMa + 3, "Kiếp Sát");
        put(minor, thienMa + 7, "Đào Hoa");
        int longTri = shift(5 + chi - 1);
        put(minor, longTri, "Long Trì");
        put(minor, 4 - longTri, "Phượng Các", "Giải Thần");
        int tamThai = shift(5 + month + day - 2);
        put(minor, tamThai, "Tam Thai");
        put(minor, 4 - tamThai, "Bát Tọa");
        int anQuang = shift(vanXuong + day - 2);
        put(minor, anQuang, "Ân Quang");
        put(minor, 4 - anQuang, "Thiên Quý");
        put(minor, 7 + chi - 1, "Thiên Hư");
        put(minor, 7 - chi + 1, "Thiên Khốc");
        put(minor, menh + chi - 1, "Thiên Tài");
        put(minor, than + chi - 1, "Thiên Thọ");
        put(minor, pick(can, 8, 5, 6, 3, 4, 10, 12, 10, 11, 7), "Thiên Quan");
        put(minor, pick(can, 10, 9, 1, 12, 4, 3, 7, 6, 7, 6), "Thiên Phúc");
        int thienHinh = shift(10 + month - 1);
        put(minor, thienHinh, "Thiên Hình");
        put(minor, thienHinh + 4, "Thiên Riêu", "Thiên Y");
        int coThan = pick(chi, 3, 3, 6, 6, 6, 9, 9, 9, 12, 12, 12, 3);
        put(minor, coThan, "Cô Thần");
        put(minor, coThan - 4, "Quả Tú");
        put(minor, locTon + 3, "Văn Tinh");
        put(minor, locTon + 5, "Đường Phù");
        put(minor, locTon + 8, "Quốc Ấn");
        put(minor, vanKhuc + 2, "Thai Phụ");
        put(minor, vanKhuc - 2, "Phong Cáo");
        put(minor, 9 + 2 * month - 2, "Thiên Giải");
        put(minor, taPhu + 3, "Địa Giải");
        put(minor, 5, "Thiên La");
        put(minor, 11, "Địa Võng");
        put(minor, menh + 5, "Thiên Thương");
        put(minor, menh + 7, "Thiên Sứ");
        put(minor, pick(chi % 3 + 1, 6, 10, 2), "Phá Toái");
        put(minor, chi - month + hour, "Đẩu Quân");
        put(minor, pick(can, 10, 11, 8, 5, 6, 7, 9, 4, 12, 3), "Lưu Hà");
        put(minor, pick(can, 6, 7, 1, 6, 7, 9, 3, 7, 10, 11), "Thiên Trù");
        put(minor, chi + 1, "Thiên Không");
        put(minor, chi + 5, "Nguyệt Đức");
        put(minor, chi + 9, "Thiên Đức");
        int trangSinh = switch (cuc) {
            case FIRE -> 3;
            case METAL -> 6;
            case WATER, EARTH -> 9;
            case WOOD -> 12;
        };
        for (int i = 0; i < 12; i++) {
            put(minor, locTon + i * way, LOC_TON_RING[i]);
            put(minor, chi + i, THAI_TUE_RING[i]);
            put(minor, trangSinh + i * way, TRANG_SINH_RING[i]);
        }

        List<List<String>> transforms = new ArrayList<>();
        for (int i = 0; i <= 12; i++) {
            transforms.add(new ArrayList<>());
        }
        for (int i = 0; i < 4; i++) {
            Object star = TRANSFORMS[can - 1][i];
            int where = star instanceof MajorStar m ? major.get(m)
                    : star.equals(VAN_XUONG) ? vanXuong : star.equals(VAN_KHUC) ? vanKhuc : huuBat;
            transforms.get(where).add(TRANSFORM_KEYS[i]);
        }

        int tuan = shift(chi + 10 - can + 1);
        int triet = pick((can - 1) % 5 + 1, 9, 7, 5, 3, 1);
        int smallYearOfTy = shift(11 - 3 * (chi - 1) - sex * (chi - 1));

        List<ZiweiChart.Cell> cells = new ArrayList<>(12);
        for (int b = 1; b <= 12; b++) {
            Map<MajorStar, String> here = new EnumMap<>(MajorStar.class);
            for (var e : major.entrySet()) {
                if (e.getValue() == b) {
                    here.put(e.getKey(), e.getKey().brightnessAt(b));
                }
            }
            cells.add(new ZiweiChart.Cell(b, stemOf(b, can),
                    Palace.values()[Math.floorMod(b - menh, 12)], b == than,
                    java.util.Collections.unmodifiableMap(here),
                    List.copyOf(minor.get(b)), List.copyOf(transforms.get(b)),
                    cucNumber + 10 * Math.floorMod(way * (b - menh), 12),
                    Math.floorMod(sex * (b - smallYearOfTy), 12) + 1,
                    b == tuan || b == shift(tuan + 1), b == triet || b == triet + 1));
        }
        return new ZiweiChart(lunar, can, chi, hour, male, napAm(can, chi), cuc, cucNumber,
                List.copyOf(cells));
    }

    private static void placeFireAndBell(List<List<String>> minor, int hopChi, int hour, int way) {
        int fire = pick(hopChi + 1, 3, 11, 2, 10);
        int bell = pick(hopChi + 1, 11, 4, 4, 11);
        put(minor, fire + way * (hour - 1), "Hỏa Tinh");
        put(minor, bell - way * (hour - 1), "Linh Tinh");
    }

    /** Can of a cell: Ngũ Hổ Độn from the year stem, counted from Dần. */
    private static int stemOf(int branch, int yearStem) {
        int atDan = yearStem * 2 + 1;
        return (Math.floorMod(branch - 3, 12) + atDan - 1) % 10 + 1;
    }

    /** Ngũ hành nạp âm of a can-chi pair. */
    static FiveElement napAm(int stem, int branch) {
        int sum = (stem + 1) / 2 + ((branch - 1) / 2) % 3;
        return switch (sum > 5 ? sum - 5 : sum) {
            case 1 -> FiveElement.METAL;
            case 2 -> FiveElement.WATER;
            case 3 -> FiveElement.FIRE;
            case 4 -> FiveElement.EARTH;
            default -> FiveElement.WOOD;
        };
    }

    /** Smallest multiple of the cục reaching the day; the surplus steps on if even, back if odd. */
    private static int tuVi(int cuc, int day) {
        int steps = (day + cuc - 1) / cuc;
        int surplus = steps * cuc - day;
        return shift(3 + steps - 1 + (surplus % 2 == 0 ? surplus : -surplus));
    }

    private static int shift(int position) {
        return Math.floorMod(position - 1, 12) + 1;
    }

    private static int pick(int oneBased, int... table) {
        return table[oneBased - 1];
    }

    private static void put(List<List<String>> minor, int position, String... stars) {
        minor.get(shift(position)).addAll(List.of(stars));
    }
}
