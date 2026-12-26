package io.destinyos.api.controller;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

@WebMvcTest(controllers = CalendarController.class)
class CalendarControllerTest {

    @Autowired
    private MockMvc mockMvc;

    private ResultActions convert(int day, int month, int year, boolean leap) throws Exception {
        return mockMvc.perform(post("/api/v1/calendar/solar").contentType(MediaType.APPLICATION_JSON)
                .content("{\"day\":%d,\"month\":%d,\"year\":%d,\"leap\":%b}".formatted(day, month, year, leap)));
    }

    /** Vietnam's 1985 had a leap second month, from 21 March, and its Tết fell a month before China's. */
    @ParameterizedTest
    @CsvSource({"1,1,1985,false,1985-01-21", "1,2,1985,true,1985-03-21", "1,3,1985,false,1985-04-20"})
    void convertsLunarToSolar(int day, int month, int year, boolean leap, String solar) throws Exception {
        convert(day, month, year, leap).andExpect(status().isOk()).andExpect(jsonPath("$.date").value(solar));
    }

    @Test
    void refusesDatesThatNeverExisted() throws Exception {
        convert(1, 3, 1985, true).andExpect(status().isBadRequest());
        convert(1, 13, 1985, false).andExpect(status().isBadRequest());
        // Of twelve or thirteen months, some have only 29 days.
        int refused = 0;
        for (int month = 1; month <= 12; month++) {
            refused += convert(30, month, 1990, false).andReturn().getResponse().getStatus() == 400 ? 1 : 0;
        }
        org.assertj.core.api.Assertions.assertThat(refused).isBetween(4, 8);
    }
}
