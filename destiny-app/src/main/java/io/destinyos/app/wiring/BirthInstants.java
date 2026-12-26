package io.destinyos.app.wiring;

import io.destinyos.calendar.HistoricalTimezoneRule;
import io.destinyos.calendar.HistoricalTimezoneRuleTable;
import io.destinyos.calendar.SolarTimeCorrection;
import io.destinyos.calendar.VietnameseRegion;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

/**
 * Turns the clock time on a birth certificate into an instant, using the same
 * historical offsets the engines use to turn it back.
 *
 * <p>The JDK's {@code Asia/Ho_Chi_Minh} is Saigon's history. For the years
 * North and South kept different clocks (1955-1959, 1968-1975) it moved a
 * northern birth by an hour, and could change its hour pillar.
 */
final class BirthInstants {

    private BirthInstants() {
    }

    static Instant of(LocalDateTime local, VietnameseRegion region) {
        return local.toInstant(ZoneOffset.ofTotalSeconds((int) Math.round(offsetHours(local, region) * 3600)));
    }

    /** The clock time moved to mean solar time, as BaziEngine does it; unchanged without a longitude. */
    static LocalDateTime solar(LocalDateTime local, VietnameseRegion region, Double longitude) {
        return longitude == null ? local
                : local.plus(SolarTimeCorrection.meanSolarTimeCorrection(longitude, offsetHours(local, region)));
    }

    private static double offsetHours(LocalDateTime local, VietnameseRegion region) {
        return HistoricalTimezoneRuleTable.resolve(local.toLocalDate(), region)
                .map(HistoricalTimezoneRule::utcOffsetHours).orElse(7.0);
    }
}
