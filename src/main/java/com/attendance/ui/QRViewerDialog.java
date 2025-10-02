package com.attendance.ui;

import com.attendance.model.Student;
import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import javax.imageio.ImageIO;
import java.io.File;
import java.io.IOException;

public class QRViewerDialog extends JDialog {

    private Student student;

    public QRViewerDialog(Frame parent, Student student) {
        super(parent, "QR Code - " + student.getName(), true);
        this.student = student;

        initComponents();
        setupDialog();
    }

    private void initComponents() {
        setLayout(new BorderLayout());

        // Title
        JLabel titleLabel = new JLabel("QR Code for: " + student.getName() + " (" + student.getStudentId() + ")");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        titleLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(titleLabel, BorderLayout.NORTH);

        // QR Code Image
        JPanel imagePanel = new JPanel(new FlowLayout());
        imagePanel.setBackground(Color.WHITE);

        try {
            File qrFile = new File(student.getQrCodePath());
            if (qrFile.exists()) {
                BufferedImage qrImage = ImageIO.read(qrFile);

                // Scale image if needed
                int maxSize = 300;
                if (qrImage.getWidth() > maxSize || qrImage.getHeight() > maxSize) {
                    Image scaledImage = qrImage.getScaledInstance(maxSize, maxSize, Image.SCALE_SMOOTH);
                    qrImage = new BufferedImage(maxSize, maxSize, BufferedImage.TYPE_INT_RGB);
                    Graphics2D g2d = qrImage.createGraphics();
                    g2d.drawImage(scaledImage, 0, 0, null);
                    g2d.dispose();
                }

                JLabel imageLabel = new JLabel(new ImageIcon(qrImage));
                imageLabel.setBorder(BorderFactory.createRaisedBevelBorder());
                imagePanel.add(imageLabel);
            } else {
                JLabel errorLabel = new JLabel("QR Code file not found!");
                errorLabel.setForeground(Color.RED);
                imagePanel.add(errorLabel);
            }
        } catch (IOException e) {
            JLabel errorLabel = new JLabel("Error loading QR Code!");
            errorLabel.setForeground(Color.RED);
            imagePanel.add(errorLabel);
            e.printStackTrace();
        }

        add(imagePanel, BorderLayout.CENTER);

        // Instructions
        JLabel instructionLabel = new JLabel("<html><center>" +
            "Scan this QR code for attendance check-in/check-out<br>" +
            "File location: " + student.getQrCodePath() +
            "</center></html>");
        instructionLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        instructionLabel.setHorizontalAlignment(SwingConstants.CENTER);
        instructionLabel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        add(instructionLabel, BorderLayout.SOUTH);

        // Close button
        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton closeButton = new JButton("Close");
        closeButton.addActionListener(e -> setVisible(false));
        buttonPanel.add(closeButton);

        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void setupDialog() {
        pack();
        setLocationRelativeTo(getParent());
        setResizable(false);
    }
}