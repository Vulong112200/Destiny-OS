package io.destinyos.engines.ziwei;

import io.destinyos.core.context.Gender;
import java.time.LocalDate;
import java.time.LocalTime;

/** Clock time as remembered. Time and gender are both required; validation says which is missing. */
public record ZiweiInput(LocalDate birthDate, LocalTime birthTime, Gender gender) {
}
