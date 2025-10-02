package com.attendance.dao;

import com.attendance.model.AttendanceRecord;
import com.attendance.model.AttendanceSetting;
import com.attendance.util.DatabaseConnection;
import com.attendance.util.DateTimeUtil;
import com.attendance.model.Student;

import java.sql.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceDAO {

    public boolean processAttendance(String studentId) {
        // Get student
        StudentDAO studentDAO = new StudentDAO();
            Student student = studentDAO.getStudentByStudentId(studentId);

        if (student == null) {
            System.err.println("Student not found: " + studentId);
            return false;
        }

        LocalDate today = LocalDate.now();
        LocalDateTime now = LocalDateTime.now();

        // Get today's attendance setting
        AttendanceSetting setting = getTodayAttendanceSetting();
        if (setting == null) {
            System.err.println("No attendance setting for today");
            return false;
        }

        // Check if attendance record exists for today
        AttendanceRecord existingRecord = getAttendanceRecord(student.getId(), today);

        if (existingRecord == null) {
            // First scan - Check In
            return processCheckIn(student.getId(), now, setting);
        } else if (existingRecord.getCheckOutTime() == null) {
            // Second scan - Check Out (with 3 second delay to prevent accidental double scan)
            long lastScanTime = existingRecord.getCheckInTime().atZone(java.time.ZoneId.systemDefault()).toInstant().toEpochMilli();
            long currentTime = System.currentTimeMillis();

            if (currentTime - lastScanTime < 3000) {
                System.out.println("Please wait a moment before scanning again...");
                return false;
            }

            return processCheckOut(existingRecord, now, setting);
        } else {
            System.out.println("Student has already completed attendance for today");
            return false;
        }
    }

    private boolean processCheckIn(int studentId, LocalDateTime checkInTime, AttendanceSetting setting) {
        String sql = "INSERT INTO attendance_records (student_id, attendance_date, check_in_time, check_in_status) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            LocalTime currentTime = checkInTime.toLocalTime();
            String status = currentTime.isAfter(setting.getCheckInTime()) ? "late" : "present";

            pstmt.setInt(1, studentId);
            pstmt.setDate(2, Date.valueOf(checkInTime.toLocalDate()));
            pstmt.setTimestamp(3, Timestamp.valueOf(checkInTime));
            pstmt.setString(4, status);

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Check-in successful. Status: " + status);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error processing check-in: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    private boolean processCheckOut(AttendanceRecord record, LocalDateTime checkOutTime, AttendanceSetting setting) {
        String sql = "UPDATE attendance_records SET check_out_time = ?, check_out_status = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            LocalTime currentTime = checkOutTime.toLocalTime();
            String status = currentTime.isBefore(setting.getCheckOutTime()) ? "early" : "normal";

            pstmt.setTimestamp(1, Timestamp.valueOf(checkOutTime));
            pstmt.setString(2, status);
            pstmt.setInt(3, record.getId());

            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                System.out.println("Check-out successful. Status: " + status);
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error processing check-out: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public AttendanceRecord getAttendanceRecord(int studentId, LocalDate date) {
        String sql = "SELECT * FROM attendance_records WHERE student_id = ? AND attendance_date = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, studentId);
            pstmt.setDate(2, Date.valueOf(date));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    AttendanceRecord record = new AttendanceRecord();
                    record.setId(rs.getInt("id"));
                    record.setStudentId(rs.getInt("student_id"));
                    record.setAttendanceDate(rs.getDate("attendance_date").toLocalDate());

                    Timestamp checkIn = rs.getTimestamp("check_in_time");
                    if (checkIn != null) {
                        record.setCheckInTime(checkIn.toLocalDateTime());
                    }

                    Timestamp checkOut = rs.getTimestamp("check_out_time");
                    if (checkOut != null) {
                        record.setCheckOutTime(checkOut.toLocalDateTime());
                    }

                    record.setCheckInStatus(rs.getString("check_in_status"));
                    record.setCheckOutStatus(rs.getString("check_out_status"));

                    return record;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting attendance record: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public AttendanceSetting getTodayAttendanceSetting() {
        String dayName = DateTimeUtil.getDayName();
        String sql = "SELECT * FROM attendance_settings WHERE day_name = ? AND is_active = true";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dayName);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    AttendanceSetting setting = new AttendanceSetting();
                    setting.setId(rs.getInt("id"));
                    setting.setDayName(rs.getString("day_name"));
                    setting.setCheckInTime(rs.getTime("check_in_time").toLocalTime());
                    setting.setCheckOutTime(rs.getTime("check_out_time").toLocalTime());
                    setting.setActive(rs.getBoolean("is_active"));
                    return setting;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting today's attendance setting: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public List<AttendanceRecord> getAttendanceRecords(LocalDate startDate, LocalDate endDate) {
        List<AttendanceRecord> records = new ArrayList<>();
        String sql = "SELECT ar.*, s.name, s.student_id as student_number FROM attendance_records ar " +
                    "JOIN students s ON ar.student_id = s.id " +
                    "WHERE ar.attendance_date BETWEEN ? AND ? " +
                    "ORDER BY ar.attendance_date DESC, s.name";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    AttendanceRecord record = new AttendanceRecord();
                    record.setId(rs.getInt("id"));
                    record.setStudentId(rs.getInt("student_id"));
                    record.setAttendanceDate(rs.getDate("attendance_date").toLocalDate());

                    Timestamp checkIn = rs.getTimestamp("check_in_time");
                    if (checkIn != null) {
                        record.setCheckInTime(checkIn.toLocalDateTime());
                    }

                    Timestamp checkOut = rs.getTimestamp("check_out_time");
                    if (checkOut != null) {
                        record.setCheckOutTime(checkOut.toLocalDateTime());
                    }

                    record.setCheckInStatus(rs.getString("check_in_status"));
                    record.setCheckOutStatus(rs.getString("check_out_status"));

                    records.add(record);
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting attendance records: " + e.getMessage());
            e.printStackTrace();
        }
        return records;
    }

    public Map<String, Integer> getAttendanceStatistics(LocalDate startDate, LocalDate endDate) {
        Map<String, Integer> stats = new HashMap<>();

        String sql = "SELECT " +
                    "COUNT(*) as total_records, " +
                    "SUM(CASE WHEN check_in_status = 'present' THEN 1 ELSE 0 END) as present_count, " +
                    "SUM(CASE WHEN check_in_status = 'late' THEN 1 ELSE 0 END) as late_count, " +
                    "SUM(CASE WHEN check_out_time IS NULL THEN 1 ELSE 0 END) as no_checkout " +
                    "FROM attendance_records " +
                    "WHERE attendance_date BETWEEN ? AND ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setDate(1, Date.valueOf(startDate));
            pstmt.setDate(2, Date.valueOf(endDate));

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    stats.put("total", rs.getInt("total_records"));
                    stats.put("present", rs.getInt("present_count"));
                    stats.put("late", rs.getInt("late_count"));
                    stats.put("no_checkout", rs.getInt("no_checkout"));
                }
            }

        } catch (SQLException e) {
            System.err.println("Error getting attendance statistics: " + e.getMessage());
            e.printStackTrace();
        }
        return stats;
    }
}