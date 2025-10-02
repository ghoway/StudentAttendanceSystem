package com.attendance.dao;

import com.attendance.model.Student;
import com.attendance.util.DatabaseConnection;
import com.attendance.util.QRCodeUtil;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class StudentDAO {

    public boolean addStudent(Student student) {
        String sql = "INSERT INTO students (student_id, name, email, phone, qr_code_path) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Generate QR code path
            String qrPath = QRCodeUtil.generateStudentQRPath(student.getStudentId(), student.getName());

            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getPhone());
            pstmt.setString(5, qrPath);

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Get generated ID
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        student.setId(generatedKeys.getInt(1));
                    }
                }

                // Generate QR code file
                QRCodeUtil.generateQRCode(student.getStudentId(), qrPath);
                student.setQrCodePath(qrPath);

                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding student: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public List<Student> getAllStudents() {
        List<Student> students = new ArrayList<>();
        String sql = "SELECT * FROM students ORDER BY name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                Student student = new Student();
                student.setId(rs.getInt("id"));
                student.setStudentId(rs.getString("student_id"));
                student.setName(rs.getString("name"));
                student.setEmail(rs.getString("email"));
                student.setPhone(rs.getString("phone"));
                student.setQrCodePath(rs.getString("qr_code_path"));
                students.add(student);
            }

        } catch (SQLException e) {
            System.err.println("Error getting students: " + e.getMessage());
            e.printStackTrace();
        }
        return students;
    }

    public Student getStudentById(int id) {
        String sql = "SELECT * FROM students WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student();
                    student.setId(rs.getInt("id"));
                    student.setStudentId(rs.getString("student_id"));
                    student.setName(rs.getString("name"));
                    student.setEmail(rs.getString("email"));
                    student.setPhone(rs.getString("phone"));
                    student.setQrCodePath(rs.getString("qr_code_path"));
                    return student;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting student: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public Student getStudentByStudentId(String studentId) {
        String sql = "SELECT * FROM students WHERE student_id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Student student = new Student();
                    student.setId(rs.getInt("id"));
                    student.setStudentId(rs.getString("student_id"));
                    student.setName(rs.getString("name"));
                    student.setEmail(rs.getString("email"));
                    student.setPhone(rs.getString("phone"));
                    student.setQrCodePath(rs.getString("qr_code_path"));
                    return student;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting student by student_id: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean updateStudent(Student student) {
        String sql = "UPDATE students SET student_id = ?, name = ?, email = ?, phone = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, student.getStudentId());
            pstmt.setString(2, student.getName());
            pstmt.setString(3, student.getEmail());
            pstmt.setString(4, student.getPhone());
            pstmt.setInt(5, student.getId());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                // Update QR code if student ID or name changed
                String newQrPath = QRCodeUtil.generateStudentQRPath(student.getStudentId(), student.getName());
                QRCodeUtil.generateQRCode(student.getStudentId(), newQrPath);

                // Update QR path in database
                String updateQrSql = "UPDATE students SET qr_code_path = ? WHERE id = ?";
                try (PreparedStatement qrStmt = conn.prepareStatement(updateQrSql)) {
                    qrStmt.setString(1, newQrPath);
                    qrStmt.setInt(2, student.getId());
                    qrStmt.executeUpdate();
                }

                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error updating student: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteStudent(int id) {
        String sql = "DELETE FROM students WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting student: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean isStudentIdExists(String studentId, int excludeId) {
        String sql = "SELECT COUNT(*) FROM students WHERE student_id = ? AND id != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, studentId);
            pstmt.setInt(2, excludeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error checking student ID: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}