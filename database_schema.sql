-- Student Attendance Management System Database Schema
-- Created for NetBeans Java Application

CREATE DATABASE IF NOT EXISTS student_attendance;
USE student_attendance;

-- Admin users table
CREATE TABLE users (
  id INT PRIMARY KEY AUTO_INCREMENT,
  username VARCHAR(50) NOT NULL UNIQUE,
  password VARCHAR(255) NOT NULL,
  role ENUM('admin') DEFAULT 'admin',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Students information table
CREATE TABLE students (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id VARCHAR(20) NOT NULL UNIQUE,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(100),
  phone VARCHAR(20),
  qr_code_path VARCHAR(255),
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Daily schedule settings
CREATE TABLE attendance_settings (
  id INT PRIMARY KEY AUTO_INCREMENT,
  day_name ENUM('monday', 'tuesday', 'wednesday', 'thursday', 'friday', 'saturday', 'sunday') NOT NULL,
  check_in_time TIME NOT NULL,
  check_out_time TIME NOT NULL,
  is_active BOOLEAN DEFAULT TRUE,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP
);

-- Daily attendance records
CREATE TABLE attendance_records (
  id INT PRIMARY KEY AUTO_INCREMENT,
  student_id INT NOT NULL,
  attendance_date DATE NOT NULL,
  check_in_time TIMESTAMP NULL,
  check_out_time TIMESTAMP NULL,
  check_in_status ENUM('present', 'late') NULL,
  check_out_status ENUM('normal', 'early') NULL,
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
  FOREIGN KEY (student_id) REFERENCES students(id) ON DELETE CASCADE,
  UNIQUE KEY unique_daily_attendance (student_id, attendance_date)
);

-- Insert default admin user (admin:admin)
INSERT INTO users (username, password) VALUES ('admin', 'admin');

-- Insert default attendance settings
INSERT INTO attendance_settings (day_name, check_in_time, check_out_time) VALUES
('monday', '07:30:00', '13:30:00'),
('tuesday', '07:30:00', '13:30:00'),
('wednesday', '07:30:00', '13:30:00'),
('thursday', '07:30:00', '13:30:00'),
('friday', '07:00:00', '11:20:00');