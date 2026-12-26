package io.destinyos.engines.fengshui;

import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.reading.Reading;
import io.destinyos.core.signal.Dimension;
import java.util.List;
import java.util.stream.Stream;

/**
 * The written reading of a Kua profile. It says how well a direction suits the
 * person and stops there: which bed, desk or stove should face it is R26, open.
 */
final class BatTrachReadingWriter {

    static final ContentTable CONTENT = ContentTable.load(BatTrachReadingWriter.class, "/content/battrach.txt");

    private BatTrachReadingWriter() {
    }

    /** Only for a profile whose two year conventions agree; otherwise there is no one Kua to read. */
    static Evidence write(KuaProfile profile) {
        Trigram kua = profile.trigram();
        BatTrachRelation facing = profile.facingRelation();
        Reading reading = new Reading("Cung " + name(kua) + ", " + (kua.group() == TrigramGroup.EAST
                ? "Đông tứ mệnh" : "Tây tứ mệnh"), "Luận theo Bát Trạch (Bát Biến Du Niên), không trộn với Phi Tinh.")
                .section("CHAN_DUNG", "Chân dung: cung " + name(kua), Dimension.OTHER, CONTENT.get("cung." + kua),
                        CONTENT.get("nhom." + kua.group()))
                .because("Cung " + name(kua) + ", tính từ năm sinh và giới tính")
                .deep("CHAN_DUNG", "Cung " + name(kua) + " trong đời thường", Dimension.OTHER,
                        "Cung " + name(kua), List.of("Nghề. " + CONTENT.get("doi." + kua + ".career"),
                                "Tiền. " + CONTENT.get("doi." + kua + ".finance"),
                                "Tình cảm. " + CONTENT.get("doi." + kua + ".relationship"),
                                "Nếp sống. " + CONTENT.get("doi." + kua + ".habit")));
        reading.section("NHA_CUA", facing == null ? "Hướng đang xét" : "Hướng đang xét: " + name(profile.facingDirection()),
                Dimension.HOME, facing == null ? List.of(CONTENT.get("chuaco"))
                        : List.of(direction(facing, profile.facingDirection()), CONTENT.get("mat." + facing)))
                .because(facing == null ? "Chưa có hướng nhà" : "Hướng nhà bạn nhập");
        reading.section("MAU_HUONG", "Bốn hướng hợp", Dimension.HOME, directions(profile, true)).because("Bảng Bát Biến Du Niên của cung " + name(kua));
        reading.section("MAU_HUONG", "Bốn hướng kém hợp", Dimension.HOME, directions(profile, false)).because("Bảng Bát Biến Du Niên của cung " + name(kua));
        if (facing != null) {
            BatTrachMeanings.dimensionsOf(facing).forEach(d -> reading.meaning(d, CONTENT.get("mat." + facing)));
        }
        return reading.toEvidence(FengShuiKuaEngine.ENGINE_ID, FengShuiKuaEngine.SCHOOL,
                FengShuiKuaEngine.RULE_VERSION);
    }

    private static List<String> directions(KuaProfile profile, boolean good) {
        return Stream.of(BatTrachRelation.values()).filter(r -> r.auspicious() == good)
                .flatMap(r -> profile.directions().entrySet().stream().filter(e -> e.getValue() == r)
                        .map(e -> direction(r, e.getKey()))).toList();
    }

    private static String direction(BatTrachRelation relation, CompassDirection direction) {
        return CONTENT.get("huong." + relation).replace("{huong}", name(direction));
    }

    private static String name(CompassDirection d) {
        return switch (d) {
            case NORTH -> "Bắc";
            case NORTHEAST -> "Đông Bắc";
            case EAST -> "Đông";
            case SOUTHEAST -> "Đông Nam";
            case SOUTH -> "Nam";
            case SOUTHWEST -> "Tây Nam";
            case WEST -> "Tây";
            case NORTHWEST -> "Tây Bắc";
        };
    }

    private static String name(Trigram t) {
        return switch (t) {
            case KHAM -> "Khảm";
            case KHON -> "Khôn";
            case CHAN -> "Chấn";
            case TON -> "Tốn";
            case KIEN -> "Càn";
            case DOAI -> "Đoài";
            case CAN -> "Cấn";
            case LY -> "Ly";
        };
    }
}
