package com.healthcare.ui;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.ConsultationRecordDAO;
import com.healthcare.model.Appointment;
import com.healthcare.model.ConsultationRecord;
import com.healthcare.model.AppointmentStatus;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.PriorityScheduler;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;
import java.util.ArrayList;
import java.util.Comparator;

public class DoctorViewPanel extends JPanel {

    private final int doctorId;

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final ConsultationRecordDAO recordDAO = new ConsultationRecordDAO();
    private final AppointmentService appointmentService = new AppointmentService();
    private final PriorityScheduler priorityScheduler = new PriorityScheduler();

    private final DefaultTableModel tableModel;
    private final JTable appointmentTable;

    private final JTextField diagnosisField = new JTextField(20);
    private final JTextField prescriptionField = new JTextField(20);
    private final JTextArea notesArea = new JTextArea(4, 20);

    private final JButton completeButton = new JButton("Mark Completed");
    private final JButton historyButton = new JButton("Patient History");
    private final JButton refreshButton = new JButton("Refresh");

    private List<Appointment> loadedAppointments = new ArrayList<>();

    public DoctorViewPanel(int doctorId) {

        this.doctorId = doctorId;

        setLayout(new BorderLayout(10, 10));

        tableModel = new DefaultTableModel(
                new String[]{"Appointment ID", "Patient ID", "Slot ID",
                        "Booking Time", "Priority", "Status"}, 0) {

            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentTable = new JTable(tableModel);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Today's Appointments"));
        topPanel.add(refreshButton);

        add(topPanel, BorderLayout.NORTH);
        add(new JScrollPane(appointmentTable), BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout(5, 5));

        JPanel formPanel = new JPanel(new GridLayout(0, 2, 5, 5));
        formPanel.setBorder(BorderFactory.createTitledBorder("Consultation Details"));

        formPanel.add(new JLabel("Diagnosis:"));
        formPanel.add(diagnosisField);

        formPanel.add(new JLabel("Prescription:"));
        formPanel.add(prescriptionField);

        formPanel.add(new JLabel("Notes:"));
        formPanel.add(new JScrollPane(notesArea));

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.add(historyButton);
        buttonPanel.add(completeButton);

        bottomPanel.add(formPanel, BorderLayout.CENTER);
        bottomPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(bottomPanel, BorderLayout.SOUTH);

        completeButton.setEnabled(false);
        historyButton.setEnabled(false);

        appointmentTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                boolean selected = appointmentTable.getSelectedRow() >= 0;
                completeButton.setEnabled(selected);
                historyButton.setEnabled(selected);
            }
        });

        refreshButton.addActionListener(e -> loadAppointments());
        completeButton.addActionListener(e -> completeAppointment());
        historyButton.addActionListener(e -> showPatientHistory());

        loadAppointments();
    }

    private void loadAppointments() {

        refreshButton.setEnabled(false);
        tableModel.setRowCount(0);
        priorityScheduler.clear();

        new SwingWorker<List<Appointment>, Void>() {

            @Override
            protected List<Appointment> doInBackground() throws Exception {
                return appointmentDAO.findByDoctorAndDate(
                        doctorId, LocalDate.now());
            }

            @Override
            protected void done() {
                refreshButton.setEnabled(true);

                try {
                    loadedAppointments = get();

                    for (Appointment appointment : loadedAppointments) {
                        if (appointment.getStatus() == AppointmentStatus.BOOKED) {
                            priorityScheduler.addAppointment(appointment);
                        }
                    }

                    List<Appointment> orderedAppointments = new ArrayList<>();
                    while (priorityScheduler.hasAppointments()) {
                        orderedAppointments.add(
                                priorityScheduler.getNextAppointment());
                    }

                    for (Appointment appointment : orderedAppointments) {
                        tableModel.addRow(new Object[]{
                                appointment.getId(),
                                appointment.getPatientId(),
                                appointment.getSlotId(),
                                appointment.getBookingTime(),
                                appointment.getPriorityLevel(),
                                appointment.getStatus()
                        });
                    }

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            DoctorViewPanel.this,
                            "Could not load appointments: " + ex.getMessage()
                    );
                }
            }
        }.execute();
    }

    private Appointment getSelectedAppointment() {

        int selectedRow = appointmentTable.getSelectedRow();

        if (selectedRow < 0) {
            return null;
        }

        int appointmentId = (int) tableModel.getValueAt(
                selectedRow, 0);

        return loadedAppointments.stream()
                .filter(a -> a.getId() == appointmentId)
                .findFirst()
                .orElse(null);
    }

    private void completeAppointment() {

        Appointment appointment = getSelectedAppointment();

        if (appointment == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an appointment.");
            return;
        }

        String diagnosis = diagnosisField.getText().trim();
        String prescription = prescriptionField.getText().trim();
        String notes = notesArea.getText().trim();

        if (diagnosis.isEmpty() || prescription.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Diagnosis and prescription are required.");
            return;
        }

        completeButton.setEnabled(false);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {
                appointmentService.complete(
                        appointment.getId(),
                        diagnosis,
                        prescription,
                        notes
                );
                return null;
            }

            @Override
            protected void done() {
                completeButton.setEnabled(true);

                try {
                    get();

                    JOptionPane.showMessageDialog(
                            DoctorViewPanel.this,
                            "Appointment marked as completed."
                    );

                    diagnosisField.setText("");
                    prescriptionField.setText("");
                    notesArea.setText("");

                    loadAppointments();

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            DoctorViewPanel.this,
                            "Could not complete appointment: "
                                    + ex.getCause().getMessage()
                    );
                }
            }
        }.execute();
    }

    private void showPatientHistory() {

        Appointment appointment = getSelectedAppointment();

        if (appointment == null) {
            JOptionPane.showMessageDialog(this,
                    "Please select an appointment.");
            return;
        }

        historyButton.setEnabled(false);

        new SwingWorker<List<ConsultationRecord>, Void>() {

            @Override
            protected List<ConsultationRecord> doInBackground()
                    throws Exception {
                return recordDAO.findByPatient(
                        appointment.getPatientId());
            }

            @Override
            protected void done() {
                historyButton.setEnabled(true);

                try {
                    List<ConsultationRecord> records = get();

                    JTextArea historyArea = new JTextArea(15, 45);
                    historyArea.setEditable(false);

                    if (records.isEmpty()) {
                        historyArea.setText(
                                "No previous consultation records found.");
                    } else {
                        for (ConsultationRecord record : records) {
                            historyArea.append(
                                    "Appointment ID: "
                                            + record.getAppointmentId() + "\n"
                                            + "Diagnosis: "
                                            + record.getDiagnosis() + "\n"
                                            + "Prescription: "
                                            + record.getPrescription() + "\n"
                                            + "Notes: "
                                            + record.getNotes() + "\n"
                                            + "Date: "
                                            + record.getCreatedAt() + "\n"
                                            + "-----------------------------\n"
                            );
                        }
                    }

                    JOptionPane.showMessageDialog(
                            DoctorViewPanel.this,
                            new JScrollPane(historyArea),
                            "Patient Consultation History",
                            JOptionPane.INFORMATION_MESSAGE
                    );

                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            DoctorViewPanel.this,
                            "Could not load history: " + ex.getMessage()
                    );
                }
            }
        }.execute();
    }
}
