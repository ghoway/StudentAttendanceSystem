package com.attendance.dao;

import com.attendance.model.AttendanceSetting;
import com.attendance.util.DatabaseConnection;
import java.sql.*;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

public class AttendanceSettingDAO {

    public List<AttendanceSetting> getAllSettings() {
        List<AttendanceSetting> settings = new ArrayList<>();
        String sql = "SELECT * FROM attendance_settings ORDER BY " +
                    "FIELD(day_name, 'monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday')";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql);
             ResultSet rs = pstmt.executeQuery()) {

            while (rs.next()) {
                AttendanceSetting setting = new AttendanceSetting();
                setting.setId(rs.getInt("id"));
                setting.setDayName(rs.getString("day_name"));
                setting.setCheckInTime(rs.getTime("check_in_time").toLocalTime());
                setting.setCheckOutTime(rs.getTime("check_out_time").toLocalTime());
                setting.setActive(rs.getBoolean("is_active"));
                settings.add(setting);
            }

        } catch (SQLException e) {
            System.err.println("Error getting attendance settings: " + e.getMessage());
            e.printStackTrace();
        }
        return settings;
    }

    public AttendanceSetting getSettingById(int id) {
        String sql = "SELECT * FROM attendance_settings WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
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
            System.err.println("Error getting attendance setting: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public AttendanceSetting getSettingByDay(String dayName) {
        String sql = "SELECT * FROM attendance_settings WHERE day_name = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dayName.toLowerCase());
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
            System.err.println("Error getting attendance setting by day: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    public boolean addSetting(AttendanceSetting setting) {
        String sql = "INSERT INTO attendance_settings (day_name, check_in_time, check_out_time, is_active) VALUES (?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            pstmt.setString(1, setting.getDayName().toLowerCase());
            pstmt.setTime(2, Time.valueOf(setting.getCheckInTime()));
            pstmt.setTime(3, Time.valueOf(setting.getCheckOutTime()));
            pstmt.setBoolean(4, setting.isActive());

            int affectedRows = pstmt.executeUpdate();

            if (affectedRows > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        setting.setId(generatedKeys.getInt(1));
                    }
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("Error adding attendance setting: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean updateSetting(AttendanceSetting setting) {
        String sql = "UPDATE attendance_settings SET day_name = ?, check_in_time = ?, check_out_time = ?, is_active = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, setting.getDayName().toLowerCase());
            pstmt.setTime(2, Time.valueOf(setting.getCheckInTime()));
            pstmt.setTime(3, Time.valueOf(setting.getCheckOutTime()));
            pstmt.setBoolean(4, setting.isActive());
            pstmt.setInt(5, setting.getId());

            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error updating attendance setting: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean deleteSetting(int id) {
        String sql = "DELETE FROM attendance_settings WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;

        } catch (SQLException e) {
            System.err.println("Error deleting attendance setting: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    public boolean isDayExists(String dayName, int excludeId) {
        String sql = "SELECT COUNT(*) FROM attendance_settings WHERE day_name = ? AND id != ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setString(1, dayName.toLowerCase());
            pstmt.setInt(2, excludeId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) > 0;
                }
            }

        } catch (SQLException e) {
            System.err.println("Error checking day exists: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }
}