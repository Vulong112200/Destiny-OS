package io.destinyos.engines.ziwei;

import static org.assertj.core.api.Assertions.assertThat;

import io.destinyos.calendar.LunarCalendar;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Every star, brightness letter, đại hạn, tiểu hạn, Tuần and Triệt against
 * charts produced by doanguyen/lasotuvi. 500 random births were compared when
 * this was written; twenty of them are kept here.
 */
class ZiweiReferenceTest {

    @Test
    @DisplayName("Star placement equals lasotuvi, cell by cell")
    void matchesReference() throws Exception {
        List<String> lines;
        try (InputStream in = getClass().getResourceAsStream("/lasotuvi-charts.txt")) {
            lines = new String(in.readAllBytes(), StandardCharsets.UTF_8).lines().toList();
        }
        assertThat(lines).hasSizeGreaterThanOrEqualTo(20);
        List<String> different = new ArrayList<>();
        for (String expected : lines) {
            String[] f = expected.split("\\|");
            LocalDate d = LocalDate.parse(f[0]);
            var lunar = LunarCalendar.toLunar(d.getDayOfMonth(), d.getMonthValue(), d.getYear(), 7.0);
            String actual = render(d, ZiweiCalculator.compute(lunar, Integer.parseInt(f[1]), f[2].equals("M")));
            if (!actual.equals(expected)) {
                different.add(expected + "\n   " + actual);
            }
        }
        assertThat(different).isEmpty();
    }

    private static String render(LocalDate date, ZiweiChart c) {
        Map<String, String> transform = Map.of("LOC", "hóa lộc", "QUYEN", "hóa quyền",
                "KHOA", "hóa khoa", "KY", "hóa kỵ");
        List<String> out = new ArrayList<>(List.of(date.toString(), "" + c.hourBranch(), c.male() ? "M" : "F",
                c.lunarBirth().day() + "/" + c.lunarBirth().month() + "/" + c.lunarBirth().year(),
                "" + c.cell(Palace.MENH).branch(),
                "" + c.cells().stream().filter(ZiweiChart.Cell::body).findFirst().orElseThrow().branch(),
                switch (c.cuc()) {
                    case METAL -> "Kim";
                    case WOOD -> "Mộc";
                    case WATER -> "Thủy";
                    case FIRE -> "Hỏa";
                    case EARTH -> "Thổ";
                }));
        for (var cell : c.cells()) {
            List<String> stars = new ArrayList<>();
            cell.majors().forEach((s, bright) ->
                    stars.add(s.displayName().toLowerCase(Locale.ROOT) + (bright == null ? "" : ":" + bright)));
            cell.minors().forEach(s -> stars.add(referenceName(s.toLowerCase(Locale.ROOT))));
            cell.transforms().forEach(t -> stars.add(transform.get(t)));
            out.add(cell.decadeStart() + ";" + cell.smallYear() + ";" + (cell.tuan() ? "T" : "-") + ";"
                    + (cell.triet() ? "R" : "-") + ";"
                    + String.join(",", stars.stream().sorted(java.util.Comparator.comparing(
                            s -> s, ZiweiReferenceTest::byCodePoint)).toList()));
        }
        return String.join("|", out);
    }

    /**
     * The reference spells Quan Phủ like Quan Phù, and has Thai and Dưỡng the
     * wrong way round: the Tràng Sinh ring runs Tuyệt, Thai, Dưỡng.
     */
    private static String referenceName(String star) {
        return switch (star) {
            case "quan phủ" -> "quan phù";
            case "thai" -> "dưỡng";
            case "dưỡng" -> "thai";
            default -> star;
        };
    }

    private static int byCodePoint(String a, String b) {
        return java.util.Arrays.compare(a.codePoints().toArray(), b.codePoints().toArray());
    }
}
