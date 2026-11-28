
package com.healthcare.thread;

import com.healthcare.service.AppointmentService;
import com.healthcare.exception.SlotUnavailableException;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class BookingTask implements Runnable {

    private final AppointmentService service;

    private final int patientId;
    private final int doctorId;
    private final int slotId;

    private final CountDownLatch startSignal;

    private final AtomicInteger success;
    private final AtomicInteger failed;

    // Constructor
    public BookingTask(
            AppointmentService s,
            int patientId,
            int doctorId,
            int slotId,
            CountDownLatch startSignal,
            AtomicInteger success,
            AtomicInteger failed) {

        this.service = s;
        this.patientId = patientId;
        this.doctorId = doctorId;
        this.slotId = slotId;
        this.startSignal = startSignal;
        this.success = success;
        this.failed = failed;
    }

    // Code executed by each thread
    @Override
    public void run() {

        try {

            // Wait until all threads receive the start signal
            startSignal.await();

            // Attempt appointment booking
            service.book(patientId, doctorId, slotId);

            success.incrementAndGet();

            System.out.println(
                    Thread.currentThread().getName() + " BOOKED"
            );

        } catch (SlotUnavailableException e) {

            failed.incrementAndGet();

            System.out.println(
                    Thread.currentThread().getName()
                            + " rejected: " + e.getMessage()
            );

        } catch (Exception e) {

            e.printStackTrace();
        }
    }
}

