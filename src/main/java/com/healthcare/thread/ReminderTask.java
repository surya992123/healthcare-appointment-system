

package com.healthcare.thread;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.model.Appointment;
import com.healthcare.interfaces.Notifiable;

import java.sql.SQLException;
import java.util.List;
import java.util.concurrent.*;

public class ReminderTask implements Runnable, Notifiable {

    private final AppointmentDAO dao = new AppointmentDAO();

    // Runnable method
    @Override
    public void run() {
        sendReminder();
    }

    // Reminder implementation
    @Override
    public void sendReminder() {

        try {

            // Fetch tomorrow's appointments
            List<Appointment> list = dao.findTomorrow();

            // Display reminders
            for (Appointment a : list) {

                System.out.println(
                        "[REMINDER] Patient "
                                + a.getPatientId()
                                + ": appointment #"
                                + a.getId()
                                + " is tomorrow"
                );
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Schedule automatic reminders
    public static ScheduledExecutorService startDaily() {

        ScheduledExecutorService ses =
                Executors.newSingleThreadScheduledExecutor();

        ses.scheduleAtFixedRate(
                new ReminderTask(),
                0,
                24,
                TimeUnit.HOURS
        );

        return ses;
    }
}

