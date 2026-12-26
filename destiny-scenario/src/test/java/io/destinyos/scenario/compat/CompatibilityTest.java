package io.destinyos.scenario.compat;

import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.FiveElement;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;

class CompatibilityTest {

    private static final List<String> VOICES = List.of("love", "work", "friend", "family", "mentor");

    @Test
    @DisplayName("Branch pairs match the traditional tables, both ways round")
    void branchPairs() {
        String[][] sixHarmonies = {{"RAT", "OX"}, {"TIGER", "PIG"}, {"RABBIT", "DOG"}, {"DRAGON", "ROOSTER"},
                {"SNAKE", "MONKEY"}, {"HORSE", "GOAT"}};
        String[][] sixClashes = {{"RAT", "HORSE"}, {"OX", "GOAT"}, {"TIGER", "MONKEY"}, {"RABBIT", "ROOSTER"},
                {"DRAGON", "DOG"}, {"SNAKE", "PIG"}};
        String[][] trines = {{"MONKEY", "RAT", "DRAGON"}, {"SNAKE", "ROOSTER", "OX"}, {"TIGER", "HORSE", "DOG"},
                {"PIG", "RABBIT", "GOAT"}};
        for (String[] p : sixHarmonies) {
            assertPair(p[0], p[1], "LUC_HOP");
        }
        for (String[] p : sixClashes) {
            assertPair(p[0], p[1], "LUC_XUNG");
        }
        for (String[] t : trines) {
            assertPair(t[0], t[1], "TAM_HOP");
            assertPair(t[1], t[2], "TAM_HOP");
            assertPair(t[0], t[2], "TAM_HOP");
        }
        long neither = Stream.of(EarthlyBranch.values()).flatMap(a -> Stream.of(EarthlyBranch.values())
                .map(b -> Compatibility.branchPair(a, b))).filter("BINH"::equals).count();
        assertThat(neither).isEqualTo(144 - 12 - 12 - 12 - 24);
    }

    @Test
    @DisplayName("Bản mệnh of well-known years")
    void napAm() {
        assertThat(Compatibility.napAm(1984)).isEqualTo(FiveElement.METAL);  // Hải Trung Kim
        assertThat(Compatibility.napAm(1986)).isEqualTo(FiveElement.FIRE);   // Lư Trung Hỏa
        assertThat(Compatibility.napAm(1988)).isEqualTo(FiveElement.WOOD);   // Đại Lâm Mộc
        assertThat(Compatibility.napAm(1990)).isEqualTo(FiveElement.EARTH);  // Lộ Bàng Thổ
        assertThat(Compatibility.napAm(1996)).isEqualTo(FiveElement.WATER);  // Giản Hạ Thủy
        assertThat(Compatibility.napAm(2000)).isEqualTo(FiveElement.METAL);  // Bạch Lạp Kim
        assertThat(Compatibility.yearName(1990)).isEqualTo("Canh Ngọ");
    }

    @Test
    @DisplayName("The prose has every key the code asks for, and no key it never asks for")
    void contentIsComplete() {
        List<String> keys = new ArrayList<>();
        paired(keys, "tuoi", "LUC_HOP", "TAM_HOP", "LUC_XUNG", "CUNG", "BINH");
        paired(keys, "chi", "LUC_HOP", "TAM_HOP", "LUC_XUNG", "CUNG", "BINH");
        paired(keys, "menh", "SINH", "KHAC", "HOA");
        paired(keys, "can", "HOP", "SINH", "KHAC", "CUNG");
        paired(keys, "ket", "MANH", "THUAN", "CAN", "KHO");
        paired(keys, "cung", "SINH_KHI", "DIEN_NIEN", "THIEN_Y", "PHUC_VI", "HOA_HAI", "LUC_SAT", "NGU_QUY", "TUYET_MENH");
        for (String k : List.of("GIUP", "VUA", "NGUOC")) {
            keys.add("bu." + k);
        }
        for (String k : List.of("THUAN", "LUNG", "NANG")) {
            VOICES.forEach(v -> keys.add("bu." + k + "." + v));
        }
        for (Compatibility.Relation r : Compatibility.Relation.values()) {
            keys.add("chude." + r);
        }
        for (int a = 1; a <= 9; a++) {
            for (int b = a; b <= 9; b++) {
                keys.add("so." + a + "_" + b);
            }
        }
        for (String planet : List.of("SUN", "MOON", "MERCURY", "VENUS", "MARS")) {
            for (String k : List.of("CUNG", "HOP", "KHAC")) {
                keys.add("sao." + planet + "." + k);
            }
        }
        assertThat(Compatibility.CONTENT.keys()).containsExactlyInAnyOrderElementsOf(keys);
    }

    @Test
    @DisplayName("No passage names a placeholder its group is never given")
    void placeholdersAreFilled() {
        var given = java.util.Map.of("tuoi", "a b", "chi", "a b", "cung", "a b", "ket", "a b", "so", "", "chude", "",
                "sao", "ka kb", "menh", "a b cho nhan hcho hnhan", "can", "a b cho nhan hcho hnhan ca cb",
                "bu", "a b can co hanh");
        for (String key : Compatibility.CONTENT.keys()) {
            String group = key.substring(0, key.indexOf('.'));
            var names = java.util.regex.Pattern.compile("\\{(\\w+)}").matcher(Compatibility.CONTENT.get(key)).results()
                    .map(m -> m.group(1)).toList();
            assertThat(List.of(given.get(group).split(" "))).as(key).containsAll(names);
            if (group.equals("can")) {
                assertThat(names).as(key).doesNotContain(key.startsWith("can.HOP") ? new String[] {"cho", "nhan", "hcho"}
                        : new String[] {"ca", "cb"});
            }
            if (group.equals("bu") && key.matches(".*\\.(love|work|friend|family|mentor)")) {
                assertThat(names).as(key).doesNotContain("can", "co", "hanh");
            }
        }
    }

    private static void assertPair(String a, String b, String expected) {
        assertThat(Compatibility.branchPair(EarthlyBranch.valueOf(a), EarthlyBranch.valueOf(b))).isEqualTo(expected);
        assertThat(Compatibility.branchPair(EarthlyBranch.valueOf(b), EarthlyBranch.valueOf(a))).isEqualTo(expected);
    }

    private static void paired(List<String> keys, String group, String... names) {
        for (String name : names) {
            keys.add(group + "." + name);
            VOICES.forEach(v -> keys.add(group + "." + name + "." + v));
        }
    }
}
