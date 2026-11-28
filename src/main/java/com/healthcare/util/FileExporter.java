
package com.healthcare.util;

import com.healthcare.model.Appointment;
import com.healthcare.model.Patient;
import com.healthcare.model.Doctor;
import com.healthcare.model.TimeSlot;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.util.List;

public class FileExporter {

    // Export data into a CSV file
    public static String exportCsv(
            String baseName,
            String[] header,
            List<String[]> rows
    ) throws IOException {

        // Create reports folder if it doesn't exist
        Files.createDirectories(Paths.get("reports"));

        // Generate file name
        String file = "reports/" + baseName + "_"
                + LocalDate.now() + ".csv";

        try (BufferedWriter w =
                     new BufferedWriter(new FileWriter(file))) {

            // Write column headings
            w.write(String.join(",", header));
            w.newLine();

            // Write each row
            for (String[] row : rows) {
                w.write(String.join(",", row));
                w.newLine();
            }
        }

        return file;
    }

    // Generate an appointment receipt
    public static String exportReceipt(
            Appointment a,
            Patient p,
            Doctor d,
            TimeSlot s
    ) throws IOException {

        // Create receipts folder if it doesn't exist
        Files.createDirectories(Paths.get("receipts"));

        // Generate receipt file name
        String file = "receipts/receipt_" + a.getId() + ".txt";

        try (PrintWriter w =
                     new PrintWriter(new FileWriter(file))) {

            w.println("===== APPOINTMENT RECEIPT =====");
            w.println("Appointment ID : " + a.getId());
            w.println("Patient        : " + p.getName());

            w.println("Doctor         : "
                    + d.getName() + " (" + d.getSpecialty() + ")");

            w.println("Date / Time    : "
                    + s.getDate() + " " + s.getStart());

            w.println("Fee            : Rs. " + d.getFee());

            w.println("Priority       : "
                    + (a.isPriorityFlag() ? "Yes" : "No"));
        }

        return file;
    }
}

