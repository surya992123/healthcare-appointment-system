
package com.healthcare;

import com.healthcare.service.SchedulerService;
import com.healthcare.exception.InvalidDateException;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalTime;

import static org.junit.jupiter.api.Assertions.*;

public class SchedulerServiceTest {

    @Test
    void testGenerateSlotsForPastDate() {

        SchedulerService scheduler = new SchedulerService();

        LocalDate yesterday = LocalDate.now().minusDays(1);

        assertThrows(
                InvalidDateException.class,
                () -> scheduler.generateSlots(
                        1,
                        yesterday,
                        LocalTime.of(9, 0),
                        LocalTime.of(12, 0),
                        30
                )
        );
    }

    @Test
    void testGenerateSlotsForToday() throws Exception {

        SchedulerService scheduler = new SchedulerService();

        int created = scheduler.generateSlots(
                1,
                LocalDate.now(),
                LocalTime.of(9, 0),
                LocalTime.of(12, 0),
                30
        );

        assertTrue(created >= 0);
    }
}

