
package com.healthcare.ui;

import com.healthcare.service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.util.concurrent.ExecutionException;

public class LoginFrame extends JFrame {

    private final JTextField usernameField = new JTextField(20);

    private final JPasswordField passwordField =
            new JPasswordField(20);

    private final JButton loginButton =
            new JButton("Login");
    private final JButton registerButton =
            new JButton("Register");
    private final AuthService authService =
            new AuthService();

    public LoginFrame() {

        setTitle("Healthcare Management System - Login");

        setSize(400, 280);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        createUI();
    }

    // Create login screen
    private void createUI() {

        JPanel panel = new JPanel(new GridLayout(4, 2, 10, 15));

        panel.setBorder(
                BorderFactory.createEmptyBorder(25, 25, 25, 25)
        );

        panel.add(new JLabel("Username:"));
        panel.add(usernameField);

        panel.add(new JLabel("Password:"));
        panel.add(passwordField);

        panel.add(new JLabel(""));
        panel.add(loginButton);
        panel.add(new JLabel("New patient?"));
        panel.add(registerButton);

        add(panel);

        loginButton.addActionListener(e -> login());
        registerButton.addActionListener(e -> {
            PatientRegistrationFrame registrationFrame =
                    new PatientRegistrationFrame();

            registrationFrame.setVisible(true);
        });
    }

    // Authenticate user in background
    private void login() {

        String username = usernameField.getText().trim();

        String password =
                new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {

            JOptionPane.showMessageDialog(
                    this,
                    "Please enter username and password."
            );

            return;
        }

        loginButton.setEnabled(false);

        new SwingWorker<AuthService.AuthResult, Void>() {

            @Override
            protected AuthService.AuthResult doInBackground()
                    throws Exception {

                // Database operation runs outside EDT
                return authService.login(username, password);
            }

            @Override
            protected void done() {

                loginButton.setEnabled(true);

                passwordField.setText("");

                try {

                    AuthService.AuthResult result = get();

                    if (result == null) {

                        JOptionPane.showMessageDialog(
                                LoginFrame.this,
                                "Invalid username or password.",
                                "Login Failed",
                                JOptionPane.ERROR_MESSAGE
                        );

                        return;
                    }

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Login successful! Welcome " + result.getRole()
                    );

                    // Open main application window
                    MainFrame mainFrame = new MainFrame(
                            result.getRole(),
                            result.getRefId()
                    );

                    mainFrame.setVisible(true);

                    // Close login window
                    dispose();

                } catch (InterruptedException ex) {

                    Thread.currentThread().interrupt();

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Login interrupted."
                    );

                } catch (ExecutionException ex) {

                    Throwable cause = ex.getCause();

                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Login error: " + cause.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }

        }.execute();
    }

    // Main method

    /**
     * Starts the Healthcare Management System.
     *
     * @param args command-line arguments
     */
    public static void main(String[] args) {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );
        } catch (Exception e) {
            System.err.println(
                    "Unable to apply system Look and Feel: "
                            + e.getMessage()
            );
        }

        SwingUtilities.invokeLater(
                () -> new LoginFrame().setVisible(true)
        );
    }

}

