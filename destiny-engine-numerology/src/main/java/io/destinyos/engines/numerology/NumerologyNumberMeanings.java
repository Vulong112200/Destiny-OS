package io.destinyos.engines.numerology;

import io.destinyos.core.reading.ContentTable;
import io.destinyos.core.signal.Polarity;
import java.util.List;
import java.util.Optional;

/** Reads the authored prose from {@code resources/content/numerology*.txt}, keyed by {@code TYPE.value}. */
public final class NumerologyNumberMeanings {

    static final ContentTable CONTENT = ContentTable.load(NumerologyNumberMeanings.class,
            "/content/numerology.txt", "/content/numerology-keywords.txt", "/content/numerology-vong.txt");

    private NumerologyNumberMeanings() {
    }

    /** Empty only for value 0: a name part with no letters to add up, such as a name without vowels. */
    public static Optional<NumerologyNumberMeaning> of(NumerologyNumberType type, int value) {
        if (value == 0) {
            return Optional.empty();
        }
        String key = type + "." + value;
        String[] keywords = CONTENT.get(key + ".keywords").split("; ", 2);
        return Optional.of(new NumerologyNumberMeaning(List.of(keywords[1].split(", ")),
                CONTENT.get(key), Polarity.valueOf(keywords[0])));
    }
}
