package com.attendance.ui;

import com.attendance.dao.StudentDAO;
import com.attendance.model.Student;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.io.File;
import java.util.List;

public class StudentPanel extends JPanel implements ActionListener {

    private StudentDAO studentDAO;
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JButton addButton;
    private JButton editButton;
    private JButton deleteButton;
    private JButton refreshButton;
    private JButton showQRButton;

    public StudentPanel() {
        studentDAO = new StudentDAO();
        initComponents();
        refreshData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(Color.WHITE);

        // Title
        JLabel titleLabel = new JLabel("STUDENT MANAGEMENT");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 20, 0));

        add(titleLabel, BorderLayout.NORTH);

        // Table
        createTable();

        // Buttons
        createButtons();
    }

    private void createTable() {
        String[] columnNames = {"ID", "Student ID", "Name", "Email", "Phone", "QR Code"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        studentTable = new JTable(tableModel);
        studentTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        studentTable.setRowHeight(25);
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));

        // Hide ID column
        studentTable.getColumnModel().getColumn(0).setMinWidth(0);
        studentTable.getColumnModel().getColumn(0).setMaxWidth(0);
        studentTable.getColumnModel().getColumn(0).setWidth(0);

        JScrollPane scrollPane = new JScrollPane(studentTable);
        scrollPane.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        add(scrollPane, BorderLayout.CENTER);
    }

    private void createButtons() {
        JPanel buttonPanel = new JPanel(new FlowLayout());
        buttonPanel.setBackground(Color.WHITE);

        addButton = new JButton("Add Student");
        addButton.setFont(new Font("Arial", Font.PLAIN, 12));
        addButton.addActionListener(this);

        editButton = new JButton("Edit Student");
        editButton.setFont(new Font("Arial", Font.PLAIN, 12));
        editButton.addActionListener(this);

        deleteButton = new JButton("Delete Student");
        deleteButton.setFont(new Font("Arial", Font.PLAIN, 12));
        deleteButton.addActionListener(this);

        showQRButton = new JButton("Show QR Code");
        showQRButton.setFont(new Font("Arial", Font.PLAIN, 12));
        showQRButton.addActionListener(this);

        refreshButton = new JButton("Refresh");
        refreshButton.setFont(new Font("Arial", Font.PLAIN, 12));
        refreshButton.addActionListener(this);

        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(showQRButton);
        buttonPanel.add(refreshButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    public void refreshData() {
        SwingUtilities.invokeLater(() -> {
            tableModel.setRowCount(0);
            List<Student> students = studentDAO.getAllStudents();

            for (Student student : students) {
                Object[] row = {
                    student.getId(),
                    student.getStudentId(),
                    student.getName(),
                    student.getEmail(),
                    student.getPhone(),
                    student.getQrCodePath() != null ? "Available" : "Not Generated"
                };
                tableModel.addRow(row);
            }
        });
    }

    @Override
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addButton) {
            showAddStudentDialog();
        } else if (e.getSource() == editButton) {
            editSelectedStudent();
        } else if (e.getSource() == deleteButton) {
            deleteSelectedStudent();
        } else if (e.getSource() == showQRButton) {
            showQRCode();
        } else if (e.getSource() == refreshButton) {
            refreshData();
        }
    }

    private void showAddStudentDialog() {
        StudentDialog dialog = new StudentDialog((Frame) SwingUtilities.getWindowAncestor(this), "Add Student", null);
        dialog.setVisible(true);

        if (dialog.isConfirmed()) {
            Student student = dialog.getStudent();
            if (studentDAO.addStudent(student)) {
                JOptionPane.showMessageDialog(this, "Student added successfully!");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to add student!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void editSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to edit!");
            return;
        }

        int studentId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Student student = studentDAO.getStudentById(studentId);

        if (student != null) {
            StudentDialog dialog = new StudentDialog((Frame) SwingUtilities.getWindowAncestor(this), "Edit Student", student);
            dialog.setVisible(true);

            if (dialog.isConfirmed()) {
                Student updatedStudent = dialog.getStudent();
                updatedStudent.setId(studentId);

                if (studentDAO.updateStudent(updatedStudent)) {
                    JOptionPane.showMessageDialog(this, "Student updated successfully!");
                    refreshData();
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to update student!", "Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    private void deleteSelectedStudent() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to delete!");
            return;
        }

        String studentName = (String) tableModel.getValueAt(selectedRow, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete student: " + studentName + "?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int studentId = (Integer) tableModel.getValueAt(selectedRow, 0);
            if (studentDAO.deleteStudent(studentId)) {
                JOptionPane.showMessageDialog(this, "Student deleted successfully!");
                refreshData();
            } else {
                JOptionPane.showMessageDialog(this, "Failed to delete student!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showQRCode() {
        int selectedRow = studentTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a student to show QR code!");
            return;
        }

        int studentId = (Integer) tableModel.getValueAt(selectedRow, 0);
        Student student = studentDAO.getStudentById(studentId);

        if (student != null && student.getQrCodePath() != null) {
            File qrFile = new File(student.getQrCodePath());
            if (qrFile.exists()) {
                QRViewerDialog qrDialog = new QRViewerDialog((Frame) SwingUtilities.getWindowAncestor(this), student);
                qrDialog.setVisible(true);
            } else {
                JOptionPane.showMessageDialog(this, "QR Code file not found!", "Error", JOptionPane.ERROR_MESSAGE);
            }
        } else {
            JOptionPane.showMessageDialog(this, "QR Code not generated for this student!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}