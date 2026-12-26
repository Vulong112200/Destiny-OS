package io.destinyos.api.dto;

import io.destinyos.scenario.compat.Compatibility;

import java.util.List;

/**
 * @param topic    what matters first in this relation
 * @param traits   what the tables call a match for this person
 * @param readings passages of the person's own reading about who suits them
 * @param years    lunar birth years, best match first
 */
public record PartnerSearchResponse(String topic, List<Compatibility.Trait> traits, List<Passage> readings,
                                    List<Year> years) {

    public record Passage(String title, String text) {
    }

    /** @param branch the year's animal, e.g. {@code HORSE} */
    public record Year(int year, String name, String branch, List<Compatibility.Aspect> aspects) {
    }
}
