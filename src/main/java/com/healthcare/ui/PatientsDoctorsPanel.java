
package com.healthcare.ui;

import com.healthcare.dao.PatientDAO;
import com.healthcare.dao.DoctorDAO;
import com.healthcare.model.*;
import com.healthcare.exception.InvalidInputException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

public class PatientsDoctorsPanel extends JPanel {

    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    private final DefaultTableModel patientModel =
            new DefaultTableModel(
                    new String[]{"ID", "Name", "Age", "Gender",
                            "Phone", "Email", "Priority"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final DefaultTableModel doctorModel =
            new DefaultTableModel(
                    new String[]{"ID", "Name", "Specialty",
                            "Phone", "Email", "Experience", "Fee"}, 0) {
                @Override
                public boolean isCellEditable(int row, int column) {
                    return false;
                }
            };

    private final JTable patientTable = new JTable(patientModel);
    private final JTable doctorTable = new JTable(doctorModel);

    // Patient fields
    private JTextField patientNameField;
    private JTextField ageField;
    private JTextField patientPhoneField;
    private JTextField patientEmailField;

    private JComboBox<String> genderCombo;
    private JComboBox<PriorityType> priorityCombo;

    private JButton addPatientButton;

    // Doctor fields
    private JTextField doctorNameField;
    private JTextField doctorPhoneField;
    private JTextField doctorEmailField;
    private JTextField experienceField;
    private JTextField feeField;

    private JComboBox<Specialty> specialtyCombo;

    private JButton addDoctorButton;

    public PatientsDoctorsPanel() {

        setLayout(new BorderLayout());

        JTabbedPane tabs = new JTabbedPane();

        tabs.addTab("Patients", createPatientPanel());
        tabs.addTab("Doctors", createDoctorPanel());

        add(tabs, BorderLayout.CENTER);

        refreshPatients();
        refreshDoctors();
    }

    // ================= PATIENT PANEL =================

    private JPanel createPatientPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        patientNameField = new JTextField();
        ageField = new JTextField();
        genderCombo = new JComboBox<>(
                new String[]{"Male", "Female", "Other"});

        patientPhoneField = new JTextField();
        patientEmailField = new JTextField();

        priorityCombo = new JComboBox<>(PriorityType.values());

        addField(form, "Name:", patientNameField);
        addField(form, "Age:", ageField);
        addField(form, "Gender:", genderCombo);
        addField(form, "Phone:", patientPhoneField);
        addField(form, "Email:", patientEmailField);
        addField(form, "Priority:", priorityCombo);

        addPatientButton = new JButton("Add Patient");

        form.add(new JLabel(""));
        form.add(addPatientButton);

        panel.add(form, BorderLayout.NORTH);

        patientTable.setRowHeight(25);

        panel.add(new JScrollPane(patientTable), BorderLayout.CENTER);

        addPatientButton.addActionListener(e -> addPatient());

        return panel;
    }

    private void addPatient() {

        String name = patientNameField.getText().trim();
        String ageText = ageField.getText().trim();
        String gender = (String) genderCombo.getSelectedItem();
        String phone = patientPhoneField.getText().trim();
        String email = patientEmailField.getText().trim();

        PriorityType priority =
                (PriorityType) priorityCombo.getSelectedItem();

        int age;

        try {
            age = Integer.parseInt(ageText);

            // Validate input before database operation
            com.healthcare.util.ValidationUtil.validateName(name);
            com.healthcare.util.ValidationUtil.validateAge(age);
            com.healthcare.util.ValidationUtil.validatePhone(phone);
            com.healthcare.util.ValidationUtil.validateEmail(email);

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Please enter a valid age.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;

        } catch (InvalidInputException ex) {

            JOptionPane.showMessageDialog(
                    this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Patient patient;

        if (priority == PriorityType.SENIOR) {

            patient = new SeniorPatient(
                    0, name, age, gender, phone, email);

        } else if (priority == PriorityType.EMERGENCY) {

            patient = new EmergencyPatient(
                    0, name, age, gender, phone, email);

        } else {

            patient = new Patient(
                    0, name, age, gender, phone, email);
        }

        addPatientButton.setEnabled(false);

        new SwingWorker<Integer, Void>() {

            @Override
            protected Integer doInBackground() throws Exception {
                return patientDAO.add(patient);
            }

            @Override
            protected void done() {

                addPatientButton.setEnabled(true);

                try {
                    int id = get();

                    JOptionPane.showMessageDialog(
                            PatientsDoctorsPanel.this,
                            "Patient added successfully! ID: " + id);

                    clearPatientFields();
                    refreshPatients();

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    // ================= DOCTOR PANEL =================

    private JPanel createDoctorPanel() {

        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel form = new JPanel(new GridLayout(0, 2, 10, 10));

        doctorNameField = new JTextField();
        specialtyCombo = new JComboBox<>(Specialty.values());

        doctorPhoneField = new JTextField();
        doctorEmailField = new JTextField();

        experienceField = new JTextField();
        feeField = new JTextField();

        addField(form, "Name:", doctorNameField);
        addField(form, "Specialty:", specialtyCombo);
        addField(form, "Phone:", doctorPhoneField);
        addField(form, "Email:", doctorEmailField);
        addField(form, "Experience (years):", experienceField);
        addField(form, "Consultation Fee:", feeField);

        addDoctorButton = new JButton("Add Doctor");

        form.add(new JLabel(""));
        form.add(addDoctorButton);

        panel.add(form, BorderLayout.NORTH);

        doctorTable.setRowHeight(25);

        panel.add(new JScrollPane(doctorTable), BorderLayout.CENTER);

        addDoctorButton.addActionListener(e -> addDoctor());

        return panel;
    }

    private void addDoctor() {

        String name = doctorNameField.getText().trim();
        String phone = doctorPhoneField.getText().trim();
        String email = doctorEmailField.getText().trim();

        Specialty specialty =
                (Specialty) specialtyCombo.getSelectedItem();

        int experience;
        double fee;

        try {

            experience = Integer.parseInt(
                    experienceField.getText().trim());

            fee = Double.parseDouble(
                    feeField.getText().trim());

            com.healthcare.util.ValidationUtil.validateName(name);
            com.healthcare.util.ValidationUtil.validatePhone(phone);
            com.healthcare.util.ValidationUtil.validateEmail(email);

            if (experience < 0 || fee < 0) {
                throw new IllegalArgumentException(
                        "Experience and fee cannot be negative.");
            }

        } catch (NumberFormatException ex) {

            JOptionPane.showMessageDialog(
                    this, "Enter valid experience and fee.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;

        } catch (InvalidInputException | IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this, ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        Doctor doctor = new Doctor(
                0, name, specialty, phone, email, experience, fee);

        addDoctorButton.setEnabled(false);

        new SwingWorker<Integer, Void>() {

            @Override
            protected Integer doInBackground() throws Exception {
                return doctorDAO.add(doctor);
            }

            @Override
            protected void done() {

                addDoctorButton.setEnabled(true);

                try {

                    int id = get();

                    JOptionPane.showMessageDialog(
                            PatientsDoctorsPanel.this,
                            "Doctor added successfully! ID: " + id);

                    clearDoctorFields();
                    refreshDoctors();

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    // ================= REFRESH PATIENT TABLE =================

    private void refreshPatients() {

        new SwingWorker<List<Patient>, Void>() {

            @Override
            protected List<Patient> doInBackground() throws Exception {
                return patientDAO.findAll();
            }

            @Override
            protected void done() {

                try {

                    List<Patient> patients = get();

                    patientModel.setRowCount(0);

                    for (Patient p : patients) {

                        patientModel.addRow(new Object[]{
                                p.getId(),
                                p.getName(),
                                p.getAge(),
                                p.getGender(),
                                p.getPhone(),
                                p.getEmail(),
                                p.getPriorityType()
                        });
                    }

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    // ================= REFRESH DOCTOR TABLE =================

    private void refreshDoctors() {

        new SwingWorker<List<Doctor>, Void>() {

            @Override
            protected List<Doctor> doInBackground() throws Exception {
                return doctorDAO.findAll();
            }

            @Override
            protected void done() {

                try {

                    List<Doctor> doctors = get();

                    doctorModel.setRowCount(0);

                    for (Doctor d : doctors) {

                        doctorModel.addRow(new Object[]{
                                d.getId(),
                                d.getName(),
                                d.getSpecialty(),
                                d.getPhone(),
                                d.getEmail(),
                                d.getExperienceYears(),
                                d.getFee()
                        });
                    }

                } catch (Exception ex) {
                    showError(ex);
                }
            }

        }.execute();
    }

    // ================= HELPER METHODS =================

    private void addField(
            JPanel panel, String label, JComponent component) {

        panel.add(new JLabel(label));
        panel.add(component);
    }

    private void clearPatientFields() {

        patientNameField.setText("");
        ageField.setText("");
        patientPhoneField.setText("");
        patientEmailField.setText("");

        genderCombo.setSelectedIndex(0);
        priorityCombo.setSelectedItem(PriorityType.NORMAL);
    }

    private void clearDoctorFields() {

        doctorNameField.setText("");
        doctorPhoneField.setText("");
        doctorEmailField.setText("");
        experienceField.setText("");
        feeField.setText("");

        specialtyCombo.setSelectedIndex(0);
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

