package com.attendance.model;

import java.time.LocalDate;
import java.time.LocalDateTime;

public class AttendanceRecord {
    private int id;
    private int studentId;
    private LocalDate attendanceDate;
    private LocalDateTime checkInTime;
    private LocalDateTime checkOutTime;
    private String checkInStatus; // 'present', 'late'
    private String checkOutStatus; // 'normal', 'early'
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;

    // Constructor
    public AttendanceRecord() {}

    public AttendanceRecord(int studentId, LocalDate attendanceDate) {
        this.studentId = studentId;
        this.attendanceDate = attendanceDate;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getStudentId() { return studentId; }
    public void setStudentId(int studentId) { this.studentId = studentId; }

    public LocalDate getAttendanceDate() { return attendanceDate; }
    public void setAttendanceDate(LocalDate attendanceDate) { this.attendanceDate = attendanceDate; }

    public LocalDateTime getCheckInTime() { return checkInTime; }
    public void setCheckInTime(LocalDateTime checkInTime) { this.checkInTime = checkInTime; }

    public LocalDateTime getCheckOutTime() { return checkOutTime; }
    public void setCheckOutTime(LocalDateTime checkOutTime) { this.checkOutTime = checkOutTime; }

    public String getCheckInStatus() { return checkInStatus; }
    public void setCheckInStatus(String checkInStatus) { this.checkInStatus = checkInStatus; }

    public String getCheckOutStatus() { return checkOutStatus; }
    public void setCheckOutStatus(String checkOutStatus) { this.checkOutStatus = checkOutStatus; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }
}