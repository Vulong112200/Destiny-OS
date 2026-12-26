package io.destinyos.engines.ziwei;

/**
 * The fourteen chính tinh. {@code brightness} has one letter per branch from
 * Tý: M miếu, V vượng, D đắc, B bình, H hãm (Thiên Lương school, table from
 * doanguyen/lasotuvi, MIT). Thiên Phủ has no table there because it is never
 * hãm.
 */
public enum MajorStar {
    TU_VI("Tử Vi", "BDMBVMMDMBVB"),
    LIEM_TRINH("Liêm Trinh", "VDVHMHVDVHMH"),
    THIEN_DONG("Thiên Đồng", "VHMDHDHHMHHD"),
    VU_KHUC("Vũ Khúc", "VMVDMHVMVDMH"),
    THAI_DUONG("Thái Dương", "HDVVVMMDHHHH"),
    THIEN_CO("Thiên Cơ", "DDHMMVDDVMMH"),
    THIEN_PHU("Thiên Phủ", null),
    THAI_AM("Thái Âm", "VDHHHHHDVMMM"),
    THAM_LANG("Tham Lang", "HMDHVHHMDHVH"),
    CU_MON("Cự Môn", "VHVMHHVHDMHD"),
    THIEN_TUONG("Thiên Tướng", "VDMHVDVDMHVD"),
    THIEN_LUONG("Thiên Lương", "VDVVMHMDVHMH"),
    THAT_SAT("Thất Sát", "MDMHHVMDMHHV"),
    PHA_QUAN("Phá Quân", "MVHHDHMVHHDH");

    private final String displayName;
    private final String brightness;

    MajorStar(String displayName, String brightness) {
        this.displayName = displayName;
        this.brightness = brightness;
    }

    public String displayName() {
        return displayName;
    }

    /** One of M, V, D, B, H; null for Thiên Phủ. {@code branch} counts Tý as 1. */
    public String brightnessAt(int branch) {
        return brightness == null ? null : brightness.substring(branch - 1, branch);
    }
}
