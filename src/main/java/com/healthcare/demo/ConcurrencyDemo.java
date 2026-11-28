
package com.healthcare.demo;

import com.healthcare.service.AppointmentService;
import com.healthcare.dao.SlotDAO;
import com.healthcare.model.TimeSlot;
import com.healthcare.thread.BookingTask;

import java.time.LocalDate;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrencyDemo {

    public static void main(String[] args) throws Exception {

        // Create appointment service
        AppointmentService svc = new AppointmentService();

        int doctorId = 1;

        // Find an available slot for tomorrow
        TimeSlot slot = new SlotDAO()
                .findAvailable(
                        doctorId,
                        LocalDate.now().plusDays(1)
                ).get(0);

        // Create a thread pool with 4 threads
        ExecutorService pool =
                Executors.newFixedThreadPool(4);

        // All threads wait for this signal
        CountDownLatch start = new CountDownLatch(1);

        // Counters
        AtomicInteger ok = new AtomicInteger();
        AtomicInteger fail = new AtomicInteger();

        // Submit 10 booking tasks
        for (int i = 1; i <= 10; i++) {

            pool.submit(
                    new BookingTask(
                            svc,
                            (i % 5) + 1,
                            doctorId,
                            slot.getId(),
                            start,
                            ok,
                            fail
                    )
            );
        }

        // Release all waiting tasks
        start.countDown();

        // Stop accepting new tasks
        pool.shutdown();

        // Wait for all tasks to finish
        boolean completed = pool.awaitTermination(
                30,
                TimeUnit.SECONDS
        );

        if (!completed) {
            pool.shutdownNow();
            throw new IllegalStateException(
                    "Booking tasks did not finish within 30 seconds"
            );
        }

        // Display results
        System.out.println("-------------------------");
        System.out.println("Success = " + ok);
        System.out.println("Rejected = " + fail);
        System.out.println("-------------------------");

    }
}

