
package com.healthcare.ui;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.model.Doctor;
import com.healthcare.model.TimeSlot;
import com.healthcare.service.AppointmentService;
import com.healthcare.service.RecommendationService;
import com.healthcare.exception.SlotUnavailableException;

import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public class AppointmentBookingFrame extends JFrame {

    // Services and DAO objects
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();

    private final AppointmentService appointmentService =
            new AppointmentService();

    private final RecommendationService recommendationService =
            new RecommendationService();

    // UI components
    private final JTextField patientIdField = new JTextField(15);
    private final JTextField dateField =
            new JTextField(LocalDate.now().toString(), 15);

    private final JComboBox<Doctor> doctorBox = new JComboBox<>();
    private final JComboBox<TimeSlot> slotBox = new JComboBox<>();

    private final JButton loadSlotsButton =
            new JButton("Load Available Slots");

    private final JButton bookButton =
            new JButton("Book Appointment");

    public AppointmentBookingFrame() {

        setTitle("Healthcare Appointment Booking");
        setSize(500, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        createUI();
        loadDoctors();
    }

    // Create the booking screen
    private void createUI() {

        JPanel panel = new JPanel(new GridLayout(6, 2, 10, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        );

        panel.add(new JLabel("Patient ID:"));
        panel.add(patientIdField);

        panel.add(new JLabel("Select Doctor:"));
        panel.add(doctorBox);

        panel.add(new JLabel("Appointment Date (YYYY-MM-DD):"));
        panel.add(dateField);

        panel.add(new JLabel("Available Slots:"));
        panel.add(slotBox);

        panel.add(loadSlotsButton);
        panel.add(bookButton);

        add(panel);

        loadSlotsButton.addActionListener(e -> loadSlots());

        bookButton.addActionListener(e -> bookAppointment());
    }

    // Load doctors into dropdown
    private void loadDoctors() {

        try {
            List<Doctor> doctors = doctorDAO.findAll();

            for (Doctor doctor : doctors) {
                doctorBox.addItem(doctor);
            }

            if (doctors.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No doctors found in the database."
                );
            }

        } catch (SQLException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading doctors: " + e.getMessage()
            );
        }
    }

    // Load available slots for selected doctor and date
    private void loadSlots() {

        try {

            Doctor selectedDoctor =
                    (Doctor) doctorBox.getSelectedItem();

            if (selectedDoctor == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a doctor."
                );
                return;
            }

            LocalDate date =
                    LocalDate.parse(dateField.getText().trim());

            List<TimeSlot> slots =
                    slotDAO.findAvailable(
                            selectedDoctor.getId(),
                            date
                    );

            slotBox.removeAllItems();

            for (TimeSlot slot : slots) {
                slotBox.addItem(slot);
            }

            if (slots.isEmpty()) {
                JOptionPane.showMessageDialog(
                        this,
                        "No available slots for this doctor on " + date
                );
            }

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Error loading slots: " + e.getMessage()
            );
        }
    }

    // Book the selected appointment
    private void bookAppointment() {

        try {

            int patientId = Integer.parseInt(
                    patientIdField.getText().trim()
            );

            Doctor selectedDoctor =
                    (Doctor) doctorBox.getSelectedItem();

            TimeSlot selectedSlot =
                    (TimeSlot) slotBox.getSelectedItem();

            if (selectedDoctor == null || selectedSlot == null) {
                JOptionPane.showMessageDialog(
                        this,
                        "Please select a doctor and an available slot."
                );
                return;
            }

            appointmentService.book(
                    patientId,
                    selectedDoctor.getId(),
                    selectedSlot.getId()
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Appointment booked successfully!"
            );

            loadSlots();

        } catch (SlotUnavailableException e) {

            JOptionPane.showMessageDialog(
                    this,
                    "This slot is no longer available. Showing alternatives."
            );

            showRecommendations();

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Booking failed: " + e.getMessage()
            );
        }
    }

    // Recommend alternative slots and doctors
    private void showRecommendations() {

        try {

            Doctor selectedDoctor =
                    (Doctor) doctorBox.getSelectedItem();

            if (selectedDoctor == null) {
                return;
            }

            LocalDate date =
                    LocalDate.parse(dateField.getText().trim());

            StringBuilder message = new StringBuilder();

            // Recommend next available slot for the same doctor
            Optional<TimeSlot> nextSlot =
                    recommendationService.nextAvailableSlot(
                            selectedDoctor.getId(),
                            date
                    );

            message.append("Next available slot for ")
                    .append(selectedDoctor.getName())
                    .append(":\n");

            if (nextSlot.isPresent()) {
                message.append(nextSlot.get()).append("\n\n");
            } else {
                message.append("No slots found in the next 14 days.\n\n");
            }

            // Recommend alternative doctors
            List<Doctor> alternatives =
                    recommendationService.alternativeDoctors(
                            selectedDoctor.getSpecialty(),
                            selectedDoctor.getId(),
                            date
                    );

            message.append("Alternative doctors:\n");

            if (alternatives.isEmpty()) {
                message.append("No alternative doctors available.");
            } else {
                for (Doctor doctor : alternatives) {
                    message.append("- ")
                            .append(doctor.getName())
                            .append(" (")
                            .append(doctor.getSpecialty())
                            .append(")\n");
                }
            }

            JOptionPane.showMessageDialog(
                    this,
                    message.toString(),
                    "Appointment Recommendations",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } catch (Exception e) {

            JOptionPane.showMessageDialog(
                    this,
                    "Could not load recommendations: " + e.getMessage()
            );
        }
    }

    // Main method
    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {
            AppointmentBookingFrame frame =
                    new AppointmentBookingFrame();

            frame.setVisible(true);
        });
    }
}

