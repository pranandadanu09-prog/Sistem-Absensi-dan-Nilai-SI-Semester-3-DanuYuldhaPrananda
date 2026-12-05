package Pertemuan03;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class NilaiMahasiswaDAO {

    public static List<Object[]> findAll() throws SQLException {
        String sql = "SELECT nim, nama_mahasiswa, mata_kuliah, kehadiran, nilai_angka, nilai_huruf "
                   + "FROM nilai_mahasiswa ORDER BY nim ASC, mata_kuliah ASC";
        List<Object[]> rows = new ArrayList<>();

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                rows.add(new Object[]{
                    rs.getString("nim"),
                    rs.getString("nama_mahasiswa"),
                    rs.getString("mata_kuliah"),
                    rs.getString("kehadiran"),
                    rs.getInt("nilai_angka"),
                    rs.getString("nilai_huruf")
                });
            }
        }
        return rows;
    }

    public static boolean exists(String nim, String mataKuliah) throws SQLException {
        String sql = "SELECT 1 FROM nilai_mahasiswa WHERE nim = ? AND mata_kuliah = ? LIMIT 1";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);
            ps.setString(2, mataKuliah);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public static void insert(String nim, String nama, String mataKuliah,
                              String kehadiran, int nilaiAngka, String nilaiHuruf) throws SQLException {
        String sql = "INSERT INTO nilai_mahasiswa "
                   + "(nim, nama_mahasiswa, mata_kuliah, kehadiran, nilai_angka, nilai_huruf) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);
            ps.setString(2, nama);
            ps.setString(3, mataKuliah);
            ps.setString(4, kehadiran);
            ps.setInt(5, nilaiAngka);
            ps.setString(6, nilaiHuruf);
            ps.executeUpdate();
        }
    }

    public static boolean update(String nim, String nama, String mataKuliah,
                                 String kehadiran, int nilaiAngka, String nilaiHuruf) throws SQLException {
        String sql = "UPDATE nilai_mahasiswa "
                   + "SET nama_mahasiswa = ?, kehadiran = ?, nilai_angka = ?, nilai_huruf = ? "
                   + "WHERE nim = ? AND mata_kuliah = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nama);
            ps.setString(2, kehadiran);
            ps.setInt(3, nilaiAngka);
            ps.setString(4, nilaiHuruf);
            ps.setString(5, nim);
            ps.setString(6, mataKuliah);
            return ps.executeUpdate() > 0;
        }
    }

    public static boolean delete(String nim, String mataKuliah) throws SQLException {
        String sql = "DELETE FROM nilai_mahasiswa WHERE nim = ? AND mata_kuliah = ?";

        try (Connection conn = KoneksiDB.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);
            ps.setString(2, mataKuliah);
            return ps.executeUpdate() > 0;
        }
    }

    public static String formatError(SQLException ex) {
        String state = ex.getSQLState();
        if ("08S01".equals(state) || "08001".equals(state)) {
            return "Gagal terhubung ke MySQL. Pastikan service MySQL di XAMPP sudah aktif.";
        }
        if ("42S02".equals(state)) {
            return "Tabel 'nilai_mahasiswa' tidak ditemukan di database 'db_akademik'.";
        }
        if ("23000".equals(state)) {
            return "Pelanggaran constraint database (data duplikat atau nilai di luar batas).";
        }
        return "Kesalahan database (" + state + "): " + ex.getMessage();
    }
}