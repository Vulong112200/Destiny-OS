package io.destinyos.engines.bazi;

import static org.assertj.core.api.Assertions.assertThat;

import io.destinyos.calendar.EarthlyBranch;
import io.destinyos.calendar.FiveElement;
import io.destinyos.calendar.HeavenlyStem;
import io.destinyos.calendar.VietnameseRegion;
import io.destinyos.core.context.BirthTimePrecision;
import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.context.UncertaintyKind;
import io.destinyos.core.result.EngineResult;
import io.destinyos.core.result.EngineStatus;
import io.destinyos.core.result.EngineWarning;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.version.MethodologyVersions;
import io.destinyos.engine.MethodologyStatus;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

/** Behaviour and honesty invariants of {@link BaziEngine}. */
class BaziEngineTest {

    private final BaziEngine engine = new BaziEngine();

    @Nested
    @DisplayName("The reading")
    class TheReading {

        @Test
        @DisplayName("One signal per life area, each citing the written reading")
        void emitsSignalsThatCiteTheReading() {
            EngineResult<BaziChart> result = run(LocalDateTime.of(1990, 5, 20, 9, 30));
            var reading = result.evidence().stream()
                    .filter(e -> e.ruleId().equals("BAZI_READING")).findFirst().orElseThrow();

            assertThat(result.status()).isEqualTo(EngineStatus.SUCCESS);
            assertThat(result.signals()).extracting(io.destinyos.core.signal.Signal::dimension)
                    .contains(Dimension.CAREER, Dimension.FINANCE, Dimension.RELATIONSHIP, Dimension.DAILY);
            assertThat(result.signals())
                    .allSatisfy(s -> assertThat(s.evidenceIds()).containsExactly(reading.evidenceId()));
            assertThat((List<?>) reading.fact().get("sections")).hasSizeGreaterThan(6);
        }

        @Test
        @DisplayName("5,000 random births, with and without the hour: every one gets a full reading")
        void everyChartIsReadable() {
            var random = new java.util.Random(7);
            for (int i = 0; i < 5000; i++) {
                LocalDateTime birth = LocalDateTime.of(1976, 1, 1, 0, 0)
                        .plusMinutes(random.nextInt(35 * 365 * 24 * 60));
                var chart = engine.calculate(new BaziInput(instant(birth), VietnameseRegion.SOUTH, null,
                        i % 2 == 0 ? BirthTimePrecision.EXACT : BirthTimePrecision.UNKNOWN,
                        i % 4 < 2 ? io.destinyos.core.context.Gender.MALE
                                : io.destinyos.core.context.Gender.FEMALE), context()).data();
                var need = chart.dungThan();
                assertThat(need.kyThan()).doesNotContain(need.dungThan()).doesNotContainAnyElementsOf(need.hyThan());
                assertThat(chart.outlook().year()).isNotNull();
            }
        }

        @Test
        @DisplayName("A period whose elements cancel out reads as neutral, not as bad")
        void balancedPeriodIsNeutral() {
            var random = new java.util.Random(3);
            var leans = new java.util.HashSet<Integer>();
            for (int i = 0; i < 300; i++) {
                var result = run(LocalDateTime.of(1976, 1, 1, 0, 0).plusMinutes(random.nextInt(35 * 365 * 24 * 60)));
                var outlook = result.data().outlook();
                assertThat(outlook.months()).hasSize(12);
                leans.add(outlook.year().lean());
                if (outlook.year().lean() == 0) {
                    assertThat(result.signals()).filteredOn(s -> s.dimension() == Dimension.DECISION)
                            .allSatisfy(s -> assertThat(s.polarity())
                                    .isEqualTo(io.destinyos.core.signal.Polarity.NEUTRAL));
                    var reading = result.evidence().stream()
                            .filter(e -> e.ruleId().equals("BAZI_READING")).findFirst().orElseThrow();
                    assertThat(reading.fact().toString()).contains(BaziReadingWriter.CONTENT
                            .get("luunien." + outlook.year().god() + ".mid"));
                }
            }
            assertThat(leans).contains(0);
        }

        @Test
        @DisplayName("Every paragraph the writer can ask for exists")
        void contentIsComplete() {
            var keys = BaziReadingWriter.CONTENT.keys();
            for (TenGod god : TenGod.values()) {
                assertThat(keys).contains("spouse." + god, "daivan." + god + ".good", "daivan." + god + ".bad",
                        "daivan." + god + ".mid", "luunien." + god + ".mid",
                        "thang." + god + ".good", "thang." + god + ".mid", "thang." + god + ".bad",
                        "luunien." + god + ".good", "luunien." + god + ".bad", "god." + god + ".general",
                        "god." + god + ".career", "god." + god + ".finance", "god." + god + ".relationship");
            }
            for (HeavenlyStem dm : HeavenlyStem.values()) {
                for (String part : List.of("portrait", "career", "finance", "relationship")) {
                    assertThat(keys).contains("dm." + dm + "." + part);
                }
                for (String season : List.of("XUAN", "HA", "THU", "DONG")) {
                    assertThat(keys).contains("season." + dm + "." + season);
                }
            }
            for (String element : List.of("KIM", "MOC", "THUY", "HOA", "THO")) {
                assertThat(keys).contains("element." + element + ".excess", "element." + element + ".missing");
                for (String part : List.of("general", "career", "finance", "relationship", "daily")) {
                    assertThat(keys).contains("dungthan." + element + "." + part);
                }
            }
            for (var star : BaziOutlook.ShenSha.values()) {
                assertThat(keys).contains("shensha." + star);
            }
            for (PillarPosition p : PillarPosition.values()) {
                assertThat(keys).contains("yearxung." + p, "yearhop." + p, "vanxung." + p, "vanhop." + p);
            }
        }

        @Test
        @DisplayName("Every section names its topic, and every newer passage reaches some reader")
        void everySectionHasATopicAndEveryNewPassageIsTold() {
            var random = new java.util.Random(8);
            var told = new java.util.HashSet<String>();
            for (int i = 0; i < 3000; i++) {
                var chart = run(LocalDateTime.of(1940, 1, 1, 0, 0).plusMinutes(random.nextInt(80 * 365 * 24 * 60)))
                        .data();
                @SuppressWarnings("unchecked")
                var sections = (List<java.util.Map<String, Object>>) BaziReadingWriter.write(chart, 0).fact()
                        .get("sections");
                assertThat(sections).allSatisfy(s -> assertThat((String) s.get("topic")).isNotBlank());
                sections.forEach(s -> {
                    told.addAll(List.of(((String) s.get("text")).split("\n\n")));
                    told.add(String.valueOf(s.get("close")));
                });
            }
            assertThat(BaziReadingWriter.CONTENT.keys().stream()
                    .filter(k -> k.matches("(goc|tienra|saicho|xungdot|close)\\..*"))
                    .filter(k -> !told.contains(BaziReadingWriter.CONTENT.get(k)))).isEmpty();
        }

        @Test
        @DisplayName("The volume's own passages: every one the writer can ask for, and none it cannot")
        void volumeContentIsExact() {
            var want = new java.util.HashSet<String>();
            var leans = List.of("good", "mid", "bad");
            for (TenGod g : TenGod.values()) {
                for (String p : List.of("YEAR", "MONTH", "HOUR")) {
                    want.add("tru." + p + "." + g);
                    want.add("chi." + p + "." + g);
                }
                List.of("many", "some", "none").forEach(l -> want.add("dem." + g + "." + l));
                for (String lean : leans) {
                    want.add("thangsau." + g + "." + lean);
                    want.add("vanchi." + g + "." + lean);
                    for (String area : List.of("career", "finance", "relationship")) {
                        want.add("van." + g + "." + lean + "." + area);
                        want.add("nam." + g + "." + lean + "." + area);
                    }
                }
            }
            for (int i = 0; i < 60; i++) {
                want.add("ngay." + HeavenlyStem.values()[i % 10] + "_"
                        + io.destinyos.calendar.EarthlyBranch.values()[i % 12]);
            }
            for (String pair : List.of("YEAR_MONTH", "YEAR_DAY", "YEAR_HOUR", "MONTH_DAY", "MONTH_HOUR", "DAY_HOUR")) {
                want.add("gap.xung." + pair);
                want.add("gap.hop." + pair);
            }
            for (String e : List.of("KIM", "MOC", "THUY", "HOA", "THO")) {
                want.addAll(List.of("hanh." + e + ".mid", "hy." + e, "ky." + e, "nhacua." + e, "sucben." + e, "quynhan." + e));
            }
            for (String g : List.of("TY", "THUC", "TAI", "QUAN", "AN")) {
                want.addAll(List.of("concai." + g, "hoc." + g, "dixa." + g));
            }
            for (String l : List.of("many", "some", "none")) {
                want.addAll(List.of("chame.TAI." + l, "chame.AN." + l, "hoc.AN." + l,
                        "anhem." + l + ".VUONG", "anhem." + l + ".NHUOC"));
            }
            for (var p : BaziDungThanResolver.Pattern.values()) {
                want.add("cach." + p);
            }
            want.addAll(List.of("dieuhau.HOA", "dieuhau.THUY", "sucben.VUONG", "sucben.NHUOC", "dixa.co", "dixa.khong", "quynhan.co", "quynhan.khong"));
            assertThat(BaziReadingWriter.CONTENT.keys().stream().filter(k -> k.matches(
                    "(tru|chi|dem|ngay|gap|hanh|van|nam|thangsau|chame|anhem|concai|hoc|nhacua|dixa|sucben|quynhan|cach|dieuhau|hy|ky|vanchi)\\..*")))
                    .containsExactlyInAnyOrderElementsOf(want);
        }

        @Test
        @DisplayName("200 volumes: long enough, every section says why, no passage twice, and two people share little")
        void volumesAreFullAndDistinct() {
            var random = new java.util.Random(11);
            List<java.util.Set<String>> books = new java.util.ArrayList<>();
            var words = new java.util.IntSummaryStatistics();
            for (int i = 0; i < 200; i++) {
                LocalDateTime birth = LocalDateTime.of(1950, 1, 1, 0, 0).plusMinutes(random.nextInt(55 * 365 * 24 * 60));
                var chart = engine.calculate(new BaziInput(instant(birth), VietnameseRegion.SOUTH, null,
                        BirthTimePrecision.EXACT, i % 2 == 0 ? io.destinyos.core.context.Gender.MALE
                                : io.destinyos.core.context.Gender.FEMALE), context()).data();
                var fact = BaziReadingWriter.write(chart, 1).fact();
                List<String> passages = new java.util.ArrayList<>();
                List<String> months = new java.util.ArrayList<>();
                for (var s : maps(fact.get("sections"))) {
                    assertThat((String) s.get("because")).isNotBlank();
                    passages.addAll(List.of(((String) s.get("text")).split("\n\n")));
                }
                for (var t : maps(fact.get("timelines"))) {
                    for (var p : maps(t.get("periods"))) {
                        // The one-line month texts repeat by design: twelve months, ten gods.
                        (((String) t.get("title")).startsWith("Mười hai") ? months : passages)
                                .addAll(List.of(((String) p.get("text")).split("\n\n")));
                        if (p.get("deep") != null) {
                            passages.addAll(List.of(((String) p.get("deep")).split("\n\n")));
                        }
                    }
                }
                passages.removeIf(String::isBlank);
                assertThat(passages).doesNotHaveDuplicates();
                words.accept(java.util.stream.Stream.concat(passages.stream(), months.stream())
                        .mapToInt(t -> t.split("\\s+").length).sum());
                books.add(new java.util.HashSet<>(passages));
            }
            double shared = 0;
            for (int i = 0; i < 200; i += 2) {
                var both = new java.util.HashSet<>(books.get(i));
                both.retainAll(books.get(i + 1));
                shared += (double) both.size() / books.get(i).size() / 100;
            }
            System.out.printf("Bát Tự volume: %s, shared between two charts %.2f%n", words, shared);
            assertThat(words.getMin()).isGreaterThan(5500);
            assertThat(shared).isLessThan(0.4);
        }

        @SuppressWarnings("unchecked")
        private static List<java.util.Map<String, Object>> maps(Object list) {
            return (List<java.util.Map<String, Object>>) list;
        }

        @Test
        @DisplayName("The element tally stays three separate integer counts with no total")
        void elementTallyIsNotAStrengthScore() {
            BaziChart chart = run(LocalDateTime.of(1984, 2, 5, 12, 0)).data();

            // Four stems and four branches, always - that is what makes these
            // counts checkable. Hidden stems vary by which branches appear.
            assertThat(sum(chart.elementTally().stems())).isEqualTo(4);
            assertThat(sum(chart.elementTally().branches())).isEqualTo(4);
            assertThat(sum(chart.elementTally().hiddenStems())).isBetween(4, 12);

            // Zero-filled rather than sparse, so "no Kim at all" is visible as
            // a 0 instead of as a missing key a renderer might skip.
            assertThat(chart.elementTally().stems()).containsOnlyKeys(FiveElement.values());
        }

        private static int sum(java.util.Map<FiveElement, Integer> tally) {
            return tally.values().stream().mapToInt(Integer::intValue).sum();
        }
    }

    @Nested
    @DisplayName("Birth time precision (Master Spec section 2)")
    class Precision {

        @Test
        @DisplayName("Without an exact hour only the hour pillar is missing; the chart is still read")
        void unknownPrecisionDropsOnlyTheHourPillar() {
            EngineResult<BaziChart> result = engine.calculate(
                    new BaziInput(instant(LocalDateTime.of(1990, 5, 20, 9, 30)),
                            VietnameseRegion.UNKNOWN, null, BirthTimePrecision.UNKNOWN, null),
                    context());
            BaziChart chart = result.data();

            assertThat(chart.hasHourPrecision()).isFalse();
            assertThat(chart.hourPillar()).isNull();
            assertThat(chart.pillars()).hasSize(3);
            assertThat(chart.dayPillar())
                    .isEqualTo(run(LocalDateTime.of(1990, 5, 20, 9, 30)).data().dayPillar());
            assertThat(result.signals()).isNotEmpty();
            assertThat(result.warnings()).anyMatch(w -> w.code().equals("BAZI_NO_HOUR_PILLAR"));
        }

        @Test
        @DisplayName("APPROXIMATE is treated as not-exact, never as exact")
        void approximateIsNotExact() {
            BaziChart chart = engine.calculate(
                    new BaziInput(instant(LocalDateTime.of(1990, 5, 20, 9, 30)),
                            VietnameseRegion.UNKNOWN, null, BirthTimePrecision.APPROXIMATE, null),
                    context()).data();

            assertThat(chart.hasHourPrecision()).isFalse();
        }

        @Test
        @DisplayName("With an exact hour, the Day Master carries no Thập Thần of its own")
        void dayMasterHasNoRoleRelativeToItself() {
            BaziChart chart = run(LocalDateTime.of(1990, 5, 20, 9, 30)).data();

            assertThat(chart.dayMaster()).isEqualTo(chart.dayPillar().stem());
            assertThat(chart.dayPillar().stemTenGod())
                    .as("the day stem is the reference point, not a role")
                    .isNull();
            assertThat(chart.yearPillar().stemTenGod()).isNotNull();
            assertThat(chart.monthPillar().stemTenGod()).isNotNull();
            assertThat(chart.hourPillar().stemTenGod()).isNotNull();
        }

        @Test
        @DisplayName("Hour branch follows R10's 23:00 Giờ Tý boundary")
        void hourBranchFollowsTheZiBoundary() {
            assertThat(run(LocalDateTime.of(2000, 6, 15, 23, 30)).data().hourPillar().branch())
                    .as("23:30 is Giờ Tý, not Giờ Hợi")
                    .isEqualTo(EarthlyBranch.RAT);
            assertThat(run(LocalDateTime.of(2000, 6, 15, 12, 0)).data().hourPillar().branch())
                    .isEqualTo(EarthlyBranch.HORSE);
        }
    }

    @Nested
    @DisplayName("Uncertainty that must reach the user (ADR D3)")
    class Uncertainties {

        @Test
        @DisplayName("An unresolvable (date, region) declines instead of guessing an offset")
        void r14bGapReadsTheClockAndWarns() {
            // 1960-1975 is the window where North and South ran different
            // offsets, and R14b has no source for the geographic boundary. With
            // an UNKNOWN region the engine keeps the clock time it was given.
            EngineResult<BaziChart> result = engine.calculate(
                    new BaziInput(instant(LocalDateTime.of(1960, 3, 10, 8, 0)),
                            VietnameseRegion.UNKNOWN, null, BirthTimePrecision.EXACT, null),
                    context());

            assertThat(result.status()).isEqualTo(EngineStatus.SUCCESS);
            assertThat(result.warnings()).anyMatch(w -> w.code().equals("BAZI_REGION_UNKNOWN"));
        }

        @Test
        @DisplayName("The same date with a known region resolves normally")
        void sameDateWithAKnownRegionResolves() {
            EngineResult<BaziChart> result = engine.calculate(
                    new BaziInput(instant(LocalDateTime.of(1960, 3, 10, 8, 0)),
                            VietnameseRegion.SOUTH, null, BirthTimePrecision.EXACT, null),
                    context());

            assertThat(result.status()).isEqualTo(EngineStatus.SUCCESS);
            assertThat(result.data().hasHourPrecision()).isTrue();
        }

        @Test
        @DisplayName("A birth between Tết and Lập Xuân reports both year pillars (R18)")
        void yearBoundaryDisagreementIsReportedNotResolved() {
            // Tết 1984 fell on 2 February; Lập Xuân on 4 February. A birth on
            // 3 February is Giáp Tý by the Tết convention and Quý Hợi by the
            // Lập Xuân convention this engine uses.
            BaziChart chart = run(LocalDateTime.of(1984, 2, 3, 12, 0)).data();

            assertThat(chart.yearPillar().stem()).isEqualTo(HeavenlyStem.QUY);
            assertThat(chart.uncertainties())
                    .filteredOn(u -> "R18".equals(u.researchId()))
                    .hasSize(1)
                    .allSatisfy(u -> {
                        assertThat(u.kind()).isEqualTo(UncertaintyKind.METHODOLOGY_UNRESOLVED);
                        assertThat(u.affectsResult()).isTrue();
                        // Both answers must appear, or the user cannot see that
                        // a choice was made on their behalf.
                        assertThat(u.detail()).contains("QUY").contains("GIAP");
                    });
        }

        @Test
        @DisplayName("A mid-year birth raises no year-boundary uncertainty")
        void noSpuriousYearBoundaryWarning() {
            BaziChart chart = run(LocalDateTime.of(1990, 8, 20, 12, 0)).data();

            assertThat(chart.uncertainties())
                    .noneMatch(u -> "R18".equals(u.researchId()));
        }

        @Test
        @DisplayName("A birth within the guard window of a Tiết Khí instant is flagged (R19)")
        void solarTermBoundaryIsFlagged() {
            // Lập Xuân 2024 computed at 15:11 UTC+7; 15:00 is 11 minutes short,
            // well inside the 40-minute window the model's own accuracy needs.
            EngineResult<BaziChart> result = run(LocalDateTime.of(2024, 2, 4, 15, 0));

            assertThat(result.data().uncertainties())
                    .filteredOn(u -> u.kind() == UncertaintyKind.SOLAR_TERM_BOUNDARY)
                    .hasSize(1)
                    .allSatisfy(u -> assertThat(u.affectsResult()).isTrue());
            assertThat(result.warnings())
                    .anyMatch(w -> w.code().equals("BAZI_SOLAR_TERM_BOUNDARY") && w.critical());
        }

        @Test
        @DisplayName("A birth far from any boundary is not flagged")
        void noSpuriousSolarTermWarning() {
            assertThat(run(LocalDateTime.of(2024, 2, 12, 12, 0)).data().uncertainties())
                    .noneMatch(u -> u.kind() == UncertaintyKind.SOLAR_TERM_BOUNDARY);
        }

        @Test
        @DisplayName("A missing longitude is recorded rather than silently ignored (R10)")
        void missingLongitudeIsRecorded() {
            assertThat(run(LocalDateTime.of(1990, 8, 20, 12, 0)).data().uncertainties())
                    .anyMatch(u -> u.kind() == UncertaintyKind.LONGITUDE_UNKNOWN);
        }

        @Test
        @DisplayName("A supplied longitude shifts local time to mean solar time and drops the caveat")
        void longitudeAppliesTheSolarCorrection() {
            // Ho Chi Minh City sits at ~106.7 E, 1.7 degrees east of the UTC+7
            // standard meridian, so mean solar time runs about 7 minutes ahead.
            var result = engine.calculate(
                    new BaziInput(instant(LocalDateTime.of(1990, 8, 20, 12, 0)),
                            VietnameseRegion.UNKNOWN, 106.7, BirthTimePrecision.EXACT, null),
                    context());
            BaziChart chart = result.data();

            assertThat(chart.localSolarDateTime())
                    .isAfter(LocalDateTime.of(1990, 8, 20, 12, 0))
                    .isBefore(LocalDateTime.of(1990, 8, 20, 12, 15));
            assertThat(chart.uncertainties())
                    .noneMatch(u -> u.kind() == UncertaintyKind.LONGITUDE_UNKNOWN);
        }
    }

    @Nested
    @DisplayName("Contract, evidence and reproducibility")
    class Contract {

        @Test
        @DisplayName("Metadata names the school and source")
        void metadataIsHonest() {
            var metadata = engine.metadata();

            assertThat(metadata.engineId()).isEqualTo("BAZI");
            assertThat(metadata.methodologyId()).isEqualTo("BAZI_TUBINH_CHART");
            assertThat(metadata.status()).isEqualTo(MethodologyStatus.PRODUCTION_READY);
            assertThat(metadata.school()).contains("Lập Xuân").contains("Tiết Khí");
            assertThat(metadata.source()).isNotBlank();
        }

        @Test
        @DisplayName("Evidence covers every pillar, the boundary, the tally, the verdicts and the reading")
        void evidenceIsComplete() {
            var evidence = run(LocalDateTime.of(1984, 2, 5, 12, 0)).evidence();

            assertThat(evidence).extracting(io.destinyos.core.evidence.Evidence::ruleId)
                    .contains("BAZI_PILLAR_YEAR", "BAZI_PILLAR_MONTH", "BAZI_PILLAR_DAY",
                            "BAZI_PILLAR_HOUR", "BAZI_BOUNDARY", "BAZI_ELEMENT_TALLY",
                            "BAZI_DAY_MASTER_STRENGTH", "BAZI_DUNG_THAN", "BAZI_READING")
                    // No gender in this fixture; LuckCycleTest covers the other case.
                    .doesNotContain("BAZI_LUCK_CYCLES");
            // One group id, so pruning and deduplication treat the chart as a
            // single finding rather than as nine unrelated ones.
            assertThat(evidence).filteredOn(e -> !e.ruleId().equals("BAZI_READING"))
                    .extracting(io.destinyos.core.evidence.Evidence::evidenceGroupId)
                    .containsOnly("BAZI_CHART");
        }

        @Test
        @DisplayName("The boundary evidence states which convention produced the year pillar")
        void boundaryEvidenceNamesTheConvention() {
            var boundary = run(LocalDateTime.of(1984, 2, 5, 12, 0)).evidence().stream()
                    .filter(e -> e.ruleId().equals("BAZI_BOUNDARY"))
                    .findFirst()
                    .orElseThrow();

            assertThat(boundary.fact())
                    .containsEntry("yearBoundary", "LAP_XUAN")
                    .containsEntry("baziYear", 1984)
                    .containsEntry("solarMonthIndex", 1)
                    .containsEntry("solarMonthBranch", "TIGER");
            assertThat(boundary.dimension()).isEqualTo(Dimension.TIMING);
        }

        @Test
        @DisplayName("Same input, same versions, same result (Master Spec section 25)")
        void isReproducible() {
            var first = run(LocalDateTime.of(1984, 2, 5, 12, 0)).data();
            var second = run(LocalDateTime.of(1984, 2, 5, 12, 0)).data();

            // Evidence ids are per-calculation UUIDs by design, so the chart -
            // not the EngineResult - is what must compare equal.
            assertThat(second).isEqualTo(first);
        }

        @Test
        @DisplayName("A date outside the supported range is rejected, not extrapolated")
        void outOfRangeDateIsRejected() {
            var validation = engine.validateInput(
                    new BaziInput(instant(LocalDateTime.of(1850, 1, 1, 12, 0)),
                            VietnameseRegion.UNKNOWN, null, BirthTimePrecision.EXACT, null));

            assertThat(validation.valid()).isFalse();
            assertThat(validation.errors()).first()
                    .extracting(io.destinyos.core.result.EngineError::code)
                    .isEqualTo("OUTSIDE_SUPPORTED_RANGE");
        }

        @Test
        @DisplayName("An impossible longitude is rejected")
        void invalidLongitudeIsRejected() {
            var validation = engine.validateInput(
                    new BaziInput(instant(LocalDateTime.of(1990, 1, 1, 12, 0)),
                            VietnameseRegion.UNKNOWN, 500.0, BirthTimePrecision.EXACT, null));

            assertThat(validation.valid()).isFalse();
        }

        @Test
        @DisplayName("A valid input passes validation")
        void validInputPasses() {
            assertThat(engine.validateInput(
                    new BaziInput(instant(LocalDateTime.of(1990, 1, 1, 12, 0)),
                            VietnameseRegion.UNKNOWN, 105.85, BirthTimePrecision.EXACT, null))
                    .valid()).isTrue();
        }

        @Test
        @DisplayName("The engine declares it needs the calendar, and does not need a name or seed")
        void capabilityIsAccurate() {
            var capability = engine.capability();

            assertThat(capability.requiresCalendar()).isTrue();
            assertThat(capability.requiresName()).isFalse();
            assertThat(capability.requiresSeed()).isFalse();
            assertThat(capability.deterministic()).isTrue();
            // False even though an hour improves the result: the engine degrades
            // to year and month pillars rather than declining outright.
            assertThat(capability.requiresBirthTime()).isFalse();
        }
    }

    private EngineResult<BaziChart> run(LocalDateTime vietnamLocal) {
        return engine.calculate(
                new BaziInput(instant(vietnamLocal), VietnameseRegion.UNKNOWN, null,
                        BirthTimePrecision.EXACT, null),
                context());
    }

    private static Instant instant(LocalDateTime vietnamLocal) {
        return vietnamLocal.toInstant(ZoneOffset.ofHours(7));
    }

    private static CalculationContext context() {
        return new CalculationContext("calc-bazi-test", BaziEngine.SCHOOL,
                new MethodologyVersions("1.0", "1.0", "1.0", "1.1"),
                ZoneId.of("Asia/Ho_Chi_Minh"), null, null, Instant.EPOCH,
                null, null, BirthTimePrecision.EXACT, null);
    }
}
