package com.attendance.ui;

import javax.swing.*;
import java.awt.*;

public class DashboardPanel extends JPanel {

    private JLabel totalStudentsLabel;
    private JLabel presentCountLabel;
    private JLabel lateCountLabel;
    private JLabel absentCountLabel;

    public DashboardPanel() {
        initComponents();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("DASHBOARD");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 30, 0));

        add(titleLabel, BorderLayout.NORTH);

        // Statistics panel
        JPanel statsPanel = createStatsPanel();
        add(statsPanel, BorderLayout.CENTER);
    }

    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(2, 2, 20, 20));
        panel.setBorder(BorderFactory.createEmptyBorder(50, 50, 50, 50));
        panel.setBackground(Color.WHITE);

        // Total Students Card
        JPanel totalStudentsCard = createStatCard("Total Students", "0", new Color(52, 152, 219));
        totalStudentsLabel = (JLabel) ((JPanel) totalStudentsCard.getComponent(1)).getComponent(0);
        panel.add(totalStudentsCard);

        // Present Today Card
        JPanel presentCard = createStatCard("Present Today", "0", new Color(46, 204, 113));
        presentCountLabel = (JLabel) ((JPanel) presentCard.getComponent(1)).getComponent(0);
        panel.add(presentCard);

        // Late Today Card
        JPanel lateCard = createStatCard("Late Today", "0", new Color(230, 126, 34));
        lateCountLabel = (JLabel) ((JPanel) lateCard.getComponent(1)).getComponent(0);
        panel.add(lateCard);

        // Absent Today Card
        JPanel absentCard = createStatCard("Absent Today", "0", new Color(231, 76, 60));
        absentCountLabel = (JLabel) ((JPanel) absentCard.getComponent(1)).getComponent(0);
        panel.add(absentCard);

        return panel;
    }

    private JPanel createStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createRaisedBevelBorder());
        card.setPreferredSize(new Dimension(250, 150));

        // Title
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));

        // Value
        JPanel valuePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        valuePanel.setBackground(color);

        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 36));
        valueLabel.setForeground(Color.WHITE);
        valueLabel.setHorizontalAlignment(SwingConstants.CENTER);

        valuePanel.add(valueLabel);

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valuePanel, BorderLayout.CENTER);

        return card;
    }

    public void updateStatistics(int totalStudents, int presentCount, int lateCount, int absentCount) {
        SwingUtilities.invokeLater(() -> {
            totalStudentsLabel.setText(String.valueOf(totalStudents));
            presentCountLabel.setText(String.valueOf(presentCount));
            lateCountLabel.setText(String.valueOf(lateCount));
            absentCountLabel.setText(String.valueOf(absentCount));
        });
    }
}