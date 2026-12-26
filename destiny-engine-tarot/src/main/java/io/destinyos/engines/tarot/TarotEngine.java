package io.destinyos.engines.tarot;

import io.destinyos.core.context.CalculationContext;
import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.result.EngineResult;
import io.destinyos.core.signal.Applicability;
import io.destinyos.core.signal.Dimension;
import io.destinyos.core.signal.Polarity;
import io.destinyos.core.signal.Signal;
import io.destinyos.core.signal.Strength;
import io.destinyos.engine.EngineCapability;
import io.destinyos.engine.EngineMetadata;
import io.destinyos.engine.MetaphysicalEngine;
import io.destinyos.engine.MethodologyStatus;
import io.destinyos.engine.SupportedDateRange;
import io.destinyos.engine.ValidationResult;
import java.security.SecureRandom;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Random;
import java.util.UUID;
import java.util.stream.Stream;

/**
 * Seeded, reproducible Tarot draws against the Rider-Waite-Smith deck
 * (Master Spec section 17, DECISION_LOG C6).
 *
 * <p><strong>Randomness policy (DECISION_LOG C6):</strong> a seed is
 * generated with a CSPRNG at draw time if the caller does not supply one,
 * which satisfies Master Spec section 17's "random thực." That seed is then
 * used to seed a deterministic {@link Random} for the shuffle and for
 * orientation, and is always reported in the result, which satisfies
 * CLAUDE.md section 6's reproducibility requirement. A draw that could not be
 * replayed could not be audited, so the two properties are sequential steps,
 * not alternatives.
 *
 * <p><strong>Signals:</strong> each drawn card emits five signals (career,
 * finance, relationship, decision, general), read for the orientation it
 * landed in. Strength follows the standard convention that Major Arcana carry
 * major life themes, court cards a secondary significance, and numbered Minor
 * cards day-to-day matters.
 */
public final class TarotEngine implements MetaphysicalEngine<TarotDrawInput, TarotReading> {

    public static final String ENGINE_ID = "TAROT";
    public static final String SHUFFLE_ALGORITHM_VERSION = "FISHER_YATES-1.0";

    private static final EngineMetadata METADATA = new EngineMetadata(
            ENGINE_ID,
            "Tarot",
            "TAROT_RWS",
            "1.0",
            "2.0",
            "Rider-Waite-Smith (RWS) - 78 cards: 22 Major Arcana, 56 Minor Arcana",
            "DESTINY_OS_MASTER_SPECIFICATION.md section 17",
            MethodologyStatus.PRODUCTION_READY
    );

    private static final EngineCapability CAPABILITY = EngineCapability.builder()
            .dimensions(Dimension.values())
            .requiresBirthTime(false)
            .requiresLocation(false)
            .requiresName(false)
            .requiresCalendar(false)
            .deterministic(true)
            .requiresSeed(true)
            .supportedDateRange(SupportedDateRange.unbounded())
            .build();

    @Override
    public EngineResult<TarotReading> calculate(TarotDrawInput input, CalculationContext context) {
        Objects.requireNonNull(input, "input");

        long seed = input.seedIfPresent().orElseGet(TarotEngine::generateSeed);
        Random random = new Random(seed);

        List<TarotCard> shuffled = new ArrayList<>(TarotDeck.allCards());
        fisherYatesShuffle(shuffled, random);

        int cardCount = input.resolvedCardCount();
        List<String> positions = input.spread().positions(cardCount);

        // Which slots of the shuffled deck get turned over. Taking from the top
        // and letting the querent point at face-down slots draw from the same
        // shuffle and are equally chance-determined; what differs is who made
        // the choice, and the reading records which it was rather than
        // presenting the two as the same event.
        List<Integer> slots = new ArrayList<>(cardCount);
        if (input.pickedByQuerent()) {
            slots.addAll(input.pickedPositions());
        } else {
            for (int i = 1; i <= cardCount; i++) {
                slots.add(i);
            }
        }

        List<TarotCardDraw> draws = new ArrayList<>(cardCount);
        List<Evidence> evidence = new ArrayList<>(cardCount);
        List<Signal> signals = new ArrayList<>();
        String drawGroupId = UUID.randomUUID().toString();

        for (int i = 0; i < cardCount; i++) {
            int slot = slots.get(i);
            TarotCard card = shuffled.get(slot - 1);
            TarotOrientation orientation = decideOrientation(input.orientationPolicy(), random);
            String position = positions.get(i);
            String evidenceId = UUID.randomUUID().toString();

            draws.add(new TarotCardDraw(position, card, orientation));
            evidence.add(buildEvidence(evidenceId, position, card, orientation, drawGroupId,
                    slot, input.pickedByQuerent(), input.spread().hasPositionMeanings()));
            signals.addAll(buildSignals(evidenceId, card, orientation, drawGroupId));
        }

        evidence.add(TarotReadingWriter.write(draws));

        var reading = new TarotReading(input.spread(), draws, seed, TarotDeck.DECK_VERSION,
                SHUFFLE_ALGORITHM_VERSION, input.orientationPolicy());

        return EngineResult.success(reading, evidence, signals);
    }

    /** Five signals per card: MAJOR is STRONG, court cards MEDIUM, numbered Minor cards WEAK. */
    private static List<Signal> buildSignals(String evidenceId, TarotCard card,
                                             TarotOrientation orientation, String groupId) {
        Polarity polarity = card.meaning().side(orientation).polarity();
        Strength strength = card.arcana() == TarotArcana.MAJOR ? Strength.STRONG
                : card.isCourtCard() ? Strength.MEDIUM : Strength.WEAK;
        return Stream.of(Dimension.CAREER, Dimension.FINANCE, Dimension.RELATIONSHIP,
                        Dimension.DECISION, Dimension.OTHER)
                .map(dimension -> signal(card, dimension, polarity, strength, evidenceId, groupId))
                .toList();
    }

    private static Signal signal(TarotCard card, Dimension dimension, Polarity polarity,
                                 Strength strength, String evidenceId, String groupId) {
        return new Signal(
                UUID.randomUUID().toString(),
                ENGINE_ID,
                METADATA.school(),
                dimension,
                card.id() + "_" + dimension.name(),
                polarity,
                strength,
                Applicability.HIGH,
                false,
                List.of(evidenceId),
                groupId
        );
    }

    private static Evidence buildEvidence(String evidenceId, String position, TarotCard card,
                                          TarotOrientation orientation, String groupId,
                                          int deckSlot, boolean pickedByQuerent,
                                          boolean positionHasMeaning) {
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("position", position);
        // Whether `position` means anything. FREE_FORM reports CARD_1, CARD_2 …
        // which is an index, not an interpretation, and a renderer that treats
        // it like PAST or OUTCOME would be inventing a claim the spread
        // deliberately declines to make.
        fact.put("positionHasMeaning", positionHasMeaning);
        // Which slot of the shuffled deck this card came from, and who chose
        // it. Recorded because "the engine took the top three" and "the querent
        // pointed at slots 12, 47 and 63" are different events, and a reading
        // that cannot tell them apart cannot be audited or honestly described.
        fact.put("deckSlot", deckSlot);
        fact.put("selectionMode", pickedByQuerent ? "PICKED_BY_QUERENT" : "TOP_OF_DECK");
        fact.put("cardId", card.id());
        fact.put("cardName", card.name());
        fact.put("arcana", card.arcana().name());
        if (card.suit() != null) {
            fact.put("suit", card.suit().name());
        }
        fact.put("orientation", orientation.name());
        // What the card says in the orientation it landed in. The nested keys
        // are what the narrative layer looks up by dimension.
        TarotCardMeaning meaning = card.meaning();
        TarotCardMeaning.Side side = meaning.side(orientation);
        Map<String, Object> meaningFact = new LinkedHashMap<>();
        meaningFact.put("uprightKeywords", meaning.upright().keywords());
        meaningFact.put("reversedKeywords", meaning.reversed().keywords());
        meaningFact.put("career", side.career());
        meaningFact.put("finance", side.finance());
        meaningFact.put("relationship", side.relationship());
        meaningFact.put("decision", side.decision());
        meaningFact.put("general", side.general());
        fact.put("meaning", meaningFact);

        return new Evidence(
                evidenceId,
                TarotEngine.ENGINE_ID,
                METADATA.school(),
                "TAROT_SEEDED_DRAW",
                SHUFFLE_ALGORITHM_VERSION,
                Dimension.OTHER,
                fact,
                "seeded-draw",
                groupId,
                null
        );
    }

    /**
     * Fisher-Yates, unbiased for a fair {@link Random}. Iterating from the
     * end and drawing an inclusive [0, i] index each step is the textbook
     * form; deviating from it (e.g. always drawing [0, n)) is a well-known
     * source of shuffle bias and would be exactly the kind of "looks right"
     * mistake this class's own Javadoc warns against elsewhere in this
     * codebase.
     */
    private static void fisherYatesShuffle(List<TarotCard> cards, Random random) {
        for (int i = cards.size() - 1; i > 0; i--) {
            int j = random.nextInt(i + 1);
            TarotCard tmp = cards.get(i);
            cards.set(i, cards.get(j));
            cards.set(j, tmp);
        }
    }

    private static TarotOrientation decideOrientation(TarotOrientationPolicy policy, Random random) {
        return switch (policy) {
            case UPRIGHT_ONLY -> TarotOrientation.UPRIGHT;
            case RANDOM_INDEPENDENT_PER_CARD ->
                    random.nextBoolean() ? TarotOrientation.UPRIGHT : TarotOrientation.REVERSED;
        };
    }

    private static long generateSeed() {
        return new SecureRandom().nextLong();
    }

    @Override
    public ValidationResult validateInput(TarotDrawInput input) {
        if (input == null) {
            return ValidationResult.failed("NULL_INPUT", "Tarot draw input is required.", ENGINE_ID);
        }
        // FREE_FORM has no card count of its own, so a missing count is a
        // caller mistake rather than something to default silently - picking a
        // number here would be the engine inventing the shape of the reading.
        if (input.spread().requiresCardCount() && input.cardCount() == null) {
            return ValidationResult.failed("MISSING_CARD_COUNT",
                    "Spread FREE_FORM cần số lá muốn bốc (1-10); hệ thống không tự chọn.",
                    ENGINE_ID);
        }
        try {
            input.resolvedCardCount();
        } catch (IllegalArgumentException e) {
            return ValidationResult.failed("INVALID_CARD_COUNT", e.getMessage(), ENGINE_ID);
        }
        // An invalid pick is the caller's error and has to say what is wrong,
        // because the querent is holding a deck and will want to re-pick.
        return input.pickedPositionsProblem()
                .map(problem -> ValidationResult.failed("INVALID_PICKED_POSITIONS",
                        problem, ENGINE_ID))
                .orElseGet(ValidationResult::ok);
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
