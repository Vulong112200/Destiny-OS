package io.destinyos.engines.numerology;

import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.result.EngineError;
import io.destinyos.core.result.EngineResult;
import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Signal;
import io.destinyos.core.signal.Strength;
import io.destinyos.engine.EngineCapability;
import io.destinyos.engine.EngineMetadata;
import io.destinyos.engine.MetaphysicalEngine;
import io.destinyos.engine.MethodologyStatus;
import io.destinyos.engine.SupportedDateRange;
import io.destinyos.engine.ValidationResult;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * Pythagorean numerology only (research item R8). Chaldean is not
 * implemented: no source establishes a Vietnamese-orthography letter mapping
 * for it, and constructing one would be inventing a methodology
 * (CLAUDE.md Rule C).
 *
 * <p><strong>Signals:</strong> each of the five numbers emits one
 * {@code OTHER} signal, and the written reading adds one per life area
 * (career, finance, relationship, timing, decision) that leans with the
 * personal year.
 */
public final class NumerologyEngine implements MetaphysicalEngine<NumerologyInput, NumerologyProfile> {

    public static final String ENGINE_ID = "NUMEROLOGY_PYTHAGOREAN";

    private static final ZoneId VIETNAM = ZoneId.of("Asia/Ho_Chi_Minh");

    private static final EngineMetadata METADATA = new EngineMetadata(
            ENGINE_ID,
            "Thần số học (Pythagoras)",
            "NUMEROLOGY_PYTHAGOREAN",
            "1.0",
            "2.0",
            "Pythagorean",
            "Standard A-Z letter table (converging across all sources checked); "
                    + "Vietnamese normalization policy and Life Path reduction order "
                    + "recorded in docs/RESEARCH_BLOCKERS.md R8, 2026-08-18",
            MethodologyStatus.PRODUCTION_READY
    );

    private static final EngineCapability CAPABILITY = EngineCapability.builder()
            .dimensions(Dimension.values())
            .requiresBirthTime(false)
            .requiresLocation(false)
            .requiresName(true)
            .requiresCalendar(false)
            .deterministic(true)
            .requiresSeed(false)
            .supportedDateRange(SupportedDateRange.unbounded())
            .build();

    @Override
    public EngineResult<NumerologyProfile> calculate(NumerologyInput input, CalculationContext context) {
        Objects.requireNonNull(input, "input");

        NumerologyProfile profile;
        try {
            profile = PythagoreanCalculator.compute(input.fullName(), input.birthDate());
        } catch (IllegalArgumentException e) {
            return EngineResult.invalidInput(List.of(
                    EngineError.of("NUMEROLOGY_INVALID_NAME", e.getMessage(), ENGINE_ID)));
        }

        List<Evidence> evidence = new ArrayList<>(5);
        List<Signal> signals = new ArrayList<>(5);
        addNumber(evidence, signals, "NUMEROLOGY_LIFE_PATH", profile.lifePath(), profile);
        addNumber(evidence, signals, "NUMEROLOGY_EXPRESSION", profile.expression(), profile);
        addNumber(evidence, signals, "NUMEROLOGY_SOUL_URGE", profile.soulUrge(), profile);
        addNumber(evidence, signals, "NUMEROLOGY_PERSONALITY", profile.personality(), profile);
        addNumber(evidence, signals, "NUMEROLOGY_BIRTHDAY", profile.birthday(), profile);

        LocalDate today = context == null || context.calculatedAt() == null ? null
                : LocalDate.ofInstant(context.calculatedAt(), VIETNAM);
        Evidence reading = NumerologyReadingWriter.write(profile, input.birthDate(), today);
        evidence.add(reading);
        signals.addAll(NumerologyReadingWriter.signals(input.birthDate(), today, reading.evidenceId()));

        return EngineResult.success(profile, evidence, signals);
    }

    private static void addNumber(List<Evidence> evidence, List<Signal> signals, String ruleId,
                                  NumerologyResult result, NumerologyProfile profile) {
        String evidenceId = UUID.randomUUID().toString();
        Optional<NumerologyNumberMeaning> meaning =
                NumerologyNumberMeanings.of(result.type(), result.value());
        evidence.add(buildEvidence(evidenceId, ruleId, result, profile, meaning));

        meaning.ifPresent(m ->
                signals.add(new Signal(
                        UUID.randomUUID().toString(),
                        ENGINE_ID,
                        METADATA.school(),
                        Dimension.OTHER,
                        ruleId,
                        m.polarity(),
                        Strength.MEDIUM,
                        Applicability.HIGH,
                        false,
                        List.of(evidenceId),
                        null
                )));
    }

    private static Evidence buildEvidence(String evidenceId, String ruleId, NumerologyResult result,
                                          NumerologyProfile profile, Optional<NumerologyNumberMeaning> meaning) {
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("value", result.value());
        fact.put("isMasterNumber", result.isMasterNumber());
        if (result.type() != NumerologyNumberType.LIFE_PATH
                && result.type() != NumerologyNumberType.BIRTHDAY) {
            fact.put("normalizedName", profile.normalizedName().displayForm());
        }
        meaning.ifPresent(m -> {
            Map<String, Object> meaningFact = new LinkedHashMap<>();
            meaningFact.put("keywords", m.keywords());
            meaningFact.put("text", m.meaning());
            meaningFact.put("polarity", m.polarity().name());
            fact.put("meaning", meaningFact);
        });

        return new Evidence(
                evidenceId,
                ENGINE_ID,
                METADATA.school(),
                ruleId,
                "2.0",
                Dimension.OTHER,
                fact,
                "pythagorean-calculation",
                null,
                null
        );
    }

    @Override
    public ValidationResult validateInput(NumerologyInput input) {
        if (input == null) {
            return ValidationResult.failed("NULL_INPUT", "Numerology input is required.", ENGINE_ID);
        }
        if (input.fullName().isBlank()) {
            return ValidationResult.failed("BLANK_NAME", "Full name must not be blank.", ENGINE_ID);
        }
        if (VietnameseNameNormalizer.tryNormalize(input.fullName()).isEmpty()) {
            return ValidationResult.failed("UNNORMALIZABLE_NAME",
                    "Name contains a character not recognised after normalization "
                            + "(research item R8): '" + input.fullName() + "'.", ENGINE_ID);
        }
        return ValidationResult.ok();
    }

    @Override
    public EngineCapability capability() {
        return CAPABILITY;
    }

    @Override
    public EngineMetadata metadata() {
        return METADATA;
    }
}
