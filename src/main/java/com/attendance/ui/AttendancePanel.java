package com.attendance.ui;

import com.attendance.dao.AttendanceDAO;
import com.attendance.dao.StudentDAO;
import com.attendance.model.AttendanceRecord;
import com.attendance.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class AttendancePanel extends JPanel implements ActionListener {

    private AttendanceDAO attendanceDAO;
    private StudentDAO studentDAO;
    private JTextField qrInputField;
    private JButton scanButton;
    private JButton refreshButton;
    private JTable attendanceTable;
    private DefaultTableModel tableModel;
    private JLabel statusLabel;
    private JComboBox<String> dateFilterCombo;

    public AttendancePanel() {
        attendanceDAO = new AttendanceDAO();
        studentDAO = new StudentDAO();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("ATTENDANCE MANAGEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        add(titleLabel, BorderLayout.NORTH);

        // QR Scan Panel
        createQRScanPanel();

        // Attendance Table
        createAttendanceTable();

        // Filter Panel
        createFilterPanel();
    }

    private void createQRScanPanel() {
        JPanel scanPanel = new JPanel(new FlowLayout());
        scanPanel.setBackground(Color.WHITE);
        scanPanel.setBorder(BorderFactory.createTitledBorder("QR Code Scanner"));

        JLabel instructionLabel = new JLabel("Scan or enter Student ID:");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        qrInputField = new JTextField(20);
        qrInputField.setFont(new Font("Arial", Font.PLAIN, 14));
        qrInputField.addActionListener(this); // Enter key support

        scanButton = new JButton("Process Attendance");
        scanButton.setFont(new Font("Arial", Font.BOLD, 14));
        scanButton.setBackground(new Color(46, 204, 113));
        scanButton.setForeground(Color.BLACK);
        scanButton.addActionListener(this);

        statusLabel = new JLabel("Ready to scan...");
        statusLabel.setFont(new Font("Arial", Font.ITALIC, 12));
        statusLabel.setForeground(Color.BLUE);

        scanPanel.add(instructionLabel);
        scanPanel.add(qrInputField);
        scanPanel.add(scanButton);
        scanPanel.add(statusLabel);

        add(scanPanel, BorderLayout.NORTH);
    }

    private void createAttendanceTable() {
        String[] columnNames = {"ID", "Student ID", "Name", "Date", "Check In", "Check Out", "In Status", "Out Status"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        attendanceTable = new JTable(tableModel);
        attendanceTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        attendanceTable.setRowHeight(25);
        attendanceTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Hide ID column
        attendanceTable.getColumnModel().getColumn(0).setMinWidth(0);
        attendanceTable.getColumnModel().getColumn(0).setMaxWidth(0);
        attendanceTable.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(attendanceTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createFilterPanel() {
        JPanel filterPanel = new JPanel(new FlowLayout());
        filterPanel.setBackground(Color.WHITE);

        JLabel filterLabel = new JLabel("Filter by Date:");
        filterLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        dateFilterCombo = new JComboBox<>(new String[]{"Today", "This Week", "This Month", "All Records"});
        dateFilterCombo.addActionListener(this);

        refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshButton.addActionListener(this);

        filterPanel.add(filterLabel);
        filterPanel.add(dateFilterCombo);
        filterPanel.add(refreshButton);

        add(filterPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            loadAttendanceData();
        });
    }

    private void loadAttendanceData() {
        tableModel.setRowCount(0);

        LocalDate startDate;
        LocalDate endDate = LocalDate.now();

        String selectedFilter = (String) dateFilterCombo.getSelectedItem();
        switch (selectedFilter) {
            case "Today":
                startDate = LocalDate.now();
                break;
            case "This Week":
                startDate = LocalDate.now().minusDays(7);
                break;
            case "This Month":
                startDate = LocalDate.now().minusDays(30);
                break;
            default: // All Records
                startDate = LocalDate.now().minusYears(1);
                break;
        }

        List<AttendanceRecord> records = attendanceDAO.getAttendanceRecords(startDate, endDate);

        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm:ss");

        for (AttendanceRecord record : records) {
            // Get student info
            Student student = studentDAO.getStudentById(record.getStudentId());
            String studentId = (student != null) ? student.getStudentId() : "Unknown";
            String studentName = (student != null) ? student.getName() : "Unknown";

            String checkInTime = (record.getCheckInTime() != null) ? 
                record.getCheckInTime().format(timeFormatter) : "-";
            String checkOutTime = (record.getCheckOutTime() != null) ? 
                record.getCheckOutTime().format(timeFormatter) : "-";

            Object[] row = {
                record.getId(),
                studentId,
                studentName,
                record.getAttendanceDate().format(dateFormatter),
                checkInTime,
                checkOutTime,
                record.getCheckInStatus() != null ? record.getCheckInStatus().toUpperCase() : "-",
                record.getCheckOutStatus() != null ? record.getCheckOutStatus().toUpperCase() : "-"
            };
            tableModel.addRow(row);
        }

        statusLabel.setText("Loaded " + records.size() + " attendance records");
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == scanButton || e.getSource() == qrInputField) {
            processAttendance();
        } else if (e.getSource() == refreshButton || e.getSource() == dateFilterCombo) {
            refreshData();
        }
    }

    private void processAttendance() {
        String studentId = qrInputField.getText().trim();

        if (studentId.isEmpty()) {
            statusLabel.setText("Please enter Student ID!");
            statusLabel.setForeground(Color.RED);
            return;
        }

        // Disable button temporarily to prevent double scanning
        scanButton.setEnabled(false);
        statusLabel.setText("Processing...");
        statusLabel.setForeground(Color.BLUE);

        // Use SwingWorker to prevent UI freezing
        SwingWorker<Boolean, Void> worker = new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() throws Exception {
                return attendanceDAO.processAttendance(studentId);
            }

            @Override
            protected void done() {
                try {
                    boolean success = get();

                    if (success) {
                        statusLabel.setText("Attendance processed successfully for: " + studentId);
                        statusLabel.setForeground(new Color(46, 204, 113));
                        qrInputField.setText("");
                        refreshData();

                        // Show success notification
                        Student student = studentDAO.getStudentByStudentId(studentId);
                        String studentName = (student != null) ? student.getName() : studentId;

                        JOptionPane.showMessageDialog(AttendancePanel.this,
                            "Attendance processed successfully for:\n" + studentName + " (" + studentId + ")",
                            "Success",
                            JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        statusLabel.setText("Failed to process attendance for: " + studentId);
                        statusLabel.setForeground(Color.RED);

                        JOptionPane.showMessageDialog(AttendancePanel.this,
                            "Failed to process attendance!\nPlease check if:\n" +
                            "1. Student ID exists\n" +
                            "2. Today's schedule is configured\n" +
                            "3. Not scanning too quickly (wait 3 seconds between scans)",
                            "Error",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    statusLabel.setText("Error processing attendance");
                    statusLabel.setForeground(Color.RED);
                    ex.printStackTrace();
                } finally {
                    scanButton.setEnabled(true);
                    qrInputField.requestFocus();
                }
            }
        };

        worker.execute();
    }
}