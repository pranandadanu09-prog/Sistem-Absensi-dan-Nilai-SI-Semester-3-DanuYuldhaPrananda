-- ============================================================
-- Database Sistem Absensi & Grafik Keaktifan Mahasiswa SI Sem 3
-- Universitas Hasyim Asy'ari
-- ============================================================

CREATE DATABASE IF NOT EXISTS db_akademik;
USE db_akademik;

CREATE TABLE IF NOT EXISTS mahasiswa (
    nim VARCHAR(20) PRIMARY KEY,
    nama VARCHAR(100) NOT NULL,
    semester INT NOT NULL DEFAULT 3
);

CREATE TABLE IF NOT EXISTS mata_kuliah (
    kode_mk VARCHAR(15) PRIMARY KEY,
    nama_mk VARCHAR(100) NOT NULL,
    sks INT NOT NULL
);

CREATE TABLE IF NOT EXISTS absensi (
    id_absensi INT AUTO_INCREMENT PRIMARY KEY,
    nim VARCHAR(20) NOT NULL,
    kode_mk VARCHAR(15) NOT NULL,
    pertemuan_ke INT NOT NULL,
    tanggal DATE NOT NULL,
    status ENUM('Hadir', 'Izin', 'Sakit', 'Alpha') NOT NULL,
    keterangan VARCHAR(150) DEFAULT '',
    CONSTRAINT fk_absensi_mhs FOREIGN KEY (nim)
        REFERENCES mahasiswa(nim) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT fk_absensi_mk FOREIGN KEY (kode_mk)
        REFERENCES mata_kuliah(kode_mk) ON UPDATE CASCADE ON DELETE CASCADE,
    CONSTRAINT uk_absensi_sesi UNIQUE (nim, kode_mk, pertemuan_ke),
    CONSTRAINT chk_pertemuan CHECK (pertemuan_ke BETWEEN 1 AND 16)
);

-- Seed 16 Mahasiswa SI Semester 3
INSERT IGNORE INTO mahasiswa (nim, nama, semester) VALUES
('2595124001', 'Rifa Fauzi', 3),
('2595124002', 'Muhammad Andi Irfansyah', 3),
('2595124003', 'Waheeda Zahrotuz Zakiya', 3),
('2595124004', 'Ira Sofiyanna', 3),
('2595124005', 'Livia Eka Linggajati', 3),
('2595124006', 'Fallih Ahmad Ahsan Khuluqi', 3),
('2595124007', 'Brilian Nur Iqbal', 3),
('2595124008', 'Danu Yuldha Prananda', 3),
('2595124009', 'Zahrotul Muyassaroh', 3),
('2595124010', 'Jerry Andika Saputra', 3),
('2595124011', 'Fernando Wasim Dzul Karom', 3),
('2595124012', 'Qurrah A''yuni Al-Habibah', 3),
('2595124016', 'Ahmad Rafa', 3),
('2595124017', 'Uroydhatul Khasanah', 3),
('2595124018', 'Muhammad Hasan Nasrulloh', 3),
('2595124020', 'Jessica Keyla Putri Susanto', 3);

-- Seed 8 Mata Kuliah SI Semester 3
INSERT IGNORE INTO mata_kuliah (kode_mk, nama_mk, sks) VALUES
('SI301', 'Desain dan Manajemen Jaringan', 3),
('SI302', 'Perencanaan Kewirausahaan', 3),
('SI303', 'Bahasa Arab', 2),
('SI304', 'Basis Data', 3),
('SI305', 'Analisis dan Desain Sistem Informasi', 3),
('SI306', 'Aljabar Linier dan Matriks', 3),
('SI307', 'Pemrograman Berorientasi Objek', 3),
('SI308', 'Keamanan Sistem Informasi', 3);

-- Contoh Data Awal Absensi (agar grafik langsung terlihat saat pertama dijalankan)
INSERT IGNORE INTO absensi (nim, kode_mk, pertemuan_ke, tanggal, status, keterangan) VALUES
('2595124008', 'SI307', 1, '2026-10-05', 'Hadir', ''),
('2595124008', 'SI307', 2, '2026-10-12', 'Hadir', ''),
('2595124008', 'SI307', 3, '2026-10-19', 'Hadir', ''),
('2595124008', 'SI307', 4, '2026-10-26', 'Hadir', ''),

('2595124001', 'SI307', 1, '2026-10-05', 'Hadir', ''),
('2595124001', 'SI307', 2, '2026-10-12', 'Hadir', ''),
('2595124001', 'SI307', 3, '2026-10-19', 'Izin', 'Acara keluarga'),
('2595124001', 'SI307', 4, '2026-10-26', 'Hadir', ''),

('2595124003', 'SI307', 1, '2026-10-05', 'Hadir', ''),
('2595124003', 'SI307', 2, '2026-10-12', 'Sakit', 'Demam'),
('2595124003', 'SI307', 3, '2026-10-19', 'Hadir', ''),
('2595124003', 'SI307', 4, '2026-10-26', 'Hadir', ''),

('2595124002', 'SI307', 1, '2026-10-05', 'Hadir', ''),
('2595124002', 'SI307', 2, '2026-10-12', 'Alpha', 'Tanpa keterangan'),
('2595124002', 'SI307', 3, '2026-10-19', 'Izin', 'Urusan kampus'),
('2595124002', 'SI307', 4, '2026-10-26', 'Hadir', ''),

('2595124007', 'SI307', 1, '2026-10-05', 'Hadir', ''),
('2595124007', 'SI307', 2, '2026-10-12', 'Alpha', ''),
('2595124007', 'SI307', 3, '2026-10-19', 'Hadir', ''),
('2595124007', 'SI307', 4, '2026-10-26', 'Alpha', ''),

('2595124010', 'SI307', 1, '2026-10-05', 'Hadir', ''),
('2595124010', 'SI307', 2, '2026-10-12', 'Alpha', ''),
('2595124010', 'SI307', 3, '2026-10-19', 'Alpha', ''),
('2595124010', 'SI307', 4, '2026-10-26', 'Alpha', ''),

('2595124016', 'SI307', 1, '2026-10-05', 'Sakit', 'Surat dokter'),
('2595124016', 'SI307', 2, '2026-10-12', 'Alpha', ''),
('2595124016', 'SI307', 3, '2026-10-19', 'Alpha', ''),
('2595124016', 'SI307', 4, '2026-10-26', 'Alpha', '');
