package io.destinyos.app.wiring;

import io.destinyos.calendar.HistoricalTimezoneRule;
import io.destinyos.calendar.HistoricalTimezoneRuleTable;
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
        double hours = HistoricalTimezoneRuleTable.resolve(local.toLocalDate(), region)
                .map(HistoricalTimezoneRule::utcOffsetHours).orElse(7.0);
        return local.toInstant(ZoneOffset.ofTotalSeconds((int) Math.round(hours * 3600)));
    }
}
