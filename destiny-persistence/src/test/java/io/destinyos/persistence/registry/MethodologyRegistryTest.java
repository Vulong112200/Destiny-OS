package io.destinyos.persistence.registry;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import io.destinyos.engine.MethodologyStatus;
import io.destinyos.persistence.TestApplication;
import jakarta.persistence.EntityManager;
import java.util.Set;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.jdbc.AutoConfigureTestDatabase;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.context.annotation.Import;

/**
 * Tests for the methodology registry (ADR D7) against the real V2 migration
 * schema, on H2 in PostgreSQL-compatibility mode (see class-level Javadoc on
 * {@link io.destinyos.persistence.identity.IdentityPersistenceTest} for why).
 */
@DataJpaTest
@AutoConfigureTestDatabase(replace = AutoConfigureTestDatabase.Replace.NONE)
@Import({TestApplication.class, MethodologyRegistryService.class, MethodologyRegistrySeeder.class})
class MethodologyRegistryTest {

    @Autowired
    private MethodologyRegistryService registry;

    @Autowired
    private EntityManager entityManager;

    @Nested
    @DisplayName("Registering a methodology version (ADR D7)")
    class Registration {

        @Test
        @DisplayName("A blocked methodology round-trips with its research references intact")
        void blockedMethodologyRoundTrips() {
            registry.register("TEST_BAZI", "Bát Tự thử nghiệm", "EASTERN", "1.0",
                    MethodologyStatus.RESEARCH_REQUIRED, null, null,
                    Set.of("R1", "R2", "R3"), "Dụng Thần school not yet selected.");

            entityManager.flush();
            entityManager.clear();

            var latest = registry.latestVersion("TEST_BAZI").orElseThrow();

            assertThat(latest.status()).isEqualTo(MethodologyStatus.RESEARCH_REQUIRED);
            assertThat(latest.researchIds()).containsExactlyInAnyOrder("R1", "R2", "R3");
            assertThat(latest.school()).isNull();
            assertThat(latest.source()).isNull();
        }

        @Test
        @DisplayName("A calculable status without a school is rejected (mirrors EngineMetadata)")
        void calculableWithoutSchoolIsRejected() {
            assertThatThrownBy(() -> registry.register("TEST_TAROT", "Tarot thử nghiệm",
                    "WESTERN", "1.0", MethodologyStatus.PRODUCTION_READY, null,
                    "some-source", Set.of(), null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Rule D");
        }

        @Test
        @DisplayName("A calculable status without a source is rejected (mirrors EngineMetadata)")
        void calculableWithoutSourceIsRejected() {
            assertThatThrownBy(() -> registry.register("TEST_TAROT2", "Tarot thử nghiệm 2",
                    "WESTERN", "1.0", MethodologyStatus.CONTENT_REQUIRED, "Rider-Waite-Smith",
                    null, Set.of(), null))
                    .isInstanceOf(IllegalArgumentException.class)
                    .hasMessageContaining("Rule C");
        }

        @Test
        @DisplayName("An unregistered methodology is not calculable, same as a blocked one")
        void unregisteredIsNotCalculable() {
            // ADR D7: absence and an honest block must both read as
            // "cannot calculate", never as "assume it is fine".
            assertThat(registry.isCalculable("NEVER_REGISTERED")).isFalse();
        }

        @Test
        @DisplayName("Re-registering the same methodology id does not duplicate the parent row")
        void sameMethodologyIdReusesParent() {
            registry.register("TEST_SHARED", "Chung", "EASTERN", "1.0",
                    MethodologyStatus.RESEARCH_REQUIRED, null, null, Set.of("R12"), "v1");
            registry.register("TEST_SHARED", "Chung", "EASTERN", "2.0",
                    MethodologyStatus.RESEARCH_REQUIRED, null, null, Set.of("R12"), "v2");

            entityManager.flush();
            entityManager.clear();

            assertThat(registry.allMethodologies())
                    .filteredOn(m -> m.methodologyId().equals("TEST_SHARED"))
                    .hasSize(1);
            assertThat(registry.allVersions("TEST_SHARED")).hasSize(2);
        }
    }

    @Nested
    @DisplayName("Seeder accuracy against RESEARCH_BLOCKERS.md")
    class SeederAccuracy {

        @Autowired
        private MethodologyRegistrySeeder seeder;

        @Test
        @DisplayName("Every specified methodology is registered, honestly, exactly once")
        void allMethodologiesRegistered() {
            seeder.seed();
            entityManager.flush();
            entityManager.clear();

            // These statuses are transcribed directly from
            // docs/RESEARCH_BLOCKERS.md's register index. If that document
            // changes, this test - and the seeder - must change with it.
            assertStatus("NUMEROLOGY_PYTHAGOREAN", MethodologyStatus.PRODUCTION_READY, "R8");
            assertStatus("NUMEROLOGY_CHALDEAN", MethodologyStatus.RESEARCH_REQUIRED, "R8");
            assertStatus("TAROT_RWS", MethodologyStatus.PRODUCTION_READY, "R11");
            // Phase 8 is two entries with genuinely different statuses.
            assertStatus("BAZI_TUBINH_CHART", MethodologyStatus.PRODUCTION_READY, "R18", "R19");
            // R3 resolved 2026-08-24 (DECISION_LOG.md, six decisions): Thieu
            // Vi Hoa's own point-scoring method, a named school separate
            // from BAZI_TUBINH_CHART's own school, the same split reasoning
            // as WESTERN_ASTROLOGY_CHART_ANGLES vs WESTERN_ASTROLOGY.
            assertStatus("BAZI_DAY_MASTER_STRENGTH_TVH", MethodologyStatus.PRODUCTION_READY, "R3");
            // R2 (Đại Vận) left this entry on 2026-08-22 when its direction
            // rule and day-to-year conversion were verified against published
            // worked examples; the sequence moved to BAZI_TUBINH_CHART. R20,
            // R21 and R22 joined it on 2026-08-23 — an audit against Master
            // Spec §13 found three named components (combinations/clashes,
            // Liu Nian/Yue/Ri, Shen Sha) with no research id at all, which is
            // why the engine could not report them as blocked.
            assertStatus("BAZI", MethodologyStatus.PRODUCTION_READY,
                    "R1", "R3", "R20", "R21", "R22");
            assertStatus("ZIWEI", MethodologyStatus.PRODUCTION_READY, "R4");
            // Phase 11 (2026-08-23): the chart half split off the same way
            // BAZI_TUBINH_CHART split from BAZI, once R5 (ephemeris) and R6
            // (zodiac/house system) were decided for the Sun/angles/houses.
            // WESTERN_ASTROLOGY itself (the interpretive half - other planets,
            // aspects) stays blocked, which is the point of the split.
            assertStatus("WESTERN_ASTROLOGY_CHART_ANGLES", MethodologyStatus.CONTENT_REQUIRED,
                    "R5", "R6");
            assertStatus("WESTERN_ASTROLOGY", MethodologyStatus.RESEARCH_REQUIRED, "R5", "R6");
            // Phase 10: four of R7's five items are closed, and the fifth (the
            // year boundary) is represented per calculation rather than guessed -
            // the same model CALENDAR_VN_TRADITIONAL uses for R14b.
            assertStatus("FENGSHUI_KUA", MethodologyStatus.PRODUCTION_READY, "R7");
            // R12 resolved 2026-08-24 for the casting/hexagram-identification
            // half (Opus verification found no error) - split off the same
            // way WESTERN_ASTROLOGY_CHART_ANGLES split from WESTERN_ASTROLOGY.
            // ICHING and MAIHOA now cover the interpretive half only.
            assertStatus("ICHING_HEXAGRAM_CASTING", MethodologyStatus.CONTENT_REQUIRED, "R12");
            // R24/R25 (2026-08-31): quẻ từ/hào từ content authored from a
            // real book (Ngô Tất Tố), split off the same way BAZI_TUBINH_CHART
            // split BAZI_DAY_MASTER_STRENGTH_TVH.
            assertStatus("ICHING_HEXAGRAM_JUDGMENT_NGOTATTO", MethodologyStatus.CONTENT_REQUIRED,
                    "R24", "R25");
            assertStatus("ICHING", MethodologyStatus.RESEARCH_REQUIRED, "R12", "R24");
            assertStatus("MAIHOA", MethodologyStatus.RESEARCH_REQUIRED, "R12");
            assertStatus("QIMEN", MethodologyStatus.OUT_OF_SCOPE, "R13");
            assertStatus("CALENDAR_VN_TRADITIONAL", MethodologyStatus.PRODUCTION_READY,
                    "R14b", "R17");
        }

        @Test
        @DisplayName("Only content-gated and production-ready entries are calculable")
        void onlyContentGatedEntriesAreCalculable() {
            // TAROT_RWS and NUMEROLOGY_PYTHAGOREAN are PRODUCTION_READY:
            // algorithms golden-tested and Vietnamese interpretive content
            // now authored (R11, R8) - both emit real signals.
            // CALENDAR_VN_TRADITIONAL is PRODUCTION_READY (destiny-calendar,
            // golden-tested against Ho Ngoc Duc's published tables) despite
            // R14b/R17 remaining open - those affect specific (date, region)
            // calculations, not the methodology as a whole.
            // Every other seeded entry is RESEARCH_REQUIRED,
            // DECISION_REQUIRED or OUT_OF_SCOPE and must not be calculable.
            seeder.seed();
            entityManager.flush();
            entityManager.clear();

            // BAZI_TUBINH_CHART is CONTENT_REQUIRED: the chart algorithm is
            // verified and calculable while the interpretive content that would
            // make it a reading is not - the same state TAROT_RWS was in before
            // its meaning corpus was authored. BAZI and ZIWEI joined on
            // 2026-12-26 when the owner chose one school for each.
            // ICHING_CAT_HUNG_LEXICAL (CONTENT_REQUIRED) and
            // ICHING_HAO_LAM_CHU_NGUYENHIENLE (PRODUCTION_READY) joined on
            // 2026-09-01. The first is what closed CAT_HUNG_POLARITY and let
            // Kinh Dịch emit Signals; the second is PRODUCTION_READY because
            // the rule is fully determined by the hexagram's own structure and
            // golden-tested against two worked examples printed in the source —
            // it needs no further content, only Evidence, by design.
            Set<String> calculable = Set.of("TAROT_RWS", "NUMEROLOGY_PYTHAGOREAN",
                    "CALENDAR_VN_TRADITIONAL", "BAZI_TUBINH_CHART",
                    "BAZI_DAY_MASTER_STRENGTH_TVH", "FENGSHUI_KUA",
                    "WESTERN_ASTROLOGY_CHART_ANGLES", "ICHING_HEXAGRAM_CASTING",
                    "ICHING_HEXAGRAM_JUDGMENT_NGOTATTO", "ICHING_CAT_HUNG_LEXICAL",
                    "ICHING_HAO_LAM_CHU_NGUYENHIENLE", "BAZI", "ZIWEI");

            for (String id : calculable) {
                assertThat(registry.isCalculable(id)).as("%s should be calculable", id).isTrue();
            }

            for (var methodology : registry.allMethodologies()) {
                if (calculable.contains(methodology.methodologyId())) {
                    continue;
                }
                assertThat(registry.isCalculable(methodology.methodologyId()))
                        .as("%s should not be calculable yet", methodology.methodologyId())
                        .isFalse();
            }
        }

        @Test
        @DisplayName("Seeding twice does not duplicate rows (idempotent)")
        void seedingTwiceIsIdempotent() {
            seeder.seed();
            seeder.seed();
            entityManager.flush();
            entityManager.clear();

            assertThat(registry.allVersions("BAZI")).hasSize(1);
            assertThat(registry.allVersions("BAZI_TUBINH_CHART")).hasSize(1);
        }

        private void assertStatus(String methodologyId, MethodologyStatus expected,
                                  String... expectedResearchIds) {
            var latest = registry.latestVersion(methodologyId)
                    .orElseThrow(() -> new AssertionError(methodologyId + " was not registered"));

            assertThat(latest.status())
                    .as("%s status", methodologyId)
                    .isEqualTo(expected);
            assertThat(latest.researchIds())
                    .as("%s research references", methodologyId)
                    .containsExactlyInAnyOrder(expectedResearchIds);
        }
    }
}
