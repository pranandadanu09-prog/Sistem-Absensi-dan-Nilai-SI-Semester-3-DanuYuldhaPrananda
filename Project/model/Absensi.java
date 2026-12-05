package Project.model;

import java.time.LocalDate;

public class Absensi {
    private int idAbsensi;
    private String nim;
    private String namaMahasiswa;
    private String kodeMk;
    private String namaMk;
    private int pertemuanKe;
    private LocalDate tanggal;
    private String status;
    private String keterangan;

    public Absensi(int idAbsensi, String nim, String namaMahasiswa,
                   String kodeMk, String namaMk, int pertemuanKe,
                   LocalDate tanggal, String status, String keterangan) {
        this.idAbsensi = idAbsensi;
        this.nim = nim;
        this.namaMahasiswa = namaMahasiswa;
        this.kodeMk = kodeMk;
        this.namaMk = namaMk;
        this.pertemuanKe = pertemuanKe;
        this.tanggal = tanggal;
        this.status = status;
        this.keterangan = keterangan == null ? "" : keterangan;
    }

    public Absensi(String nim, String kodeMk, int pertemuanKe,
                   LocalDate tanggal, String status, String keterangan) {
        this(0, nim, "", kodeMk, "", pertemuanKe, tanggal, status, keterangan);
    }

    public int getIdAbsensi() {
        return idAbsensi;
    }

    public void setIdAbsensi(int idAbsensi) {
        this.idAbsensi = idAbsensi;
    }

    public String getNim() {
        return nim;
    }

    public String getNamaMahasiswa() {
        return namaMahasiswa;
    }

    public String getKodeMk() {
        return kodeMk;
    }

    public String getNamaMk() {
        return namaMk;
    }

    public int getPertemuanKe() {
        return pertemuanKe;
    }

    public LocalDate getTanggal() {
        return tanggal;
    }

    public String getStatus() {
        return status;
    }

    public String getKeterangan() {
        return keterangan;
    }
}
