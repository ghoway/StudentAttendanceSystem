package com.attendance.ui;

import com.attendance.dao.AttendanceSettingDAO;
import com.attendance.model.AttendanceSetting;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

public class SettingDialog extends JDialog implements ActionListener {

    private JComboBox<String> dayCombo;
    private JTextField checkInField;
    private JTextField checkOutField;
    private JCheckBox activeCheckBox;
    private JButton saveButton;
    private JButton cancelButton;

    private AttendanceSetting setting;
    private boolean confirmed = false;
    private AttendanceSettingDAO settingDAO;

    private String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday", "Sunday"};

    public SettingDialog(Frame parent, String title, AttendanceSetting setting) {
        super(parent, title, true);
        this.setting = setting;
        this.settingDAO = new AttendanceSettingDAO();

        initComponents();
        setupDialog();

        if (setting != null) {
            populateFields();
        }
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Day
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Day:"), gbc);

        dayCombo = new JComboBox<>(days);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(dayCombo, gbc);

        // Check In Time
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Check In Time:"), gbc);

        checkInField = new JTextField(10);
        checkInField.setToolTipText("Format: HH:MM (e.g., 07:30)");
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(checkInField, gbc);

        // Check Out Time
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Check Out Time:"), gbc);

        checkOutField = new JTextField(10);
        checkOutField.setToolTipText("Format: HH:MM (e.g., 13:30)");
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        add(checkOutField, gbc);

        // Active
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Active:"), gbc);

        activeCheckBox = new JCheckBox();
        activeCheckBox.setSelected(true);
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        add(activeCheckBox, gbc);

        // Instructions
        JLabel instructionLabel = new JLabel("<html><i>Time format: HH:MM (24-hour format)<br>Example: 07:30, 13:30</i></html>");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 10));
        instructionLabel.setForeground(Color.GRAY);
        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(instructionLabel, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        saveButton = new JButton("Save");
        saveButton.addActionListener(this);
        buttonPanel.add(saveButton);

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(this);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(buttonPanel, gbc);
    }

    private void setupDialog() {
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
        dayCombo.requestFocus();
    }

    private void populateFields() {
        if (setting != null) {
            // Find and select the day
            String dayName = capitalizeFirst(setting.getDayName());
            for (int i = 0; i < days.length; i++) {
                if (days[i].equals(dayName)) {
                    dayCombo.setSelectedIndex(i);
                    break;
                }
            }

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            checkInField.setText(setting.getCheckInTime().format(formatter));
            checkOutField.setText(setting.getCheckOutTime().format(formatter));
            activeCheckBox.setSelected(setting.isActive());
        }
    }

    private String capitalizeFirst(String str) {
        if (str == null || str.isEmpty()) {
            return str;
        }
        return str.substring(0, 1).toUpperCase() + str.substring(1).toLowerCase();
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == saveButton) {
            if (validateInput()) {
                confirmed = true;
                setVisible(false);
            }
        } else if (e.getSource() == cancelButton) {
            confirmed = false;
            setVisible(false);
        }
    }

    private boolean validateInput() {
        String selectedDay = (String) dayCombo.getSelectedItem();
        String checkInTimeStr = checkInField.getText().trim();
        String checkOutTimeStr = checkOutField.getText().trim();

        if (checkInTimeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Check In Time is required!");
            checkInField.requestFocus();
            return false;
        }

        if (checkOutTimeStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Check Out Time is required!");
            checkOutField.requestFocus();
            return false;
        }

        // Validate time format
        LocalTime checkInTime, checkOutTime;
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");

        try {
            checkInTime = LocalTime.parse(checkInTimeStr, formatter);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid Check In Time format! Use HH:MM (e.g., 07:30)");
            checkInField.requestFocus();
            return false;
        }

        try {
            checkOutTime = LocalTime.parse(checkOutTimeStr, formatter);
        } catch (DateTimeParseException e) {
            JOptionPane.showMessageDialog(this, "Invalid Check Out Time format! Use HH:MM (e.g., 13:30)");
            checkOutField.requestFocus();
            return false;
        }

        // Validate that check out time is after check in time
        if (checkOutTime.isBefore(checkInTime) || checkOutTime.equals(checkInTime)) {
            JOptionPane.showMessageDialog(this, "Check Out Time must be after Check In Time!");
            checkOutField.requestFocus();
            return false;
        }

        // Check if day already exists (for new setting or different day)
        int excludeId = (setting != null) ? setting.getId() : -1;
        if (settingDAO.isDayExists(selectedDay.toLowerCase(), excludeId)) {
            JOptionPane.showMessageDialog(this, "Schedule for " + selectedDay + " already exists!");
            dayCombo.requestFocus();
            return false;
        }

        return true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public AttendanceSetting getSetting() {
        if (confirmed) {
            AttendanceSetting s = new AttendanceSetting();

            String selectedDay = (String) dayCombo.getSelectedItem();
            s.setDayName(selectedDay.toLowerCase());

            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH:mm");
            s.setCheckInTime(LocalTime.parse(checkInField.getText().trim(), formatter));
            s.setCheckOutTime(LocalTime.parse(checkOutField.getText().trim(), formatter));
            s.setActive(activeCheckBox.isSelected());

            return s;
        }
        return null;
    }
}