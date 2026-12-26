package io.destinyos.engines.numerology;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class NumerologyReadingWriterTest {

    private static final List<String> NAMES = List.of("Nguyễn Văn An", "Trần Thị Mai", "Lê Hoàng Quỳnh Như",
            "Phạm Đức Huy", "Võ Ngọc Bảo Trâm", "Đặng Quốc Khánh", "Lý Gia Vỹ");

    @Test
    @DisplayName("The cycle content holds every month number and every pair of numbers, and nothing else")
    void cycleContentIsExact() {
        var want = new HashSet<String>();
        for (int a = 1; a <= 9; a++) {
            want.addAll(List.of("THANG." + a + ".DAU", "THANG." + a + ".LAI"));
            for (int b = a; b <= 9; b++) {
                want.add("CAP." + a + "_" + b);
            }
        }
        assertThat(NumerologyNumberMeanings.CONTENT.keys().stream().filter(k -> k.matches("(THANG|CAP)\\..*")))
                .containsExactlyInAnyOrderElementsOf(want);
    }

    @Test
    @DisplayName("The four pinnacles follow on from each other, and the months of a year run round the nine numbers")
    void pinnaclesAndMonthsRunOn() {
        var birth = LocalDate.of(1990, 3, 15);
        assertThat(PythagoreanCalculator.pinnacles(birth)).extracting(PythagoreanCalculator.Pinnacle::order)
                .containsExactly(1, 2, 3, 4);
        // 3 + 15 + (2+0+2+6) = 28, 2 + 8 = 10, 1 + 0 = 1
        assertThat(PythagoreanCalculator.personalYear(birth, 2026)).isEqualTo(1);
        assertThat(PythagoreanCalculator.personalMonth(birth, 2026, 1)).isEqualTo(2);
        assertThat(PythagoreanCalculator.personalMonth(birth, 2026, 10)).isEqualTo(2);
    }

    @Test
    @DisplayName("200 volumes: every section says why, no passage twice, and long enough")
    void volumesAreFull() {
        var random = new Random(11);
        var words = new java.util.IntSummaryStatistics();
        for (int i = 0; i < 200; i++) {
            var birth = LocalDate.of(1950, 1, 1).plusDays(random.nextInt(55 * 365));
            var fact = NumerologyReadingWriter.write(PythagoreanCalculator.compute(NAMES.get(i % 7), birth), birth,
                    LocalDate.of(2026, 6, 15)).fact();
            List<String> passages = new ArrayList<>();
            for (var s : maps(fact.get("sections"))) {
                assertThat((String) s.get("because")).isNotBlank();
                passages.addAll(List.of(((String) s.get("text")).split("\n\n")));
            }
            for (var t : maps(fact.get("timelines"))) {
                maps(t.get("periods")).forEach(p -> passages.addAll(List.of(((String) p.get("deep")).split("\n\n"))));
            }
            assertThat(passages).doesNotHaveDuplicates();
            words.accept(passages.stream().mapToInt(t -> t.split("\\s+").length).sum());
        }
        System.out.println("Numerology volume: " + words);
        assertThat(words.getMin()).isGreaterThan(3000);
    }

    @SuppressWarnings("unchecked")
    private static List<Map<String, Object>> maps(Object list) {
        return (List<Map<String, Object>>) list;
    }
}
