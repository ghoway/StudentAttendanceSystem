# Student Attendance System

Sistem absensi mahasiswa menggunakan QR Code yang dibuat dengan Java NetBeans.

## Fitur

### Dashboard
- Statistik kehadiran real-time
- Tampilan jumlah total mahasiswa
- Jumlah hadir, terlambat, dan tidak hadir hari ini

### Student Management (CRUD)
- Tambah, edit, dan hapus data mahasiswa
- Generate QR code otomatis untuk setiap mahasiswa
- Format QR code: NIM_NAMA.png
- Tampilkan QR code mahasiswa

### Attendance (QR Scanner)
- Scan QR code untuk check-in dan check-out
- Validasi waktu masuk dan pulang berdasarkan pengaturan jadwal
- Status otomatis: Hadir, Terlambat, Pulang Awal
- Delay 3 detik untuk mencegah double scan
- Riwayat kehadiran dengan filter tanggal

### Settings
- Pengaturan jam masuk dan pulang per hari
- Jadwal default: Senin-Kamis (07:30-13:30), Jumat (07:00-11:20)
- Konfigurasi dinamis sesuai kebutuhan

## Teknologi
- Java 8+
- MySQL Database
- ZXing Library (QR Code)
- Swing GUI
- NetBeans IDE

## Database Schema
- users: Data admin
- students: Data mahasiswa
- attendance_settings: Pengaturan jadwal harian
- attendance_records: Catatan kehadiran

## Default Login
- Username: admin
- Password: admin

## Struktur Project
```
StudentAttendanceSystem/
├── src/main/java/com/attendance/
│   ├── main/           # Main application
│   ├── model/          # Data models
│   ├── dao/            # Database access objects
│   ├── ui/             # User interface
│   └── util/           # Utility classes
├── lib/                # JAR dependencies
├── qr_codes/           # Generated QR codes
├── nbproject/          # NetBeans configuration
└── database_schema.sql # Database setup
```

## Dependency JAR Files Required
1. mysql-connector-java-8.0.33.jar (MySQL JDBC Driver)
2. core-3.4.1.jar (ZXing Core)
3. javase-3.4.1.jar (ZXing JavaSE)

## Setup Instructions
1. Import project ke NetBeans IDE
2. Setup MySQL database
3. Add JAR dependencies
4. Build dan run aplikasi

Lihat panduan lengkap di file SETUP_GUIDE.md
