package io.destinyos.engines.tarot;

import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.signal.Polarity;
import java.util.List;

/** Reads the authored prose for a card from {@code resources/content/tarot-*.txt}. */
public final class TarotCardMeanings {

    public static final String CONTENT_VERSION = "2.0";

    static final ContentTable CONTENT = ContentTable.load(TarotCardMeanings.class,
            "/content/tarot-keywords.txt", "/content/tarot-major.txt", "/content/tarot-wands.txt",
            "/content/tarot-cups.txt", "/content/tarot-swords.txt", "/content/tarot-pentacles.txt");

    private TarotCardMeanings() {
    }

    /** Throws if any text of the card is missing. */
    public static TarotCardMeaning forId(String cardId) {
        return new TarotCardMeaning(side(cardId + ".up."), side(cardId + ".rev."));
    }

    private static TarotCardMeaning.Side side(String prefix) {
        String[] keywords = CONTENT.get(prefix + "keywords").split("; ", 2);
        return new TarotCardMeaning.Side(List.of(keywords[1].split(", ")), Polarity.valueOf(keywords[0]),
                CONTENT.get(prefix + "career"), CONTENT.get(prefix + "finance"),
                CONTENT.get(prefix + "relationship"), CONTENT.get(prefix + "decision"),
                CONTENT.get(prefix + "general"));
    }
}
