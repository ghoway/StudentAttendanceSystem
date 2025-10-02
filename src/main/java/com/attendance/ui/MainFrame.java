package com.attendance.ui;

import com.attendance.dao.AttendanceDAO;
import com.attendance.dao.StudentDAO;
import com.attendance.model.User;
import com.attendance.util.DateTimeUtil;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.util.Map;

public class MainFrame extends JFrame implements ActionListener {

    private User currentUser;
    private JLabel welcomeLabel;
    private JLabel dateTimeLabel;
    private JLabel totalStudentsLabel;
    private JLabel todayPresentLabel;
    private JLabel todayLateLabel;
    private JLabel todayAbsentLabel;

    // Menu buttons
    private JButton dashboardButton;
    private JButton studentsButton;
    private JButton attendanceButton;
    private JButton settingsButton;
    private JButton logoutButton;

    // Content panel
    private JPanel contentPanel;
    private CardLayout cardLayout;

    // Panels for different sections
    private DashboardPanel dashboardPanel;
    private StudentPanel studentPanel;
    private AttendancePanel attendancePanel;
    private SettingsPanel settingsPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        initComponents();
        setupFrame();
        loadDashboardData();

        // Start timer for date/time updates
        Timer timer = new Timer(1000, e -> updateDateTime());
        timer.start();
    }

    private void initComponents() {
        setTitle("Student Attendance System - " + currentUser.getUsername());
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout());

        // Create menu panel
        createMenuPanel();

        // Create content panel with CardLayout
        cardLayout = new CardLayout();
        contentPanel = new JPanel(cardLayout);

        // Create panels for different sections
        dashboardPanel = new DashboardPanel();
        studentPanel = new StudentPanel();
        attendancePanel = new AttendancePanel();
        settingsPanel = new SettingsPanel();

        // Add panels to content panel
        contentPanel.add(dashboardPanel, "DASHBOARD");
        contentPanel.add(studentPanel, "STUDENTS");
        contentPanel.add(attendancePanel, "ATTENDANCE");
        contentPanel.add(settingsPanel, "SETTINGS");

        add(contentPanel, BorderLayout.CENTER);

        // Show dashboard by default
        cardLayout.show(contentPanel, "DASHBOARD");
        dashboardButton.setBackground(Color.LIGHT_GRAY);
    }

    private void createMenuPanel() {
        JPanel menuPanel = new JPanel(new GridBagLayout());
        menuPanel.setBackground(new Color(52, 73, 94));
        menuPanel.setPreferredSize(new Dimension(200, 0));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 10, 5, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        // Welcome label
        welcomeLabel = new JLabel("Welcome, " + currentUser.getUsername());
        welcomeLabel.setForeground(Color.WHITE);
        welcomeLabel.setFont(new Font("Arial", Font.BOLD, 14));
        welcomeLabel.setHorizontalAlignment(SwingConstants.CENTER);

        gbc.gridx = 0; gbc.gridy = 0;
        menuPanel.add(welcomeLabel, gbc);

        // Date/Time label
        dateTimeLabel = new JLabel();
        dateTimeLabel.setForeground(Color.WHITE);
        dateTimeLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        dateTimeLabel.setHorizontalAlignment(SwingConstants.CENTER);
        updateDateTime();

        gbc.gridy = 1;
        menuPanel.add(dateTimeLabel, gbc);

        // Separator
        gbc.gridy = 2;
        gbc.insets = new Insets(15, 10, 15, 10);
        menuPanel.add(new JSeparator(), gbc);

        // Menu buttons
        gbc.insets = new Insets(5, 10, 5, 10);

        dashboardButton = createMenuButton("Dashboard");
        gbc.gridy = 3;
        menuPanel.add(dashboardButton, gbc);

        studentsButton = createMenuButton("Students");
        gbc.gridy = 4;
        menuPanel.add(studentsButton, gbc);

        attendanceButton = createMenuButton("Attendance");
        gbc.gridy = 5;
        menuPanel.add(attendanceButton, gbc);

        settingsButton = createMenuButton("Settings");
        gbc.gridy = 6;
        menuPanel.add(settingsButton, gbc);

        // Spacer
        gbc.gridy = 7;
        gbc.weighty = 1.0;
        menuPanel.add(new JLabel(), gbc);

        // Logout button
        logoutButton = createMenuButton("Logout");
        logoutButton.setBackground(new Color(231, 76, 60));
        gbc.gridy = 8;
        gbc.weighty = 0;
        menuPanel.add(logoutButton, gbc);

        add(menuPanel, BorderLayout.WEST);
    }

    private JButton createMenuButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.PLAIN, 14));
        button.setBackground(new Color(52, 73, 94));
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(180, 40));
        button.addActionListener(this);

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(Color.LIGHT_GRAY)) {
                    button.setBackground(new Color(69, 90, 120));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(Color.LIGHT_GRAY)) {
                    if (button == logoutButton) {
                        button.setBackground(new Color(231, 76, 60));
                    } else {
                        button.setBackground(new Color(52, 73, 94));
                    }
                }
            }
        });

        return button;
    }

    private void setupFrame() {
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLocationRelativeTo(null);
        setMinimumSize(new Dimension(1024, 768));
    }

    private void updateDateTime() {
        String currentDateTime = DateTimeUtil.getCurrentDateTime();
        dateTimeLabel.setText(currentDateTime);
    }

    private void loadDashboardData() {
        SwingUtilities.invokeLater(() -> {
            try {
                StudentDAO studentDAO = new StudentDAO();
                AttendanceDAO attendanceDAO = new AttendanceDAO();

                // Get total students
                int totalStudents = studentDAO.getAllStudents().size();

                // Get today's attendance statistics
                LocalDate today = LocalDate.now();
                Map<String, Integer> stats = attendanceDAO.getAttendanceStatistics(today, today);

                int presentCount = stats.getOrDefault("present", 0);
                int lateCount = stats.getOrDefault("late", 0);
                int totalAttended = presentCount + lateCount;
                int absentCount = totalStudents - totalAttended;

                // Update dashboard panel
                dashboardPanel.updateStatistics(totalStudents, presentCount, lateCount, absentCount);

            } catch (Exception e) {
                e.printStackTrace();
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        // Reset all button backgrounds
        resetMenuButtonColors();

        if (e.getSource() == dashboardButton) {
            cardLayout.show(contentPanel, "DASHBOARD");
            dashboardButton.setBackground(Color.LIGHT_GRAY);
            loadDashboardData();
        } else if (e.getSource() == studentsButton) {
            cardLayout.show(contentPanel, "STUDENTS");
            studentsButton.setBackground(Color.LIGHT_GRAY);
            studentPanel.refreshData();
        } else if (e.getSource() == attendanceButton) {
            cardLayout.show(contentPanel, "ATTENDANCE");
            attendanceButton.setBackground(Color.LIGHT_GRAY);
            attendancePanel.refreshData();
        } else if (e.getSource() == settingsButton) {
            cardLayout.show(contentPanel, "SETTINGS");
            settingsButton.setBackground(Color.LIGHT_GRAY);
            settingsPanel.refreshData();
        } else if (e.getSource() == logoutButton) {
            int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?",
                "Confirm Logout",
                JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                this.dispose();
                SwingUtilities.invokeLater(() -> {
                    new LoginFrame().setVisible(true);
                });
            }
        }
    }

    private void resetMenuButtonColors() {
        dashboardButton.setBackground(new Color(52, 73, 94));
        studentsButton.setBackground(new Color(52, 73, 94));
        attendanceButton.setBackground(new Color(52, 73, 94));
        settingsButton.setBackground(new Color(52, 73, 94));
    }
}