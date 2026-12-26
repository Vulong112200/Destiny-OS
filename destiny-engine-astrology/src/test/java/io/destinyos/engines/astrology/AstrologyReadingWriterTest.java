package io.destinyos.engines.astrology;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class AstrologyReadingWriterTest {

    private static final List<String> BODIES = List.of("SUN", "MOON", "MERCURY", "VENUS", "MARS", "JUPITER",
            "SATURN", "URANUS", "NEPTUNE");

    @Test
    @DisplayName("The content holds exactly the passages a chart can ask for")
    void contentIsExact() {
        var want = new HashSet<String>();
        for (ZodiacSign s : ZodiacSign.values()) {
            BODIES.subList(0, 7).forEach(b -> want.add("cung." + b + "." + s));
            want.add("cung.ASC." + s);
            want.add("cung.MC." + s);
            List.of(2, 3, 4, 5, 6, 7, 8, 9, 11, 12).forEach(n -> want.add("o." + n + "." + s));
        }
        for (int i = 0; i < BODIES.size(); i++) {
            for (int house = 1; house <= 12; house++) {
                want.add("nha." + BODIES.get(i) + "." + house);
            }
            for (int j = i + 1; j < BODIES.size(); j++) {
                for (String kind : List.of("HOP", "THUAN", "CANG")) {
                    want.add("goc." + BODIES.get(i) + "_" + BODIES.get(j) + "." + kind);
                }
            }
        }
        // Mercury and Venus never stray far enough from the Sun, or from each other, for these.
        List.of("SUN_MERCURY.THUAN", "SUN_MERCURY.CANG", "SUN_VENUS.THUAN", "SUN_VENUS.CANG", "MERCURY_VENUS.CANG")
                .forEach(k -> want.remove("goc." + k));
        List.of("FIRE", "EARTH", "AIR", "WATER").forEach(e ->
                want.addAll(List.of("nguyento." + e + ".many", "nguyento." + e + ".none")));
        assertThat(AstrologyReadingWriter.CONTENT.keys()).containsExactlyInAnyOrderElementsOf(want);
    }

    @Test
    @DisplayName("200 charts: every section says why, no passage twice, long enough, and two people share little")
    void readingsAreFullAndDistinct() {
        var random = new Random(11);
        var engine = new WesternAstrologyEngine();
        var words = new java.util.IntSummaryStatistics();
        List<HashSet<String>> books = new ArrayList<>();
        for (int i = 0; i < 200; i++) {
            var birth = java.time.Instant.parse("1950-01-01T00:00:00Z").plusSeconds(60L * random.nextInt(55 * 365 * 1440));
            var chart = engine.calculate(new WesternAstrologyInput(birth, 10.78, 106.70), null).data();
            @SuppressWarnings("unchecked")
            var sections = (List<Map<String, Object>>) AstrologyReadingWriter.write(chart).fact().get("sections");
            List<String> passages = new ArrayList<>();
            for (var s : sections) {
                assertThat((String) s.get("because")).isNotBlank();
                passages.addAll(List.of(((String) s.get("text")).split("\n\n")));
            }
            assertThat(passages).doesNotHaveDuplicates();
            words.accept(passages.stream().mapToInt(t -> t.split("\\s+").length).sum());
            books.add(new HashSet<>(passages));
        }
        double shared = 0;
        for (int i = 0; i < 200; i += 2) {
            var both = new HashSet<>(books.get(i));
            both.retainAll(books.get(i + 1));
            shared += (double) both.size() / books.get(i).size() / 100;
        }
        System.out.printf("Astrology volume: %s, shared %.2f%n", words, shared);
        assertThat(words.getMin()).isGreaterThan(1000);
        assertThat(shared).isLessThan(0.2);
    }
}
