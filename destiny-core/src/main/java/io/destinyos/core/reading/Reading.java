package io.destinyos.core.reading;

import io.destinyos.core.evidence.Evidence;
import io.destinyos.core.signal.Dimension;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.UUID;

/**
 * Builds one engine's written reading: ordered sections of prose, plus the
 * short text per dimension that signals cite. Stored as an ordinary
 * {@link Evidence} row, so persistence and the API need nothing new.
 *
 * <p>Fact keys: {@code title}, {@code basis} (which school the reading
 * follows), {@code sections} ({@code title}/{@code dimension}/{@code text},
 * paragraphs separated by a blank line, plus {@code topic}, the matter of life
 * the section belongs to so that a reader can bind every system into one book,
 * and an optional one-line {@code close}), {@code meaning} keyed by lower-case
 * dimension, the convention the narrative layer already reads, and
 * {@code timelines}: stretches of time under a group heading, each with a
 * {@code label}, {@code title}, {@code current}, {@code lean} (1, 0, -1) and text.
 */
public final class Reading {

    public static final String RULE_SUFFIX = "_READING";

    private final String title;
    private final String basis;
    private final List<Map<String, Object>> sections = new ArrayList<>();
    private final Map<String, List<Map<String, Object>>> timelines = new LinkedHashMap<>();
    private final Map<Dimension, String> meaning = new EnumMap<>(Dimension.class);

    public Reading(String title, String basis) {
        this.title = title;
        this.basis = basis;
    }

    /** Adds a section; blank paragraphs are skipped, and so is a section left empty. */
    public Reading section(String topic, String sectionTitle, Dimension dimension, List<String> paragraphs) {
        String text = String.join("\n\n",
                paragraphs.stream().filter(p -> p != null && !p.isBlank()).toList());
        if (!text.isEmpty()) {
            Map<String, Object> section = new LinkedHashMap<>();
            section.put("topic", topic);
            section.put("title", sectionTitle);
            section.put("dimension", dimension.name());
            section.put("text", text);
            sections.add(section);
        }
        return this;
    }

    public Reading section(String topic, String sectionTitle, Dimension dimension, String... paragraphs) {
        return section(topic, sectionTitle, dimension, java.util.Arrays.asList(paragraphs));
    }

    /** Gives the section just added its closing line. */
    public Reading close(String line) {
        sections.get(sections.size() - 1).put("close", line);
        return this;
    }

    /** Adds one stretch of time to the timeline headed {@code group}, in the order called. */
    public Reading period(String group, String label, String title, boolean current, int lean,
                          List<String> paragraphs) {
        Map<String, Object> period = new LinkedHashMap<>();
        period.put("label", label);
        period.put("title", title);
        period.put("current", current);
        period.put("lean", Integer.signum(lean));
        period.put("text", String.join("\n\n", paragraphs));
        timelines.computeIfAbsent(group, g -> new ArrayList<>()).add(period);
        return this;
    }

    /** The text a signal of this dimension stands for. */
    public Reading meaning(Dimension dimension, String text) {
        meaning.put(dimension, text);
        return this;
    }

    public Evidence toEvidence(String engineId, String school, String ruleVersion) {
        Map<String, Object> fact = new LinkedHashMap<>();
        fact.put("title", title);
        fact.put("basis", basis);
        fact.put("sections", List.copyOf(sections));
        fact.put("timelines", timelines.entrySet().stream()
                .map(e -> Map.of("title", e.getKey(), "periods", List.copyOf(e.getValue()))).toList());
        Map<String, Object> byDimension = new LinkedHashMap<>();
        meaning.forEach((d, text) -> byDimension.put(d.name().toLowerCase(Locale.ROOT), text));
        fact.put("meaning", byDimension);
        return new Evidence(UUID.randomUUID().toString(), engineId, school,
                engineId + RULE_SUFFIX, ruleVersion, Dimension.OTHER, fact,
                "authored-reading", null, null);
    }
}
