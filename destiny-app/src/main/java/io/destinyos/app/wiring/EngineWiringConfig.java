package io.destinyos.app.wiring;

import io.destinyos.api.service.EngineTaskFactory;
import io.destinyos.api.service.EngineTaskFactoryRegistry;
import io.destinyos.engines.astrology.WesternAstrologyEngine;
import io.destinyos.engines.bazi.BaziEngine;
import io.destinyos.engines.fengshui.FengShuiKuaEngine;
import io.destinyos.engines.iching.IChingEngine;
import io.destinyos.engines.numerology.NumerologyEngine;
import io.destinyos.engines.tarot.TarotEngine;
import io.destinyos.engines.ziwei.ZiweiEngine;
import io.destinyos.execution.EngineExecutor;
import io.destinyos.execution.EngineMetrics;
import io.destinyos.fusion.FusionEngine;
import io.destinyos.scenario.ScenarioEngine;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * The one place in the whole application allowed to name every concrete
 * engine — this is what "assembly" means for {@code destiny-app}
 * (its own module Javadoc). Everything downstream (
 * {@code destiny-api}, {@code destiny-scenario}, {@code destiny-fusion})
 * only ever sees the SPI types this class hands out as beans.
 */
@Configuration
@EnableConfigurationProperties(ExecutionProperties.class)
public class EngineWiringConfig {

    @Bean
    public TarotEngine tarotEngine() {
        return new TarotEngine();
    }

    @Bean
    public NumerologyEngine numerologyEngine() {
        return new NumerologyEngine();
    }

    /**
     * Bát Tự, Phase 8a. Registered under the engine id {@code BAZI}, which is
     * the id Master Spec section 7's two worked scenario examples already name -
     * so wiring it here is what finally makes BUSINESS and DAILY_ACTION stop
     * reporting BAZI as an unavailable engine.
     */
    @Bean
    public BaziEngine baziEngine() {
        return new BaziEngine();
    }

    /**
     * Phong Thủy Bát Trạch, Phase 10. Registered under the engine id
     * {@code FENGSHUI_KUA}, which both of Master Spec section 7's worked
     * scenarios already name - so wiring it here is what stops BUSINESS and
     * DAILY_ACTION reporting it as unavailable. Unlike Bát Tự it does emit
     * signals, but only when the caller supplies a facing direction to judge.
     */
    @Bean
    public FengShuiKuaEngine fengShuiKuaEngine() {
        return new FengShuiKuaEngine();
    }

    /**
     * Western astrology, Phase 11. Registered under the engine id
     * {@code WESTERN_ASTROLOGY}, which existing scenario policies (e.g.
     * BUSINESS/PROJECT) already name — so wiring it here is what finally
     * makes those scenarios stop reporting it as unavailable. It contributes
     * chart evidence (Sun sign, Midheaven, Ascendant, Whole Sign houses) and
     * emits no signal (R5/R6 still block the other planets and aspects).
     */
    @Bean
    public WesternAstrologyEngine westernAstrologyEngine() {
        return new WesternAstrologyEngine();
    }

    /**
     * I Ching / Mai Hoa, research item R12, resolved 2026-08-24 for the
     * mechanical (casting/hexagram-identification) layer. Registered under
     * the engine id {@code ICHING}. Contributes chart evidence (the cast
     * hexagram, moving lines, changed hexagram) and emits no signal (which
     * line's judgment text to read is a still-blocked interpretation-layer
     * question, the same shape Tarot was in before its R11 meaning corpus).
     */
    @Bean
    public IChingEngine ichingEngine() {
        return new IChingEngine();
    }

    @Bean
    public ZiweiEngine ziweiEngine() {
        return new ZiweiEngine();
    }

    /**
     * The harness, wired to real metrics (CLAUDE.md section 5, Phase 14).
     *
     * <p>{@code EngineExecutor.withDefaults()} still exists and still records
     * nothing - that is the right default for a unit test. Production is where
     * a metrics backend belongs, and this is the module that assembles
     * production.
     */
    @Bean
    public EngineExecutor engineExecutor(EngineMetrics engineMetrics,
                                         ExecutionProperties executionProperties) {
        return new EngineExecutor(executionProperties.toPolicy(), engineMetrics);
    }

    @Bean
    public FusionEngine fusionEngine() {
        return new FusionEngine();
    }

    @Bean
    public ScenarioEngine scenarioEngine(EngineExecutor executor, FusionEngine fusion) {
        return new ScenarioEngine(executor, fusion);
    }

    /**
     * Keyed by engine id, not Spring bean name — the key an
     * {@code EngineTaskFactory} is registered under here is exactly the
     * string {@code ScenarioDefinition#applicableEngines()} uses to decide
     * whether a scenario wants this engine at all.
     */
    @Bean
    public EngineTaskFactoryRegistry engineTaskFactoryRegistry(TarotEngine tarotEngine,
                                                               NumerologyEngine numerologyEngine,
                                                               BaziEngine baziEngine,
                                                               FengShuiKuaEngine fengShuiKuaEngine,
                                                               WesternAstrologyEngine westernAstrologyEngine,
                                                               IChingEngine ichingEngine,
                                                               ZiweiEngine ziweiEngine,
                                                               TarotTaskFactory tarotTaskFactory,
                                                               NumerologyTaskFactory numerologyTaskFactory,
                                                               BaziTaskFactory baziTaskFactory,
                                                               FengShuiTaskFactory fengShuiTaskFactory,
                                                               AstrologyTaskFactory astrologyTaskFactory,
                                                               IChingTaskFactory ichingTaskFactory,
                                                               ZiweiTaskFactory ziweiTaskFactory) {
        Map<String, EngineTaskFactory> factories = new LinkedHashMap<>();
        factories.put(tarotEngine.engineId(), tarotTaskFactory);
        factories.put(numerologyEngine.engineId(), numerologyTaskFactory);
        factories.put(baziEngine.engineId(), baziTaskFactory);
        factories.put(fengShuiKuaEngine.engineId(), fengShuiTaskFactory);
        factories.put(westernAstrologyEngine.engineId(), astrologyTaskFactory);
        factories.put(ichingEngine.engineId(), ichingTaskFactory);
        factories.put(ziweiEngine.engineId(), ziweiTaskFactory);
        return new EngineTaskFactoryRegistry(factories);
    }
}
