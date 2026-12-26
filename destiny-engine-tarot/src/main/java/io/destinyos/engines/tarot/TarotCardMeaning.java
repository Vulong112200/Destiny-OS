package io.destinyos.engines.tarot;

import io.destinyos.core.signal.Polarity;
import java.util.List;
import java.util.Objects;

/**
 * What one card says, upright and reversed. Authored reference data
 * ({@link TarotCardMeanings}), never generated at runtime (CLAUDE.md Rule B);
 * the ideas follow A.E. Waite's <i>Pictorial Key to the Tarot</i>.
 */
public record TarotCardMeaning(Side upright, Side reversed) {

    /**
     * One orientation. Polarity is authored once per orientation, not per
     * dimension.
     */
    public record Side(List<String> keywords, Polarity polarity, String career, String finance,
                       String relationship, String decision, String general) {
        public Side {
            keywords = List.copyOf(keywords);
            Objects.requireNonNull(polarity, "polarity");
        }
    }

    public TarotCardMeaning {
        Objects.requireNonNull(upright, "upright");
        Objects.requireNonNull(reversed, "reversed");
    }

    public Side side(TarotOrientation orientation) {
        return orientation == TarotOrientation.UPRIGHT ? upright : reversed;
    }
}
