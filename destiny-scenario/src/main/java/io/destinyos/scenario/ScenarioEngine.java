package io.destinyos.scenario;

import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Signal;
import io.destinyos.execution.EngineExecutor;
import io.destinyos.execution.EngineTask;
import io.destinyos.execution.ExecutionOutcome;
import io.destinyos.fusion.FusionEngine;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * Orchestrates one scenario: runs every engine the caller supplied, clamps every signal to the scenario's declared
 * applicability, and hands the result to {@link FusionEngine}
 * (Master Spec section 11).
 *
 * <p>Deliberately generic over concrete engines — this class knows only the
 * {@link io.destinyos.engine.MetaphysicalEngine} SPI via
 * {@link EngineTask}, never a concrete {@code destiny-engine-*} type. The
 * caller (eventually an API layer, today {@code destiny-app} or a test)
 * supplies whichever engines it has actually wired up; a scenario whose
 * policy names an engine the caller does not supply simply does not run
 * that engine, and says so in {@link ScenarioResult#unavailableEngines()}
 * rather than silently proceeding as if it did not exist.
 */
public final class ScenarioEngine {

    private final EngineExecutor executor;
    private final FusionEngine fusion;

    public ScenarioEngine(EngineExecutor executor, FusionEngine fusion) {
        this.executor = Objects.requireNonNull(executor, "executor");
        this.fusion = Objects.requireNonNull(fusion, "fusion");
    }

    public static ScenarioEngine withDefaults() {
        return new ScenarioEngine(EngineExecutor.withDefaults(), new FusionEngine());
    }

    /**
     * Runs {@code scenarioType} with every task supplied. Engines the
     * scenario's policy names count at the level it gives them; the rest
     * count at LOW.
     *
     * @param availableTasks engineId to a ready-to-run task, supplied by
     *                       the caller
     */
    public ScenarioResult run(ScenarioType scenarioType, Map<String, EngineTask<?, ?>> availableTasks,
                              CalculationContext context) {
        Objects.requireNonNull(scenarioType, "scenarioType");
        Objects.requireNonNull(availableTasks, "availableTasks");
        Objects.requireNonNull(context, "context");

        ScenarioDefinition definition = ScenarioRegistry.get(scenarioType);

        if (!definition.policyDefined()) {
            // Master Spec section 11 names this scenario but no document
            // specifies which engines apply to it. Running nothing is the
            // honest choice - guessing an applicability policy here would
            // be an unsourced product decision, not a software judgment
            // call the way Fusion's vote thresholds are.
            // Nothing ran, so everything the caller supplied is input this
            // scenario did not use. It is reported in both lists on purpose:
            // `unavailableEngines` because the run produced no engine results,
            // and `enginesOutsideScenario` because from the caller's side their
            // input went unused, which is the thing they need told.
            return new ScenarioResult(scenarioType, false, new ExecutionOutcome(List.of()),
                    List.copyOf(availableTasks.keySet()),
                    List.copyOf(availableTasks.keySet()), null);
        }

        List<EngineTask<?, ?>> tasksToRun = new ArrayList<>();
        List<String> unavailable = new ArrayList<>();

        for (String engineId : definition.applicableEngines().keySet()) {
            EngineTask<?, ?> task = availableTasks.get(engineId);
            if (task != null) {
                tasksToRun.add(task);
            } else {
                unavailable.add(engineId);
            }
        }

        // Engines the user chose that this scenario's policy does not name still
        // run, at LOW: whoever picks Bát Tự for "Mua sắm" gets a Bát Tự reading
        // (project owner, 2026-12-26). They stay listed so the UI can say the
        // system is a side view on this topic.
        List<String> outsideScenario = new ArrayList<>();
        availableTasks.forEach((engineId, task) -> {
            if (!definition.applicableEngines().containsKey(engineId)) {
                outsideScenario.add(engineId);
                tasksToRun.add(task);
            }
        });

        ExecutionOutcome execution = executor.runAll(tasksToRun, context);

        List<Signal> clampedSignals = execution.flatMap(exec -> {
            Applicability scenarioLevel = outsideScenario.contains(exec.engineId())
                    ? Applicability.LOW : definition.applicabilityFor(exec.engineId());
            return exec.result().signals().stream()
                    .map(s -> clampApplicability(s, scenarioLevel))
                    .toList();
        });

        var fusionResult = fusion.fuse(clampedSignals, definition.dimensions());

        return new ScenarioResult(scenarioType, true, execution, unavailable,
                outsideScenario, fusionResult);
    }

    /**
     * A signal's own applicability can only be narrowed by the scenario,
     * never widened — a scenario that considers an engine MEDIUM cannot
     * make an engine that judged itself LOW into something more relevant
     * than the engine itself claimed.
     */
    private static Signal clampApplicability(Signal signal, Applicability scenarioLevel) {
        Applicability effective = moreRestrictive(signal.applicability(), scenarioLevel);
        if (effective == signal.applicability()) {
            return signal;
        }
        return new Signal(signal.signalId(), signal.engine(), signal.school(), signal.dimension(),
                signal.tag(), signal.polarity(), signal.strength(), effective, signal.critical(),
                signal.evidenceIds(), signal.evidenceGroupId());
    }

    /** Applicability's declared order (HIGH..NOT_APPLICABLE) is already most-to-least relevant. */
    private static Applicability moreRestrictive(Applicability a, Applicability b) {
        return a.ordinal() >= b.ordinal() ? a : b;
    }
}
