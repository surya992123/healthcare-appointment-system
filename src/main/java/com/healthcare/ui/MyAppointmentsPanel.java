
package com.healthcare.ui;

import com.healthcare.dao.AppointmentDAO;
import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;

import com.healthcare.model.Appointment;
import com.healthcare.model.Patient;
import com.healthcare.model.Doctor;
import com.healthcare.model.TimeSlot;

import com.healthcare.service.AppointmentService;
import com.healthcare.util.FileExporter;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

public class MyAppointmentsPanel extends JPanel {

    private final int patientId;
    private List<Appointment> loadedAppointments = new java.util.ArrayList<>();

    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();
    private final AppointmentService service = new AppointmentService();

    private JTable appointmentTable;
    private DefaultTableModel tableModel;

    private JButton cancelButton;
    private JButton rescheduleButton;
    private JButton receiptButton;

    public MyAppointmentsPanel(Integer patientId) {

        this.patientId = patientId;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        createUI();
        loadAppointments();
    }

    private void createUI() {

        String[] columns = {
                "Appointment ID",
                "Doctor ID",
                "Slot ID",
                "Status",
                "Booking Time",
                "Priority"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        appointmentTable = new JTable(tableModel);
        appointmentTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(appointmentTable), BorderLayout.CENTER);

        cancelButton = new JButton("Cancel Appointment");
        rescheduleButton = new JButton("Reschedule");
        receiptButton = new JButton("Export Receipt");
        JButton refreshButton = new JButton("Refresh");

        JPanel buttonPanel = new JPanel(new FlowLayout());

        buttonPanel.add(cancelButton);
        buttonPanel.add(rescheduleButton);
        buttonPanel.add(receiptButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);

        cancelButton.addActionListener(e -> cancelAppointment());
        rescheduleButton.addActionListener(e -> rescheduleAppointment());
        receiptButton.addActionListener(e -> exportReceipt());
        refreshButton.addActionListener(e -> loadAppointments());
    }

    private void loadAppointments() {

        cancelButton.setEnabled(false);
        rescheduleButton.setEnabled(false);
        receiptButton.setEnabled(false);

        new SwingWorker<List<Appointment>, Void>() {

            @Override
            protected List<Appointment> doInBackground() throws Exception {
                return appointmentDAO.findByPatient(patientId);
            }

            @Override
            protected void done() {

                try {
                    List<Appointment> appointments = get();
                    loadedAppointments = appointments;

                    tableModel.setRowCount(0);

                    for (Appointment a : appointments) {

                        tableModel.addRow(new Object[]{
                                a.getId(),
                                a.getDoctorId(),
                                a.getSlotId(),
                                a.getStatus(),
                                a.getBookingTime(),
                                a.isPriorityFlag() ? "Yes" : "No"
                        });
                    }

                    cancelButton.setEnabled(true);
                    rescheduleButton.setEnabled(true);
                    receiptButton.setEnabled(true);

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    private Appointment getSelectedAppointment() {

        int selectedRow = appointmentTable.getSelectedRow();

        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please select an appointment first."
            );
            return null;
        }

        int modelRow = appointmentTable.convertRowIndexToModel(selectedRow);

        if (modelRow < 0 || modelRow >= loadedAppointments.size()) {
            return null;
        }

        return loadedAppointments.get(modelRow);
    }

    private void cancelAppointment() {

        Appointment appointment = getSelectedAppointment();

        if (appointment == null) {
            return;
        }

        if (!"BOOKED".equalsIgnoreCase(
                appointment.getStatus().toString())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only booked appointments can be cancelled."
            );
            return;
        }

        int choice = JOptionPane.showConfirmDialog(
                this,
                "Are you sure you want to cancel appointment "
                        + appointment.getId() + "?",
                "Confirm Cancellation",
                JOptionPane.YES_NO_OPTION
        );

        if (choice != JOptionPane.YES_OPTION) {
            return;
        }

        cancelButton.setEnabled(false);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                service.cancel(
                        appointment.getId(),
                        patientId
                );

                return null;
            }

            @Override
            protected void done() {

                cancelButton.setEnabled(true);

                try {
                    get();

                    JOptionPane.showMessageDialog(
                            MyAppointmentsPanel.this,
                            "Appointment cancelled successfully."
                    );

                    loadAppointments();

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    private void rescheduleAppointment() {

        Appointment appointment = getSelectedAppointment();

        if (appointment == null) {
            return;
        }

        if (!"BOOKED".equalsIgnoreCase(
                appointment.getStatus().toString())) {

            JOptionPane.showMessageDialog(
                    this,
                    "Only booked appointments can be rescheduled."
            );
            return;
        }

        String dateInput = JOptionPane.showInputDialog(
                this,
                "Enter the new appointment date (yyyy-MM-dd):"
        );

        if (dateInput == null || dateInput.trim().isEmpty()) {
            return;
        }

        LocalDate newDate;

        try {
            newDate = LocalDate.parse(dateInput.trim());
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid date. Please use yyyy-MM-dd format."
            );
            return;
        }

        if (newDate.isBefore(LocalDate.now())) {
            JOptionPane.showMessageDialog(
                    this,
                    "You cannot select a date in the past."
            );
            return;
        }

        rescheduleButton.setEnabled(false);

        new SwingWorker<List<TimeSlot>, Void>() {

            @Override
            protected List<TimeSlot> doInBackground() throws Exception {
                return slotDAO.findAvailable(
                        appointment.getDoctorId(),
                        newDate
                );
            }

            @Override
            protected void done() {

                rescheduleButton.setEnabled(true);

                try {
                    List<TimeSlot> slots = get();

                    if (slots.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                MyAppointmentsPanel.this,
                                "No available slots on this date."
                        );
                        return;
                    }

                    TimeSlot selectedSlot = (TimeSlot)
                            JOptionPane.showInputDialog(
                                    MyAppointmentsPanel.this,
                                    "Select a new appointment slot:",
                                    "Available Slots",
                                    JOptionPane.QUESTION_MESSAGE,
                                    null,
                                    slots.toArray(),
                                    slots.get(0)
                            );

                    if (selectedSlot != null) {
                        performReschedule(
                                appointment,
                                selectedSlot
                        );
                    }

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    private void performReschedule(
            Appointment appointment,
            TimeSlot newSlot) {

        rescheduleButton.setEnabled(false);

        new SwingWorker<Void, Void>() {

            @Override
            protected Void doInBackground() throws Exception {

                service.reschedule(
                        appointment.getId(),
                        patientId,
                        appointment.getDoctorId(),
                        newSlot.getId()
                );

                return null;
            }

            @Override
            protected void done() {

                rescheduleButton.setEnabled(true);

                try {
                    get();

                    JOptionPane.showMessageDialog(
                            MyAppointmentsPanel.this,
                            "Appointment rescheduled successfully."
                    );

                    loadAppointments();

                } catch (Exception ex) {
                    showError(ex);
                    loadAppointments();
                }
            }

        }.execute();
    }

    private void exportReceipt() {

        Appointment appointment = getSelectedAppointment();

        if (appointment == null) {
            return;
        }

        receiptButton.setEnabled(false);

        new SwingWorker<String, Void>() {

            @Override
            protected String doInBackground() throws Exception {

                Patient patient = patientDAO.findById(patientId)
                        .orElseThrow(() ->
                                new Exception("Patient record not found."));

                Doctor doctor = doctorDAO.findById(
                        appointment.getDoctorId()
                ).orElseThrow(() ->
                        new Exception("Doctor record not found."));

                TimeSlot slot = slotDAO.findById(
                        appointment.getSlotId()
                );

                if (slot == null) {
                    throw new Exception("Appointment slot not found.");
                }

                return FileExporter.exportReceipt(
                        appointment,
                        patient,
                        doctor,
                        slot
                );
            }

            @Override
            protected void done() {

                receiptButton.setEnabled(true);

                try {
                    String filePath = get();

                    JOptionPane.showMessageDialog(
                            MyAppointmentsPanel.this,
                            "Receipt exported successfully!\n"
                                    + "File: " + filePath
                    );

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    private void showError(Exception ex) {

        Throwable cause = ex.getCause() != null
                ? ex.getCause()
                : ex;

        JOptionPane.showMessageDialog(
                this,
                cause.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}

