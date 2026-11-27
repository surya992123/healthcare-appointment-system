
package com.healthcare;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.model.Doctor;
import com.healthcare.model.Patient;
import com.healthcare.service.SchedulerService;

import java.time.LocalTime;

public class ConsoleTest {

    public static void main(String[] args) throws Exception {

        DoctorDAO dd = new DoctorDAO();
        SchedulerService ss = new SchedulerService();

        System.out.println("========== GENERATING SLOTS ==========");

        for (Doctor d : dd.findAll()) {

            int count = ss.generateForNextDays(
                    d.getId(),
                    7,
                    LocalTime.of(9, 0),
                    LocalTime.of(13, 0),
                    30
            );

            System.out.println(count + " slots for " + d);
        }

        System.out.println("\n========== PATIENT LIST ==========");

        PatientDAO patientDAO = new PatientDAO();

        for (Patient p : patientDAO.findAll()) {
            System.out.println(p);
        }

        System.out.println("\n========== TEST COMPLETED ==========");
    }
}

