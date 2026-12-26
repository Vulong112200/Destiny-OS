package io.destinyos.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Input for the Tử Vi engine. All three are needed; a missing hour or gender
 * comes back as an engine error that names it.
 *
 * @param birthDate local calendar date of birth
 * @param birthTime clock time of birth
 * @param gender    {@code MALE} or {@code FEMALE}, case-insensitive
 */
public record ZiweiRequest(LocalDate birthDate, LocalTime birthTime, String gender) {
}
