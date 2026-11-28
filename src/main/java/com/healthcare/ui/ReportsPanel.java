

package com.healthcare.ui;

import com.healthcare.service.ReportService;
import com.healthcare.util.FileExporter;
import com.healthcare.model.Specialty;

import javax.swing.*;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.ArrayList;

public class ReportsPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    private final JTextArea outputArea = new JTextArea(20, 60);

    private final JButton workloadButton =
            new JButton("Doctor Workload");

    private final JButton specialtyButton =
            new JButton("Appointments by Specialty");

    private final JButton cancellationButton =
            new JButton("Cancellation Rate");

    private final JButton trendButton =
            new JButton("Daily Trend");

    private final JButton exportButton =
            new JButton("Export CSV");

    private String currentReportName = "";
    private String[] currentHeader;
    private List<String[]> currentRows;

    public ReportsPanel() {

        setLayout(new BorderLayout(10, 10));

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(workloadButton);
        buttonPanel.add(specialtyButton);
        buttonPanel.add(cancellationButton);
        buttonPanel.add(trendButton);
        buttonPanel.add(exportButton);

        outputArea.setEditable(false);
        outputArea.setFont(
                new Font(Font.MONOSPACED, Font.PLAIN, 13)
        );

        add(buttonPanel, BorderLayout.NORTH);
        add(new JScrollPane(outputArea), BorderLayout.CENTER);

        exportButton.setEnabled(false);

        workloadButton.addActionListener(
                e -> loadReport("workload")
        );

        specialtyButton.addActionListener(
                e -> loadReport("specialty")
        );

        cancellationButton.addActionListener(
                e -> loadReport("cancellation")
        );

        trendButton.addActionListener(
                e -> loadReport("trend")
        );

        exportButton.addActionListener(
                e -> exportReport()
        );
    }

    // Load selected report in background
    private void loadReport(String type) {

        setButtonsEnabled(false);
        outputArea.setText("Loading report...");

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() throws Exception {

                switch (type) {

                    case "workload":
                        return buildWorkloadReport();

                    case "specialty":
                        return buildSpecialtyReport();

                    case "cancellation":
                        return buildCancellationReport();

                    case "trend":
                        return buildTrendReport();

                    default:
                        return "Unknown report.";
                }
            }

            @Override
            protected void done() {

                try {

                    outputArea.setText(get());

                    exportButton.setEnabled(
                            currentRows != null
                                    && !currentRows.isEmpty()
                    );

                } catch (Exception ex) {

                    outputArea.setText("");
                    exportButton.setEnabled(false);

                    JOptionPane.showMessageDialog(
                            ReportsPanel.this,
                            "Unable to load report: "
                                    + ex.getMessage()
                    );

                } finally {
                    setButtonsEnabled(true);
                }
            }

        }.execute();
    }

    // 1. Doctor Workload Report
    private String buildWorkloadReport() throws Exception {

        Map<String, Long> data =
                reportService.doctorWorkload();

        currentReportName = "doctor_workload";

        currentHeader = new String[]{
                "Doctor",
                "Appointment Count"
        };

        StringBuilder text = new StringBuilder(
                "DOCTOR WORKLOAD REPORT\n\n"
        );

        currentRows = new ArrayList<>();

        for (Map.Entry<String, Long> entry : data.entrySet()) {

            text.append("Doctor: ")
                    .append(entry.getKey())
                    .append(" | Appointments: ")
                    .append(entry.getValue())
                    .append("\n");

            currentRows.add(new String[]{
                    entry.getKey(),
                    String.valueOf(entry.getValue())
            });
        }

        return text.toString();
    }

    // 2. Appointments by Specialty Report
    private String buildSpecialtyReport() throws Exception {

        Map<Specialty, Long> data =
                reportService.appointmentsBySpecialty();

        currentReportName = "appointments_by_specialty";

        currentHeader = new String[]{
                "Specialty",
                "Appointment Count"
        };

        StringBuilder text = new StringBuilder(
                "APPOINTMENTS BY SPECIALTY REPORT\n\n"
        );

        currentRows = new ArrayList<>();

        for (Map.Entry<Specialty, Long> entry : data.entrySet()) {

            text.append(entry.getKey())
                    .append(" | Appointments: ")
                    .append(entry.getValue())
                    .append("\n");

            currentRows.add(new String[]{
                    entry.getKey().toString(),
                    String.valueOf(entry.getValue())
            });
        }

        return text.toString();
    }

    // 3. Cancellation Rate Report
    private String buildCancellationReport() throws Exception {

        double rate = reportService.cancellationRate();

        currentReportName = "cancellation_rate";

        currentHeader = new String[]{
                "Cancellation Rate"
        };

        currentRows = new ArrayList<>();

        currentRows.add(new String[]{
                String.format("%.2f%%", rate)
        });

        return "CANCELLATION RATE REPORT\n\n"
                + String.format(
                "Cancellation Rate: %.2f%%",
                rate
        );
    }

    // 4. Daily Appointment Trend Report
    private String buildTrendReport() throws Exception {

        Map<LocalDate, Long> data =
                reportService.dailyTrend();

        currentReportName = "daily_appointment_trend";

        currentHeader = new String[]{
                "Date",
                "Appointment Count"
        };

        StringBuilder text = new StringBuilder(
                "DAILY APPOINTMENT TREND REPORT\n\n"
        );

        currentRows = new ArrayList<>();

        for (Map.Entry<LocalDate, Long> entry : data.entrySet()) {

            text.append(entry.getKey())
                    .append(" | Appointments: ")
                    .append(entry.getValue())
                    .append("\n");

            currentRows.add(new String[]{
                    entry.getKey().toString(),
                    String.valueOf(entry.getValue())
            });
        }

        return text.toString();
    }

    // Export current report as CSV
    private void exportReport() {

        if (currentRows == null || currentRows.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please generate a report first."
            );

            return;
        }

        exportButton.setEnabled(false);

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() throws Exception {

                return FileExporter.exportCsv(
                        currentReportName,
                        currentHeader,
                        currentRows
                );
            }

            @Override
            protected void done() {

                try {

                    String path = get();

                    JOptionPane.showMessageDialog(
                            ReportsPanel.this,
                            "Report exported successfully:\n"
                                    + path
                    );

                } catch (Exception ex) {

                    JOptionPane.showMessageDialog(
                            ReportsPanel.this,
                            "Export failed: "
                                    + ex.getMessage()
                    );

                } finally {
                    exportButton.setEnabled(
                            currentRows != null
                                    && !currentRows.isEmpty()
                    );
                }
            }

        }.execute();
    }

    // Enable or disable report buttons
    private void setButtonsEnabled(boolean enabled) {

        workloadButton.setEnabled(enabled);
        specialtyButton.setEnabled(enabled);
        cancellationButton.setEnabled(enabled);
        trendButton.setEnabled(enabled);

        exportButton.setEnabled(
                enabled
                        && currentRows != null
                        && !currentRows.isEmpty()
        );
    }
}
