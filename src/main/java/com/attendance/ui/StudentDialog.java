package com.attendance.ui;

import com.attendance.dao.StudentDAO;
import com.attendance.model.Student;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class StudentDialog extends JDialog implements ActionListener {

    private JTextField studentIdField;
    private JTextField nameField;
    private JTextField emailField;
    private JTextField phoneField;
    private JButton saveButton;
    private JButton cancelButton;

    private Student student;
    private boolean confirmed = false;
    private StudentDAO studentDAO;

    public StudentDialog(Frame parent, String title, Student student) {
        super(parent, title, true);
        this.student = student;
        this.studentDAO = new StudentDAO();

        initComponents();
        setupDialog();

        if (student != null) {
            populateFields();
        }
    }

    private void initComponents() {
        setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);

        // Student ID
        gbc.gridx = 0; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Student ID:"), gbc);

        studentIdField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        add(studentIdField, gbc);

        // Name
        gbc.gridx = 0; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Name:"), gbc);

        nameField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 1;
        gbc.anchor = GridBagConstraints.WEST;
        add(nameField, gbc);

        // Email
        gbc.gridx = 0; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Email:"), gbc);

        emailField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 2;
        gbc.anchor = GridBagConstraints.WEST;
        add(emailField, gbc);

        // Phone
        gbc.gridx = 0; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.EAST;
        add(new JLabel("Phone:"), gbc);

        phoneField = new JTextField(20);
        gbc.gridx = 1; gbc.gridy = 3;
        gbc.anchor = GridBagConstraints.WEST;
        add(phoneField, gbc);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout());

        saveButton = new JButton("Save");
        saveButton.addActionListener(this);
        buttonPanel.add(saveButton);

        cancelButton = new JButton("Cancel");
        cancelButton.addActionListener(this);
        buttonPanel.add(cancelButton);

        gbc.gridx = 0; gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.anchor = GridBagConstraints.CENTER;
        add(buttonPanel, gbc);
    }

    private void setupDialog() {
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
        studentIdField.requestFocus();
    }

    private void populateFields() {
        if (student != null) {
            studentIdField.setText(student.getStudentId());
            nameField.setText(student.getName());
            emailField.setText(student.getEmail());
            phoneField.setText(student.getPhone());
        }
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
        String studentId = studentIdField.getText().trim();
        String name = nameField.getText().trim();
        String email = emailField.getText().trim();
        String phone = phoneField.getText().trim();

        if (studentId.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Student ID is required!");
            studentIdField.requestFocus();
            return false;
        }

        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Name is required!");
            nameField.requestFocus();
            return false;
        }

        // Check if student ID already exists (for new student or different ID)
        int excludeId = (student != null) ? student.getId() : -1;
        if (studentDAO.isStudentIdExists(studentId, excludeId)) {
            JOptionPane.showMessageDialog(this, "Student ID already exists!");
            studentIdField.requestFocus();
            return false;
        }

        return true;
    }

    public boolean isConfirmed() {
        return confirmed;
    }

    public Student getStudent() {
        if (confirmed) {
            Student s = new Student();
            s.setStudentId(studentIdField.getText().trim());
            s.setName(nameField.getText().trim());
            s.setEmail(emailField.getText().trim());
            s.setPhone(phoneField.getText().trim());
            return s;
        }
        return null;
    }
}