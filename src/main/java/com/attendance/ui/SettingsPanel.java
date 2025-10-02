package com.attendance.ui;

import com.attendance.dao.AttendanceSettingDAO;
import com.attendance.model.AttendanceSetting;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class SettingsPanel extends JPanel implements ActionListener {

    private AttendanceSettingDAO settingDAO;
    private JTable settingsTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;

    public SettingsPanel() {
        settingDAO = new AttendanceSettingDAO();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("ATTENDANCE SETTINGS");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        add(titleLabel, BorderLayout.NORTH);

        // Instructions
        JLabel instructionLabel = new JLabel("<html><center>" +
            "Configure daily attendance schedule<br>" +
            "Students checking in after the specified time will be marked as LATE<br>" +
            "Students checking out before the specified time will be marked as EARLY" +
            "</center></html>");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));

        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(Color.WHITE);
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(instructionLabel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);

        // Table
        createTable();

        // Buttons
        createButtons();
    }

    private void createTable() {
        String[] columnNames = {"ID", "Day", "Check In Time", "Check Out Time", "Active"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        settingsTable = new JTable(tableModel);
        settingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        settingsTable.setRowHeight(25);
        settingsTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Hide ID column
        settingsTable.getColumnModel().getColumn(0).setMinWidth(0);
        settingsTable.getColumnModel().getColumn(0).setMaxWidth(0);
        settingsTable.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(settingsTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);

        addButton = new JButton("Add Schedule");
        addButton.setFont(new Font("Arial", Font.PLAIN, 12));
        addButton.addActionListener(this);

        editButton = new JButton("Edit Schedule");
        editButton.setFont(new Font("Arial", Font.PLAIN, 12));
        editButton.addActionListener(this);

        deleteButton = new JButton("Delete Schedule");
        deleteButton.setFont(new Font("Arial", Font.PLAIN, 12));
        deleteButton.addActionListener(this);

        refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshButton.addActionListener(this);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            List<AttendanceSetting> settings = settingDAO.getAllSettings();

            DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");

            for (AttendanceSetting setting : settings) {
                Object[] row = {
                    setting.getId(),
                    capitalizeFirst(setting.getDayName()),
                    setting.getCheckInTime().format(timeFormatter),
                    setting.getCheckOutTime().format(timeFormatter),
                    setting.isActive() ? "Yes" : "No"
                };
                tableModel.addRow(row);
            }
        });
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            showAddSettingDialog();
        } else if (e.getSource() == editButton) {
            editSelectedSetting();
        } else if (e.getSource() == deleteButton) {
            deleteSelectedSetting();
        } else if (e.getSource() == refreshButton) {
            refreshData();
        }
    }

    private void showAddSettingDialog() {
        SettingDialog dialog = new SettingDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Schedule", null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            AttendanceSetting setting = dialog.getSetting();
            if (settingDAO.addSetting(setting)) {
                JOptionPane.showMessageDialog(this, "Schedule added successfully!");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add schedule!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedSetting() {
        int selectedRow = settingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to edit!");
            return;
        }

        int settingId = (Integer) tableModel.getValueAt(selectedRow, 0);
        AttendanceSetting setting = settingDAO.getSettingById(settingId);

        if (setting != null) {
            SettingDialog dialog = new SettingDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Schedule", setting);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                AttendanceSetting updatedSetting = dialog.getSetting();
                updatedSetting.setId(settingId);

                if (settingDAO.updateSetting(updatedSetting)) {
                    JOptionPane.showMessageDialog(this, "Schedule updated successfully!");
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update schedule!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void deleteSelectedSetting() {
        int selectedRow = settingsTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a schedule to delete!");
            return;
        }

        String dayName = (String) tableModel.getValueAt(selectedRow, 1);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete schedule for: " + dayName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int settingId = (Integer) tableModel.getValueAt(selectedRow, 0);
            if (settingDAO.deleteSetting(settingId)) {
                JOptionPane.showMessageDialog(this, "Schedule deleted successfully!");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete schedule!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}