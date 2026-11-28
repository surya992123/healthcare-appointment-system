

package com.healthcare.ui;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.exception.SlotUnavailableException;
import com.healthcare.model.Appointment;
import com.healthcare.model.Doctor;
import com.healthcare.model.Specialty;
import com.healthcare.model.TimeSlot;
import com.healthcare.service.AppointmentService;

import javax.swing.*;
import java.awt.*;
import java.util.Date;
import java.util.List;

public class BookingPanel extends JPanel {

    private final Integer patientId;

    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();
    private final AppointmentService service = new AppointmentService();

    private JComboBox<Specialty> specialtyCombo;
    private JComboBox<Doctor> doctorCombo;
    private JSpinner dateSpinner;
    private JList<TimeSlot> slotList;
    private DefaultListModel<TimeSlot> slotModel;
    private JButton bookBtn;

    public BookingPanel(Integer patientId) {
        this.patientId = patientId;

        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        createUI();
        loadDoctors();
    }

    private void createUI() {

        JPanel selectionPanel = new JPanel(new GridLayout(3, 2, 10, 10));

        specialtyCombo = new JComboBox<>(Specialty.values());
        doctorCombo = new JComboBox<>();

        dateSpinner = new JSpinner(
                new SpinnerDateModel(new Date(), null, null,
                        java.util.Calendar.DAY_OF_MONTH)
        );

        dateSpinner.setEditor(
                new JSpinner.DateEditor(dateSpinner, "yyyy-MM-dd")
        );

        selectionPanel.add(new JLabel("Select Specialty:"));
        selectionPanel.add(specialtyCombo);

        selectionPanel.add(new JLabel("Select Doctor:"));
        selectionPanel.add(doctorCombo);

        selectionPanel.add(new JLabel("Select Date:"));
        selectionPanel.add(dateSpinner);

        add(selectionPanel, BorderLayout.NORTH);

        slotModel = new DefaultListModel<>();
        slotList = new JList<>(slotModel);

        slotList.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        add(new JScrollPane(slotList), BorderLayout.CENTER);

        bookBtn = new JButton("Book Appointment");

        JPanel bottomPanel = new JPanel();
        bottomPanel.add(bookBtn);

        add(bottomPanel, BorderLayout.SOUTH);

        specialtyCombo.addActionListener(e -> loadDoctors());

        doctorCombo.addActionListener(e -> refreshSlots());

        dateSpinner.addChangeListener(e -> refreshSlots());

        bookBtn.addActionListener(e -> bookAppointment());
    }

    private void loadDoctors() {

        Specialty specialty =
                (Specialty) specialtyCombo.getSelectedItem();

        if (specialty == null) {
            return;
        }

        doctorCombo.setEnabled(false);
        bookBtn.setEnabled(false);

        new SwingWorker<List<Doctor>, Void>() {

            @Override
            protected List<Doctor> doInBackground() throws Exception {
                return doctorDAO.searchDoctor(specialty);
            }

            @Override
            protected void done() {
                try {
                    List<Doctor> doctors = get();

                    doctorCombo.removeAllItems();

                    for (Doctor doctor : doctors) {
                        doctorCombo.addItem(doctor);
                    }

                    doctorCombo.setEnabled(true);
                    refreshSlots();

                    if (doctors.isEmpty()) {
                        slotModel.clear();
                        JOptionPane.showMessageDialog(
                                BookingPanel.this,
                                "No doctors found for this specialty."
                        );
                    }

                } catch (Exception ex) {
                    doctorCombo.setEnabled(true);
                    bookBtn.setEnabled(true);
                    showError(ex);
                }
            }

        }.execute();
    }

    private void refreshSlots() {

        Doctor doctor =
                (Doctor) doctorCombo.getSelectedItem();

        if (doctor == null) {
            slotModel.clear();
            bookBtn.setEnabled(false);
            return;
        }

        Date selectedDate = (Date) dateSpinner.getValue();

        java.time.LocalDate date = selectedDate.toInstant()
                .atZone(java.time.ZoneId.systemDefault())
                .toLocalDate();

        slotModel.clear();
        bookBtn.setEnabled(false);

        new SwingWorker<List<TimeSlot>, Void>() {

            @Override
            protected List<TimeSlot> doInBackground() throws Exception {
                return slotDAO.findAvailable(doctor.getId(), date);
            }

            @Override
            protected void done() {
                try {
                    List<TimeSlot> slots = get();

                    slotModel.clear();

                    for (TimeSlot slot : slots) {
                        slotModel.addElement(slot);
                    }

                    bookBtn.setEnabled(!slots.isEmpty());

                    if (slots.isEmpty()) {
                        JOptionPane.showMessageDialog(
                                BookingPanel.this,
                                "No available slots for this doctor on this date."
                        );
                    }

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    private void bookAppointment() {

        TimeSlot slot = slotList.getSelectedValue();

        Doctor doctor =
                (Doctor) doctorCombo.getSelectedItem();

        if (doctor == null) {
            JOptionPane.showMessageDialog(this, "Select a doctor.");
            return;
        }

        if (slot == null) {
            JOptionPane.showMessageDialog(this, "Select an available slot.");
            return;
        }

        if (patientId == null) {
            JOptionPane.showMessageDialog(this, "Patient ID is missing.");
            return;
        }

        bookBtn.setEnabled(false);

        new SwingWorker<Appointment, Void>() {

            @Override
            protected Appointment doInBackground() throws Exception {
                return service.book(
                        patientId,
                        doctor.getId(),
                        slot.getId()
                );
            }

            @Override
            protected void done() {

                bookBtn.setEnabled(true);

                try {
                    Appointment appointment = get();

                    JOptionPane.showMessageDialog(
                            BookingPanel.this,
                            "Appointment booked successfully!\nAppointment ID: "
                                    + appointment.getId()
                    );

                    refreshSlots();

                } catch (Exception ex) {

                    Throwable cause = ex.getCause() != null
                            ? ex.getCause()
                            : ex;

                    if (cause instanceof SlotUnavailableException) {
                        showAlternatives(doctor, slot);
                    } else {
                        JOptionPane.showMessageDialog(
                                BookingPanel.this,
                                cause.getMessage(),
                                "Booking Error",
                                JOptionPane.ERROR_MESSAGE
                        );
                        refreshSlots();
                    }
                }
            }

        }.execute();
    }

    private void showAlternatives(Doctor doctor, TimeSlot slot) {

        JOptionPane.showMessageDialog(
                this,
                "Sorry! The selected slot is no longer available.\n"
                        + "Please select another available slot."
        );

        refreshSlots();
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


