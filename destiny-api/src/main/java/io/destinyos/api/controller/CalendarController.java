package io.destinyos.api.controller;

import io.destinyos.calendar.LunarCalendar;
import io.destinyos.calendar.LunarDate;
import java.time.LocalDate;
import java.util.Map;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * Turns a lunar birthday into the solar date every engine takes. A POST, so
 * the birthday stays out of URLs and access logs.
 */
@RestController
@RequestMapping("/api/v1/calendar")
public class CalendarController {

    private static final double HANOI = 7.0;

    @PostMapping("/solar")
    public Map<String, LocalDate> solar(@RequestBody LunarDate lunar) {
        if (lunar.year() < 1900 || lunar.year() > 2100 || lunar.month() < 1 || lunar.month() > 12
                || lunar.day() < 1 || lunar.day() > 30) {
            throw new IllegalArgumentException("Ngày âm cần ngày 1 đến 30, tháng 1 đến 12, năm 1900 đến 2100.");
        }
        int[] date = LunarCalendar.toGregorian(lunar, HANOI);
        // Day 30 of a 29-day month lands on the next month, so convert back and compare.
        if (date == null || !lunar.equals(LunarCalendar.toLunar(date[0], date[1], date[2], HANOI))) {
            throw new IllegalArgumentException(
                    "Không có ngày âm này: năm đó không nhuận tháng này, hoặc tháng đó chỉ có 29 ngày.");
        }
        return Map.of("date", LocalDate.of(date[2], date[1], date[0]));
    }
}
