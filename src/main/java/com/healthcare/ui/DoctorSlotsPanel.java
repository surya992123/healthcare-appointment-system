package com.healthcare.ui;

import com.healthcare.dao.DoctorDAO;
import com.healthcare.dao.SlotDAO;
import com.healthcare.model.Doctor;
import com.healthcare.model.TimeSlot;
import com.healthcare.service.SchedulerService;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class DoctorSlotsPanel extends JPanel {

    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final SlotDAO slotDAO = new SlotDAO();
    private final SchedulerService schedulerService = new SchedulerService();

    private final JComboBox<Doctor> doctorCombo = new JComboBox<>();

    private final JTextField dateField =
            new JTextField(LocalDate.now().toString(), 12);

    private final JTextField startField =
            new JTextField("09:00", 8);

    private final JTextField endField =
            new JTextField("17:00", 8);

    private final JTextField durationField =
            new JTextField("30", 5);

    private final DefaultTableModel tableModel =
            new DefaultTableModel(
                    new String[]{"Slot ID", "Date", "Start Time",
                            "End Time", "Status"}, 0) {

                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable slotTable = new JTable(tableModel);

    public DoctorSlotsPanel() {
        setLayout(new BorderLayout(10, 10));
        setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        add(createInputPanel(), BorderLayout.NORTH);
        add(new JScrollPane(slotTable), BorderLayout.CENTER);

        loadDoctors();
    }

    private JPanel createInputPanel() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder(
                "Generate Doctor Time Slots"));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        addField(panel, gbc, "Select Doctor:", doctorCombo, row++);
        addField(panel, gbc, "Date (yyyy-MM-dd):", dateField, row++);
        addField(panel, gbc, "Start Time (HH:mm):", startField, row++);
        addField(panel, gbc, "End Time (HH:mm):", endField, row++);
        addField(panel, gbc, "Slot Duration (minutes):",
                durationField, row++);

        JButton generateButton = new JButton("Generate Slots");
        JButton refreshButton = new JButton("Refresh Slots");

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        buttonPanel.add(generateButton);
        buttonPanel.add(refreshButton);

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        generateButton.addActionListener(e -> generateSlots());
        refreshButton.addActionListener(e -> loadSlots());

        doctorCombo.addActionListener(e -> loadSlots());

        return panel;
    }

    private void addField(JPanel panel, GridBagConstraints gbc,
                          String label, Component field, int row) {

        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy = row;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void loadDoctors() {

        doctorCombo.setEnabled(false);

        SwingWorker<List<Doctor>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<Doctor> doInBackground()
                            throws Exception {
                        return doctorDAO.findAll();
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

                            if (doctors.isEmpty()) {
                                JOptionPane.showMessageDialog(
                                        DoctorSlotsPanel.this,
                                        "No doctors found. Please add a doctor first."
                                );
                            }

                        } catch (Exception ex) {
                            showError(ex);
                            doctorCombo.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void generateSlots() {

        Doctor selectedDoctor =
                (Doctor) doctorCombo.getSelectedItem();

        if (selectedDoctor == null) {
            JOptionPane.showMessageDialog(
                    this, "Please select a doctor.");
            return;
        }

        try {
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            LocalTime start = LocalTime.parse(startField.getText().trim());
            LocalTime end = LocalTime.parse(endField.getText().trim());
            int minutes = Integer.parseInt(durationField.getText().trim());

            int confirmation = JOptionPane.showConfirmDialog(
                    this,
                    "Generate slots for " + selectedDoctor.getName()
                            + " on " + date + "?",
                    "Confirm Slot Generation",
                    JOptionPane.YES_NO_OPTION
            );

            if (confirmation != JOptionPane.YES_OPTION) {
                return;
            }

            setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

            SwingWorker<Integer, Void> worker =
                    new SwingWorker<>() {

                        @Override
                        protected Integer doInBackground()
                                throws Exception {

                            return schedulerService.generateSlots(
                                    selectedDoctor.getId(),
                                    date,
                                    start,
                                    end,
                                    minutes
                            );
                        }

                        @Override
                        protected void done() {
                            setCursor(Cursor.getDefaultCursor());

                            try {
                                int created = get();

                                JOptionPane.showMessageDialog(
                                        DoctorSlotsPanel.this,
                                        created + " slot(s) generated successfully."
                                );

                                loadSlots();

                            } catch (Exception ex) {
                                showError(ex);
                            }
                        }
                    };

            worker.execute();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Invalid input. Please check:\n"
                            + "Date: yyyy-MM-dd\n"
                            + "Time: HH:mm\n"
                            + "Duration: positive number of minutes\n\n"
                            + ex.getMessage(),
                    "Input Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadSlots() {

        Doctor selectedDoctor =
                (Doctor) doctorCombo.getSelectedItem();

        if (selectedDoctor == null) {
            tableModel.setRowCount(0);
            return;
        }

        SwingWorker<List<TimeSlot>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<TimeSlot> doInBackground()
                            throws Exception {
                        return slotDAO.findByDoctor(selectedDoctor.getId());
                    }

                    @Override
                    protected void done() {
                        try {
                            List<TimeSlot> slots = get();

                            tableModel.setRowCount(0);

                            for (TimeSlot slot : slots) {
                                tableModel.addRow(new Object[]{
                                        slot.getId(),
                                        slot.getDate(),
                                        slot.getStart(),
                                        slot.getEnd(),
                                        slot.isBooked() ? "Booked" : "Available"
                                });
                            }

                        } catch (Exception ex) {
                            showError(ex);
                        }
                    }
                };

        worker.execute();
    }

    private void showError(Exception ex) {

        Throwable cause = ex;

        if (ex instanceof ExecutionException && ex.getCause() != null) {
            cause = ex.getCause();
        }

        JOptionPane.showMessageDialog(
                this,
                cause.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE
        );
    }
}
