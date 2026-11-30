
package com.healthcare.ui;
import java.awt.event.KeyEvent;

import javax.swing.*;
import java.awt.*;

public class MainFrame extends JFrame {

    private final String role;
    private final Integer refId;

    private final JTabbedPane tabbedPane = new JTabbedPane();

    public MainFrame(String role, Integer refId) {

        this.role = role;
        this.refId = refId;

        setTitle("Healthcare Management System - " + role);

        setSize(900, 600);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        setLocationRelativeTo(null);

        createUI();
    }

    // Create tabs according to user role
    private void createUI() {

        JPanel header = new JPanel(new FlowLayout(FlowLayout.LEFT));

        header.add(new JLabel(
                "Welcome! Role: " + role + " | User ID: " + refId
        ));

        add(header, BorderLayout.NORTH);

        // ADMIN tabs
        if ("ADMIN".equals(role)) {

            tabbedPane.addTab(
                    "Patients and Doctors",
                    new PatientsDoctorsPanel()
            );

            tabbedPane.addTab("Doctor Slots",
                    new DoctorSlotsPanel());

            tabbedPane.addTab(
                    "Reports",
                    new ReportsPanel()
            );
            tabbedPane.addTab(
                    "SDG Impact",
                    new SDGImpactPanel()
            );
        }

        // PATIENT tabs
     else if ("PATIENT".equals(role)) {

        tabbedPane.addTab(
                "Book Appointment",
                new BookingPanel(refId)
        );

        tabbedPane.addTab(
                "My Appointments",
                new MyAppointmentsPanel(refId)
        );
    }


        // DOCTOR tabs
     else if ("DOCTOR".equals(role)) {
        tabbedPane.addTab("Doctor View", new DoctorViewPanel(refId));
    }

        else {

            JOptionPane.showMessageDialog(
                    this,
                    "Unknown user role: " + role
            );
        }
        // Configure keyboard shortcuts for tabs
        if ("ADMIN".equals(role)) {

            tabbedPane.setMnemonicAt(0, KeyEvent.VK_P);
            tabbedPane.setMnemonicAt(1, KeyEvent.VK_D);
            tabbedPane.setMnemonicAt(2, KeyEvent.VK_R);
            tabbedPane.setMnemonicAt(3, KeyEvent.VK_S);

        } else if ("PATIENT".equals(role)) {

            tabbedPane.setMnemonicAt(0, KeyEvent.VK_B);
            tabbedPane.setMnemonicAt(1, KeyEvent.VK_M);

        } else if ("DOCTOR".equals(role)) {

            tabbedPane.setMnemonicAt(0, KeyEvent.VK_V);
        }
        add(tabbedPane, BorderLayout.CENTER);
    }

    // Temporary panels until we implement each feature
    private JPanel createPlaceholder(String message) {

        JPanel panel = new JPanel(new GridBagLayout());

        JLabel label = new JLabel(message);

        label.setFont(new Font("Arial", Font.BOLD, 20));

        panel.add(label);

        return panel;
    }
}

