package io.destinyos.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Two people to compare, or one person and the kind of partner to look for.
 *
 * @param relation      what the other person is to the first, a name in
 *                      {@link io.destinyos.scenario.compat.Compatibility.Relation}
 * @param second        the other person; read by the comparison only
 * @param partnerGender gender to look for; read by the search only
 */
public record CompatibilityRequest(String relation, Person first, Person second, String partnerGender) {

    /**
     * @param birthTime {@code null} when not known, never a placeholder
     * @param region    {@code NORTH} or {@code SOUTH}; needed for most births from
     *                  1955 to 1975, when the two ran different clocks
     */
    public record Person(String name, LocalDate birthDate, LocalTime birthTime, String gender, String region) {
    }
}
