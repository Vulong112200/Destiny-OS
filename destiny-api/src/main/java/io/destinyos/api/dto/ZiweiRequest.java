package io.destinyos.api.dto;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * Input for the Tử Vi engine. A missing hour or gender comes back as an engine
 * error that names it; the birthplace is optional.
 *
 * @param birthDate local calendar date of birth
 * @param birthTime clock time of birth
 * @param gender    {@code MALE} or {@code FEMALE}, case-insensitive
 * @param region    as in {@link BaziRequest}; picks the historical clock offset
 * @param longitude degrees east, or {@code null}. Moves the clock to mean solar
 *                  time exactly as Bát Tự does, so both read the same hour
 */
public record ZiweiRequest(LocalDate birthDate, LocalTime birthTime, String gender,
                           String region, Double longitude) {
}
