package Project.dao;

import Project.model.Absensi;
import Project.model.StatistikKehadiran;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class AbsensiDAO {

    public Map<String, String> findAllMahasiswa() throws SQLException {
        String sql = "SELECT nim, nama FROM mahasiswa ORDER BY nim ASC";
        Map<String, String> result = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                result.put(rs.getString("nim"), rs.getString("nama"));
            }
        }
        return result;
    }

    public Map<String, String> findAllMataKuliah() throws SQLException {
        String sql = "SELECT kode_mk, nama_mk, sks FROM mata_kuliah ORDER BY kode_mk ASC";
        Map<String, String> result = new LinkedHashMap<>();

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                String label = rs.getString("nama_mk") + " (" + rs.getInt("sks") + " SKS)";
                result.put(rs.getString("kode_mk"), label);
            }
        }
        return result;
    }

    public List<Absensi> findAll(String keyword) throws SQLException {
        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        StringBuilder sql = new StringBuilder(
            "SELECT a.id_absensi, a.nim, m.nama AS nama_mhs, a.kode_mk, mk.nama_mk, "
            + "a.pertemuan_ke, a.tanggal, a.status, a.keterangan "
            + "FROM absensi a "
            + "INNER JOIN mahasiswa m ON a.nim = m.nim "
            + "INNER JOIN mata_kuliah mk ON a.kode_mk = mk.kode_mk "
        );
        if (hasKeyword) {
            sql.append("WHERE a.nim LIKE ? OR m.nama LIKE ? OR mk.nama_mk LIKE ? OR a.status LIKE ? ");
        }
        sql.append("ORDER BY a.tanggal DESC, a.pertemuan_ke DESC, m.nama ASC");

        List<Absensi> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                ps.setString(1, pattern);
                ps.setString(2, pattern);
                ps.setString(3, pattern);
                ps.setString(4, pattern);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Date sqlDate = rs.getDate("tanggal");
                    list.add(new Absensi(
                        rs.getInt("id_absensi"),
                        rs.getString("nim"),
                        rs.getString("nama_mhs"),
                        rs.getString("kode_mk"),
                        rs.getString("nama_mk"),
                        rs.getInt("pertemuan_ke"),
                        sqlDate != null ? sqlDate.toLocalDate() : null,
                        rs.getString("status"),
                        rs.getString("keterangan")
                    ));
                }
            }
        }
        return list;
    }

    public boolean existsSession(String nim, String kodeMk, int pertemuanKe) throws SQLException {
        String sql = "SELECT 1 FROM absensi WHERE nim = ? AND kode_mk = ? AND pertemuan_ke = ? LIMIT 1";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, nim);
            ps.setString(2, kodeMk);
            ps.setInt(3, pertemuanKe);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public void insert(Absensi absensi) throws SQLException {
        String sql = "INSERT INTO absensi (nim, kode_mk, pertemuan_ke, tanggal, status, keterangan) "
                   + "VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, absensi.getNim());
            ps.setString(2, absensi.getKodeMk());
            ps.setInt(3, absensi.getPertemuanKe());
            ps.setDate(4, Date.valueOf(absensi.getTanggal()));
            ps.setString(5, absensi.getStatus());
            ps.setString(6, absensi.getKeterangan());
            ps.executeUpdate();
        }
    }

    public boolean updateBySession(Absensi absensi) throws SQLException {
        String sql = "UPDATE absensi SET tanggal = ?, status = ?, keterangan = ? "
                   + "WHERE nim = ? AND kode_mk = ? AND pertemuan_ke = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setDate(1, Date.valueOf(absensi.getTanggal()));
            ps.setString(2, absensi.getStatus());
            ps.setString(3, absensi.getKeterangan());
            ps.setString(4, absensi.getNim());
            ps.setString(5, absensi.getKodeMk());
            ps.setInt(6, absensi.getPertemuanKe());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean updateById(Absensi absensi) throws SQLException {
        String sql = "UPDATE absensi SET nim = ?, kode_mk = ?, pertemuan_ke = ?, "
                   + "tanggal = ?, status = ?, keterangan = ? WHERE id_absensi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, absensi.getNim());
            ps.setString(2, absensi.getKodeMk());
            ps.setInt(3, absensi.getPertemuanKe());
            ps.setDate(4, Date.valueOf(absensi.getTanggal()));
            ps.setString(5, absensi.getStatus());
            ps.setString(6, absensi.getKeterangan());
            ps.setInt(7, absensi.getIdAbsensi());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean delete(int idAbsensi) throws SQLException {
        String sql = "DELETE FROM absensi WHERE id_absensi = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, idAbsensi);
            return ps.executeUpdate() > 0;
        }
    }

    public List<StatistikKehadiran> getStatistikKehadiran(String kodeMkFilter) throws SQLException {
        boolean filterMk = kodeMkFilter != null && !kodeMkFilter.isEmpty() && !"ALL".equals(kodeMkFilter);
        StringBuilder sql = new StringBuilder(
            "SELECT m.nim, m.nama, "
            + "COUNT(a.id_absensi) AS total_pertemuan, "
            + "SUM(CASE WHEN a.status = 'Hadir' THEN 1 ELSE 0 END) AS total_hadir, "
            + "SUM(CASE WHEN a.status = 'Izin' THEN 1 ELSE 0 END) AS total_izin, "
            + "SUM(CASE WHEN a.status = 'Sakit' THEN 1 ELSE 0 END) AS total_sakit, "
            + "SUM(CASE WHEN a.status = 'Alpha' THEN 1 ELSE 0 END) AS total_alpha "
            + "FROM mahasiswa m "
            + "INNER JOIN absensi a ON m.nim = a.nim "
        );
        if (filterMk) {
            sql.append("WHERE a.kode_mk = ? ");
        }
        sql.append("GROUP BY m.nim, m.nama ");
        sql.append("ORDER BY (SUM(CASE WHEN a.status = 'Hadir' THEN 1 ELSE 0 END) * 100.0 / COUNT(a.id_absensi)) DESC, m.nama ASC");

        List<StatistikKehadiran> list = new ArrayList<>();
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {

            if (filterMk) {
                ps.setString(1, kodeMkFilter);
            }

            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(new StatistikKehadiran(
                        rs.getString("nim"),
                        rs.getString("nama"),
                        rs.getInt("total_pertemuan"),
                        rs.getInt("total_hadir"),
                        rs.getInt("total_izin"),
                        rs.getInt("total_sakit"),
                        rs.getInt("total_alpha")
                    ));
                }
            }
        }
        return list;
    }

    public static String formatError(SQLException ex) {
        String state = ex.getSQLState();
        if ("08S01".equals(state) || "08001".equals(state)) {
            return "Gagal terhubung ke MySQL (127.0.0.1:3306). Pastikan MySQL di XAMPP aktif.";
        }
        if ("42S02".equals(state)) {
            return "Tabel database tidak ditemukan. Jalankan file db_absensi_si.sql di phpMyAdmin terlebih dahulu.";
        }
        if ("23000".equals(state)) {
            return "Data duplikat untuk kombinasi Mahasiswa, Mata Kuliah, dan Pertemuan tersebut sudah ada.";
        }
        return "Kesalahan database (" + state + "): " + ex.getMessage();
    }
}
