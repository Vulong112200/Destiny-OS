package io.destinyos.ai;

import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import io.destinyos.core.signal.Strength;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Implements AI_NARRATIVE_SPEC.md section 3's pruning priority:
 *
 * <pre>
 * Uu tien: 1. CRITICAL; 2. CONFLICT; 3. STRONG; 4. scenario-relevant MEDIUM;
 *          5. warnings; 6. limitations.
 * Loai:    NEUTRAL; duplicate; irrelevant; raw calculation tree.
 * </pre>
 *
 * <p>Conflicts (priority 2) are never pruned - they live in
 * {@link NarrativeInput#conflicts()} and are always passed through unchanged,
 * never subject to this class's signal budget. Warnings/limitations
 * (priorities 5-6) are likewise passed through as-is: they arrive already
 * curated by the caller from {@code Uncertainty} entries, not as raw
 * candidates this class ranks.
 *
 * <p>What this class actually reduces is {@link NarrativeInput#signals()}:
 *
 * <ol>
 *   <li>Drop {@code NEUTRAL} polarity outright - never informative to a
 *       reader asking "what should I watch for".</li>
 *   <li>Deduplicate by {@code (engine, dimension, polarity, tag)}, keeping
 *       the first occurrence.</li>
 *   <li>Drop everything outside the scenario's dimensions, however strong,
 *       unless it is {@code critical} (project owner, 2026-12-26: a career
 *       question was being answered with love and money). Skipped when
 *       nothing in the run is on topic, since silence would be worse.</li>
 *   <li>Classify the remainder: {@code critical} signals and {@code STRONG}
 *       signals are always kept; {@code MEDIUM} signals are kept only when
 *       their dimension is scenario-relevant (Master Spec section 22's
 *       "irrelevant" is exactly a non-relevant MEDIUM signal); {@code WEAK}
 *       signals are dropped - the spec's priority list has no slot for
 *       them, unless their engine would otherwise go unheard.</li>
 *   <li>Clamp to the section 22 budget (target 8-20). Truncation takes
 *       engines in turn, strongest first, and never removes a critical
 *       signal to make room - critical signals are exactly what Fusion
 *       itself guarantees survive majority voting (FUSION_ENGINE_SPEC.md
 *       section 9), and pruning must not undo that guarantee.</li>
 * </ol>
 */
public final class NarrativePruner {

    /** Master Spec section 22: "Default AI payload muc tieu: 8-20 signals tuy scenario." */
    static final int MAX_SIGNAL_BUDGET = 20;

    private NarrativePruner() {
    }

    public static NarrativeInput prune(NarrativeInput input) {
        List<NarrativeSignalItem> deduped = onTopic(dedupe(input.signals()), input.scenarioRelevantDimensions());
        List<NarrativeSignalItem> classified = deduped.stream()
                .filter(s -> s.polarity() != Polarity.NEUTRAL)
                .filter(s -> s.critical()
                        || s.strength() == Strength.STRONG
                        || (s.strength() == Strength.MEDIUM
                                && input.scenarioRelevantDimensions().contains(s.dimension())))
                .sorted(Comparator.comparingInt(NarrativePruner::priorityRank))
                .toList();

        List<NarrativeSignalItem> withinBudget = enforceBudget(withSilentEngines(classified, deduped,
                input.scenarioRelevantDimensions()));
        return input.withSignals(withinBudget);
    }

    private static List<NarrativeSignalItem> onTopic(List<NarrativeSignalItem> signals, Set<Dimension> relevant) {
        if (signals.stream().noneMatch(s -> relevant.contains(s.dimension()))) {
            return signals;
        }
        return signals.stream().filter(s -> s.critical() || relevant.contains(s.dimension())).toList();
    }

    private static List<NarrativeSignalItem> dedupe(List<NarrativeSignalItem> signals) {
        Set<String> seen = new LinkedHashSet<>();
        List<NarrativeSignalItem> result = new ArrayList<>();
        for (NarrativeSignalItem signal : signals) {
            if (seen.add(signal.dedupeKey())) {
                result.add(signal);
            }
        }
        return result;
    }

    /** Lower rank sorts first: critical, then STRONG, then relevant MEDIUM. */
    private static int priorityRank(NarrativeSignalItem signal) {
        if (signal.critical()) {
            return 0;
        }
        return signal.strength() == Strength.STRONG ? 1 : 2;
    }

    /**
     * An engine whose every signal was neutral or weak, such as a spread of
     * numbered cards, still gets its relevant ones: the user picked it, and a
     * narrative that never mentions it would look broken.
     */
    private static List<NarrativeSignalItem> withSilentEngines(List<NarrativeSignalItem> kept,
            List<NarrativeSignalItem> all, Set<Dimension> relevant) {
        Set<String> heard = kept.stream().map(NarrativeSignalItem::engine).collect(Collectors.toSet());
        List<NarrativeSignalItem> result = new ArrayList<>(kept);
        all.stream().filter(s -> !heard.contains(s.engine()) && relevant.contains(s.dimension()))
                .forEach(result::add);
        return result;
    }

    /** Critical signals first, then one per engine in turn, so no engine crowds the others out. */
    private static List<NarrativeSignalItem> enforceBudget(List<NarrativeSignalItem> ranked) {
        if (ranked.size() <= MAX_SIGNAL_BUDGET) {
            return ranked;
        }
        List<NarrativeSignalItem> result = new ArrayList<>(
                ranked.stream().filter(NarrativeSignalItem::critical).limit(MAX_SIGNAL_BUDGET).toList());
        Map<String, Deque<NarrativeSignalItem>> queues = new LinkedHashMap<>();
        ranked.stream().filter(s -> !s.critical())
                .forEach(s -> queues.computeIfAbsent(s.engine(), k -> new ArrayDeque<>()).add(s));
        while (result.size() < MAX_SIGNAL_BUDGET && !queues.isEmpty()) {
            for (var it = queues.values().iterator(); it.hasNext() && result.size() < MAX_SIGNAL_BUDGET;) {
                var queue = it.next();
                result.add(queue.poll());
                if (queue.isEmpty()) {
                    it.remove();
                }
            }
        }
        return List.copyOf(result);
    }
}
