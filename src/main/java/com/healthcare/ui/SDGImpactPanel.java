

package com.healthcare.ui;

import com.healthcare.service.ReportService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class SDGImpactPanel extends JPanel {

    private final ReportService reportService = new ReportService();

    private final JLabel patientsValue = new JLabel("Loading...", SwingConstants.CENTER);
    private final JLabel waitingValue = new JLabel("Loading...", SwingConstants.CENTER);
    private final JLabel cancellationValue = new JLabel("Loading...", SwingConstants.CENTER);
    private final JLabel priorityValue = new JLabel("Loading...", SwingConstants.CENTER);

    public SDGImpactPanel() {

        setLayout(new BorderLayout(15, 15));
        setBorder(new EmptyBorder(20, 20, 20, 20));

        JLabel heading = new JLabel(
                "SDG Healthcare Impact Dashboard",
                SwingConstants.CENTER
        );

        heading.setFont(new Font("Arial", Font.BOLD, 22));

        add(heading, BorderLayout.NORTH);

        JPanel cardsPanel = new JPanel(new GridLayout(2, 2, 20, 20));

        cardsPanel.add(createCard(
                "Patients Served",
                patientsValue,
                "SDG 3: Good Health and Well-being"
        ));

        cardsPanel.add(createCard(
                "Average Waiting Days",
                waitingValue,
                "Efficient Healthcare"
        ));

        cardsPanel.add(createCard(
                "Cancellation Rate",
                cancellationValue,
                "Service Reliability"
        ));

        cardsPanel.add(createCard(
                "Priority Appointments",
                priorityValue,
                "SDG 10: Reduced Inequalities"
        ));

        add(cardsPanel, BorderLayout.CENTER);

        loadMetrics();
    }

    private JPanel createCard(
            String title,
            JLabel valueLabel,
            String caption) {

        JPanel card = new JPanel(new GridLayout(3, 1, 5, 5));

        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY),
                new EmptyBorder(15, 15, 15, 15)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 17));

        valueLabel.setFont(new Font("Arial", Font.BOLD, 26));
        valueLabel.setForeground(new Color(30, 120, 90));

        JLabel captionLabel = new JLabel(caption, SwingConstants.CENTER);
        captionLabel.setFont(new Font("Arial", Font.ITALIC, 12));

        card.add(titleLabel);
        card.add(valueLabel);
        card.add(captionLabel);

        return card;
    }

    private void loadMetrics() {

        SwingWorker<String[], Void> worker = new SwingWorker<>() {

            @Override
            protected String[] doInBackground() throws Exception {

                long patients = reportService.patientsServed();

                double waitingDays =
                        reportService.averageWaitingDays();

                double cancellationRate =
                        reportService.cancellationRate();

                long priority =
                        reportService.priorityAppointments();

                return new String[] {
                        String.valueOf(patients),
                        String.format("%.2f days", waitingDays),
                        String.format("%.2f%%", cancellationRate),
                        String.valueOf(priority)
                };
            }

            @Override
            protected void done() {

                try {
                    String[] values = get();

                    patientsValue.setText(values[0]);
                    waitingValue.setText(values[1]);
                    cancellationValue.setText(values[2]);
                    priorityValue.setText(values[3]);

                } catch (Exception e) {

                    patientsValue.setText("Unavailable");
                    waitingValue.setText("Unavailable");
                    cancellationValue.setText("Unavailable");
                    priorityValue.setText("Unavailable");

                    JOptionPane.showMessageDialog(
                            SDGImpactPanel.this,
                            "Unable to load SDG metrics:\n" + e.getMessage(),
                            "SDG Dashboard Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                }
            }
        };

        worker.execute();
    }
}


