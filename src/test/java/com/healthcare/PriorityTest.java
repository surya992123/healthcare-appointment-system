
package com.healthcare;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDateTime;
import java.util.List;
import java.util.PriorityQueue;

import com.healthcare.model.Appointment;
import com.healthcare.model.AppointmentStatus;

class PriorityTest {

    @Test
    void emergencyBeforeNormal() {

        Appointment n = new Appointment(
                1, 1, 1, 1,
                AppointmentStatus.BOOKED,
                false,
                LocalDateTime.now()
        );

        Appointment e = new Appointment(
                2, 2, 1, 2,
                AppointmentStatus.BOOKED,
                true,
                LocalDateTime.now()
        );

        n.setPriorityLevel(0);
        e.setPriorityLevel(2);

        PriorityQueue<Appointment> q =
                new PriorityQueue<>(List.of(n, e));

        assertEquals(2, q.poll().getId());
    }
}

