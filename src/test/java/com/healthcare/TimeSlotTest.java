
package com.healthcare;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.time.LocalTime;

import com.healthcare.model.TimeSlot;

class TimeSlotTest {

    @Test
    void newSlotIsInitiallyNotBooked() {

        TimeSlot s = new TimeSlot(
                1,
                1,
                LocalDate.now(),
                LocalTime.NOON,
                LocalTime.NOON.plusMinutes(30),
                false
        );

        assertFalse(s.isBooked());
    }

    @Test
    void setBookedMakesSlotBooked() {

        TimeSlot s = new TimeSlot(
                1,
                1,
                LocalDate.now(),
                LocalTime.NOON,
                LocalTime.NOON.plusMinutes(30),
                false
        );

        s.setBooked(true);

        assertTrue(s.isBooked());
    }
}

