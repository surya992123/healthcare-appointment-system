
package com.healthcare.ui;

import com.healthcare.service.AuthService;

import javax.swing.*;
import java.awt.*;

public class    PatientRegistrationFrame extends JFrame {

    private final JTextField nameField = new JTextField(20);
    private final JTextField ageField = new JTextField(20);
    private final JComboBox<String> genderBox =
            new JComboBox<>(new String[]{"Select", "Male", "Female", "Other"});
    private final JTextField phoneField = new JTextField(20);
    private final JTextField emailField = new JTextField(20);
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);
    private final JPasswordField confirmPasswordField =
            new JPasswordField(20);

    private final AuthService authService = new AuthService();

    public PatientRegistrationFrame() {

        setTitle("Patient Registration");
        setSize(450, 550);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);

        createUI();
    }

    private void createUI() {

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createEmptyBorder(20, 25, 20, 25));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(7, 5, 7, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        JLabel heading = new JLabel("Patient Registration");
        heading.setFont(new Font("Arial", Font.BOLD, 22));

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        panel.add(heading, gbc);

        gbc.gridwidth = 1;
        gbc.anchor = GridBagConstraints.WEST;

        addField(panel, gbc, "Full Name:", nameField, 1);
        addField(panel, gbc, "Age:", ageField, 2);
        addField(panel, gbc, "Gender:", genderBox, 3);
        addField(panel, gbc, "Phone:", phoneField, 4);
        addField(panel, gbc, "Email:", emailField, 5);
        addField(panel, gbc, "Username:", usernameField, 6);
        addField(panel, gbc, "Password:", passwordField, 7);
        addField(panel, gbc, "Confirm Password:",
                confirmPasswordField, 8);

        JButton registerButton = new JButton("Register");
        JButton cancelButton = new JButton("Cancel");

        JPanel buttonPanel = new JPanel();
        buttonPanel.add(registerButton);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 9;
        gbc.gridwidth = 2;
        panel.add(buttonPanel, gbc);

        registerButton.addActionListener(e -> registerPatient());
        cancelButton.addActionListener(e -> dispose());

        add(panel);
    }

    private void addField(
            JPanel panel,
            GridBagConstraints gbc,
            String label,
            JComponent field,
            int row
    ) {

        gbc.gridy = row;
        gbc.gridx = 0;
        gbc.gridwidth = 1;
        panel.add(new JLabel(label), gbc);

        gbc.gridx = 1;
        panel.add(field, gbc);
    }

    private void registerPatient() {

        String name = nameField.getText().trim();
        String ageText = ageField.getText().trim();

        String gender = genderBox.getSelectedIndex() == 0
                ? null
                : (String) genderBox.getSelectedItem();

        String phone = phoneField.getText().trim();
        String email = emailField.getText().trim();
        String username = usernameField.getText().trim();

        String password = new String(passwordField.getPassword());
        String confirmPassword =
                new String(confirmPasswordField.getPassword());

        if (name.isEmpty() || ageText.isEmpty()
                || phone.isEmpty() || username.isEmpty()
                || password.isEmpty() || confirmPassword.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please fill in all required fields.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Passwords do not match.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        int age;

        try {
            age = Integer.parseInt(ageText);
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Please enter a valid age.",
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        try {
            authService.registerPatient(
                    name,
                    age,
                    gender,
                    phone,
                    email,
                    username,
                    password
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Registration successful! You can now log in.",
                    "Success",
                    JOptionPane.INFORMATION_MESSAGE
            );

            dispose();

        } catch (IllegalArgumentException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    ex.getMessage(),
                    "Validation Error",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (java.sql.SQLIntegrityConstraintViolationException ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "This username is already taken. Please choose another.",
                    "Duplicate Username",
                    JOptionPane.WARNING_MESSAGE
            );

        } catch (Exception ex) {

            JOptionPane.showMessageDialog(
                    this,
                    "Registration failed: " + ex.getMessage(),
                    "Database Error",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}
