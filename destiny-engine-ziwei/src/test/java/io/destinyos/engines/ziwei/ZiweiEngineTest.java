package io.destinyos.engines.ziwei;

import static org.assertj.core.api.Assertions.assertThat;

import io.destinyos.core.context.BirthTimePrecision;
import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.context.Gender;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Signal;
import io.destinyos.core.version.MethodologyVersions;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.ZoneId;
import java.util.List;
import java.util.Map;
import java.util.Random;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class ZiweiEngineTest {

    private final ZiweiEngine engine = new ZiweiEngine();
    private final CalculationContext context = new CalculationContext("calc-ziwei", null,
            new MethodologyVersions("1.0", "1.0", "1.0", null), ZoneId.of("Asia/Ho_Chi_Minh"), null, null,
            Instant.parse("2026-06-01T00:00:00Z"), null, null, BirthTimePrecision.EXACT, null);

    @Test
    @DisplayName("2,000 random births all get a complete reading, and every paragraph exists")
    void everyChartIsReadable() {
        var random = new Random(4);
        for (int i = 0; i < 2000; i++) {
            var input = new ZiweiInput(LocalDate.of(1935, 1, 1).plusDays(random.nextInt(85 * 365)),
                    LocalTime.of(random.nextInt(24), random.nextInt(60)),
                    i % 2 == 0 ? Gender.MALE : Gender.FEMALE);
            var result = engine.calculate(input, context);
            assertThat(result.data().cells().stream().mapToInt(c -> c.majors().size()).sum()).isEqualTo(14);
            assertThat(result.signals()).extracting(Signal::dimension)
                    .contains(Dimension.CAREER, Dimension.FINANCE, Dimension.RELATIONSHIP, Dimension.DECISION);
        }
        for (Palace p : Palace.values()) {
            for (MajorStar s : MajorStar.values()) {
                assertThat(ZiweiReadingWriter.CONTENT.get("star." + s + "." + p)).isNotBlank();
            }
            for (String key : List.of("hoa.LOC.", "hoa.QUYEN.", "hoa.KHOA.", "hoa.KY.", "vcd.", "daihan.", "luunien.")) {
                assertThat(ZiweiReadingWriter.CONTENT.get(key + p)).isNotBlank();
            }
        }
    }

    @Test
    @DisplayName("Same stars, different brightness: the prose and the lean both change")
    void brightnessChangesTheReading() {
        var random = new Random(9);
        Map<String, Map<String, String>> byStars = new java.util.HashMap<>();
        boolean compared = false;
        for (int i = 0; i < 400 && !compared; i++) {
            var chart = engine.calculate(new ZiweiInput(LocalDate.of(1960, 1, 1).plusDays(random.nextInt(18000)),
                    LocalTime.of(random.nextInt(24), 0), Gender.MALE), context).data();
            var career = chart.cell(Palace.QUAN_LOC);
            if (career.majors().size() != 1 || !career.transforms().isEmpty()) {
                continue;
            }
            String light = String.valueOf(career.majors().values().iterator().next());
            if (!light.equals("M") && !light.equals("H")) {
                continue;
            }
            var evidence = ZiweiReadingWriter.write(chart, null);
            @SuppressWarnings("unchecked")
            String text = ((Map<String, String>) evidence.fact().get("meaning")).get("career");
            var seen = byStars.computeIfAbsent(career.majors().keySet().toString(), k -> new java.util.HashMap<>());
            seen.put(light, text);
            if (seen.size() == 2) {
                assertThat(seen.get("M")).isNotEqualTo(seen.get("H"));
                compared = true;
            }
        }
        assertThat(compared).isTrue();
    }

    @Test
    @DisplayName("Every key in ziwei-c is asked for somewhere, and each of the 12 cách cục can occur")
    void newPassagesAreReachable() {
        var random = new Random(11);
        var patterns = new java.util.HashSet<String>();
        for (int i = 0; i < 4000; i++) {
            var chart = engine.calculate(new ZiweiInput(LocalDate.of(1935, 1, 1).plusDays(random.nextInt(85 * 365)),
                    LocalTime.of(random.nextInt(24), 0), i % 2 == 0 ? Gender.MALE : Gender.FEMALE), context).data();
            patterns.addAll(ZiweiReadingWriter.patterns(chart));
            assertThat(chart.monthCell(2026, 1).branch()).isBetween(1, 12);
        }
        assertThat(patterns).hasSize(12);
        for (MajorStar s : MajorStar.values()) {
            assertThat(ZiweiReadingWriter.CONTENT.keys()).contains("han." + s + ".SANG", "han." + s + ".TOI");
        }
        for (Palace p : Palace.values()) {
            assertThat(ZiweiReadingWriter.CONTENT.keys()).contains("tieuhan." + p, "thang." + p);
            if (p != Palace.MENH) {
                assertThat(ZiweiReadingWriter.CONTENT.keys())
                        .contains("sang.SANG." + p, "sang.VUA." + p, "sang.TOI." + p);
            }
        }
    }

    @Test
    @DisplayName("Every section names its topic, and every passage in ziwei-d reaches some reader")
    void everySectionHasATopicAndEveryNewPassageIsTold() {
        var random = new Random(21);
        var told = new java.util.HashSet<String>();
        for (int i = 0; i < 6000; i++) {
            var chart = engine.calculate(new ZiweiInput(LocalDate.of(1935, 1, 1).plusDays(random.nextInt(85 * 365)),
                    LocalTime.of(random.nextInt(24), 0), i % 2 == 0 ? Gender.MALE : Gender.FEMALE), context).data();
            @SuppressWarnings("unchecked")
            var sections = (List<Map<String, Object>>) ZiweiReadingWriter.write(chart, null).fact().get("sections");
            assertThat(sections).allSatisfy(s -> assertThat((String) s.get("topic")).isNotBlank());
            sections.forEach(s -> {
                told.addAll(List.of(((String) s.get("text")).split("\n\n")));
                told.add(String.valueOf(s.get("close")));
            });
        }
        assertThat(ZiweiReadingWriter.CONTENT.keys().stream()
                .filter(k -> k.matches("(goc|khieu|lamchu|close|manh|mong|hoa\\.KY)\\..*"))
                .filter(k -> !told.contains(ZiweiReadingWriter.CONTENT.get(k)))).isEmpty();
    }

    @Test
    @DisplayName("Month one follows 斗君: back from Thái Tuế to the birth month, forward to the birth hour")
    void monthOneFollowsDauQuan() {
        // Lunar 26/4 Canh Ngọ, giờ Tỵ (6). 2026 is Ngọ: back three from Ngọ is Mão, forward five is Thân.
        var chart = engine.calculate(new ZiweiInput(LocalDate.of(1990, 5, 20), LocalTime.of(9, 30), Gender.MALE),
                context).data();
        assertThat(chart.lunarBirth().month()).isEqualTo(4);
        assertThat(chart.monthCell(2026, 1).branch()).isEqualTo(9);
    }

    @Test
    @DisplayName("Born at 23:30 is Giờ Tý of the next day")
    void lateNightBelongsToTheNextDay() {
        var late = engine.calculate(new ZiweiInput(LocalDate.of(1990, 5, 20), LocalTime.of(23, 30),
                Gender.FEMALE), context).data();
        var early = engine.calculate(new ZiweiInput(LocalDate.of(1990, 5, 21), LocalTime.of(0, 30),
                Gender.FEMALE), context).data();

        assertThat(late).isEqualTo(early);
    }

    @Test
    @DisplayName("A missing hour or gender is named, not guessed")
    void missingInputIsNamed() {
        var date = LocalDate.of(1990, 5, 20);
        assertThat(engine.validateInput(new ZiweiInput(date, null, Gender.MALE)).errors().get(0).code())
                .isEqualTo("MISSING_BIRTH_TIME");
        assertThat(engine.validateInput(new ZiweiInput(date, LocalTime.NOON, null)).errors().get(0).code())
                .isEqualTo("MISSING_GENDER");
    }

    @Test
    @DisplayName("The reading covers portrait, work, money, love, the current decade and year")
    void readingHasEverySection() {
        var evidence = engine.calculate(new ZiweiInput(LocalDate.of(1990, 5, 20), LocalTime.of(9, 30),
                Gender.MALE), context).evidence();
        var reading = evidence.stream().filter(e -> e.ruleId().equals("ZIWEI_READING")).findFirst().orElseThrow();

        @SuppressWarnings("unchecked")
        var sections = (List<Map<String, Object>>) reading.fact().get("sections");
        assertThat(sections).extracting(s -> s.get("dimension"))
                .contains("CAREER", "FINANCE", "RELATIONSHIP", "HOME", "TRAVEL", "TIMING");
        assertThat(String.join(" ", sections.stream().map(s -> (String) s.get("text")).toList())
                .split("\\s+").length).isGreaterThan(800);
    }
}
