# Setup Guide - Student Attendance System

Panduan lengkap untuk mengimport dan menjalankan aplikasi di NetBeans IDE.

## Prerequisites
1. NetBeans IDE (8.2 atau lebih baru)
2. JDK 8 atau lebih baru
3. MySQL Server (5.7 atau lebih baru)
4. XAMPP (opsional, untuk MySQL yang mudah)

## Step 1: Setup MySQL Database

### Menggunakan XAMPP:
1. Download dan install XAMPP dari https://www.apachefriends.org/
2. Buka XAMPP Control Panel
3. Start Apache dan MySQL
4. Buka browser, akses http://localhost/phpmyadmin
5. Buat database baru bernama 'student_attendance'
6. Import file database_schema.sql atau copy-paste isinya ke SQL tab

### Menggunakan MySQL Workbench:
1. Buka MySQL Workbench
2. Connect ke MySQL server (localhost:3306)
3. Buat database baru: CREATE DATABASE student_attendance;
4. Gunakan database: USE student_attendance;
5. Copy-paste dan jalankan isi file database_schema.sql

## Step 2: Download JAR Dependencies

Download file JAR berikut dan simpan ke folder lib/:

### 1. MySQL Connector/J
- URL: https://dev.mysql.com/downloads/connector/j/
- File: mysql-connector-java-8.0.33.jar
- Simpan ke: StudentAttendanceSystem/lib/

### 2. ZXing Core
- URL: https://repo1.maven.org/maven2/com/google/zxing/core/3.4.1/
- File: core-3.4.1.jar
- Simpan ke: StudentAttendanceSystem/lib/

### 3. ZXing JavaSE
- URL: https://repo1.maven.org/maven2/com/google/zxing/javase/3.4.1/
- File: javase-3.4.1.jar
- Simpan ke: StudentAttendanceSystem/lib/

## Step 3: Import Project ke NetBeans

### Method 1: Extract dan Open Project
1. Extract file StudentAttendanceSystem.zip
2. Buka NetBeans IDE
3. File -> Open Project (Ctrl+Shift+O)
4. Navigate ke folder StudentAttendanceSystem
5. Select folder dan klik "Open Project"
6. NetBeans akan mendeteksi sebagai Ant-based Java project

### Method 2: Import dari ZIP (jika tersedia)
1. Buka NetBeans IDE
2. File -> Import Project -> From ZIP
3. Browse ke file StudentAttendanceSystem.zip
4. Select destination folder
5. Klik Import

## Step 4: Setup Project Dependencies

1. Di NetBeans, expand project StudentAttendanceSystem
2. Klik kanan pada "Libraries" folder
3. Select "Add JAR/Folder"
4. Navigate ke folder lib/ dalam project
5. Select semua file .jar (Ctrl+A):
   - mysql-connector-java-8.0.33.jar
   - core-3.4.1.jar  
   - javase-3.4.1.jar
6. Klik "Choose"
7. Pastikan semua JAR muncul di Libraries folder

## Step 5: Test Database Connection

1. Klik kanan project -> Properties
2. Verify bahwa src/main/java ada di Source Packages
3. Check classpath sudah include semua JAR files
4. Test koneksi database dengan cara run aplikasi

## Step 6: Build dan Run

1. Klik kanan project -> Clean and Build (Shift+F11)
2. Tunggu sampai build sukses
3. Klik kanan project -> Run (F6)
4. Aplikasi akan memunculkan login screen
5. Login dengan admin/admin

## Troubleshooting

### Error: ClassNotFoundException: com.mysql.cj.jdbc.Driver
- Pastikan mysql-connector-java-8.0.33.jar sudah di-add ke Libraries
- Check apakah JAR file corruption dengan re-download

### Error: Cannot connect to database
- Pastikan MySQL server berjalan (XAMPP atau MySQL service)
- Verify database 'student_attendance' sudah dibuat
- Check username/password di DatabaseConnection.java (default: root/blank)

### Error: Main class not found
- Verify Main Class di project properties: com.attendance.main.MainApplication
- Check file MainApplication.java ada di src/main/java/com/attendance/main/

### Build gagal / compilation error
- Check JDK version (minimal Java 8)
- Pastikan semua dependencies JAR sudah di-add
- Clean project (Build -> Clean Project) lalu build ulang

### QR Code generation error
- Pastikan ZXing JAR files (core dan javase) sudah di-add
- Check permission untuk create folder qr_codes/
- Verify no antivirus blocking file creation

## File Structure Check

Pastikan struktur folder seperti ini:
```
StudentAttendanceSystem/
├── build.xml                   ✓
├── manifest.mf                 ✓
├── database_schema.sql         ✓
├── nbproject/
│   ├── project.xml            ✓
│   └── project.properties     ✓
├── src/main/java/com/attendance/
│   ├── main/MainApplication.java      ✓
│   ├── model/                         ✓
│   ├── dao/                           ✓
│   ├── ui/                            ✓
│   └── util/                          ✓
├── lib/
│   ├── mysql-connector-java-8.0.33.jar  ✓
│   ├── core-3.4.1.jar                   ✓
│   └── javase-3.4.1.jar                 ✓
└── qr_codes/                   (akan dibuat otomatis)
```

## Tips Penggunaan

1. **Tambah Mahasiswa**: Menu Students -> Add Student -> Generate QR otomatis
2. **Scan QR**: Menu Attendance -> masukkan NIM atau scan QR fisik
3. **Lihat QR**: Students panel -> select mahasiswa -> Show QR Code
4. **Setting Jadwal**: Menu Settings -> configure jam masuk/pulang per hari
5. **Laporan**: Dashboard untuk statistik, Attendance untuk detail records

## Support

Jika mengalami masalah:
1. Check NetBeans Output window untuk error messages
2. Pastikan semua prerequisites sudah terinstall
3. Verify database connection dan schema
4. Re-download JAR dependencies jika perlu
