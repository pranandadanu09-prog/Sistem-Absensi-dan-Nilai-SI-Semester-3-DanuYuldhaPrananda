package Project.model;

public class StatistikKehadiran {
    public static final double BATAS_RAJIN = 75.0;
    public static final double BATAS_CUKUP = 50.0;

    private final String nim;
    private final String nama;
    private final int totalPertemuan;
    private final int totalHadir;
    private final int totalIzin;
    private final int totalSakit;
    private final int totalAlpha;

    public StatistikKehadiran(String nim, String nama, int totalPertemuan,
                              int totalHadir, int totalIzin, int totalSakit, int totalAlpha) {
        this.nim = nim;
        this.nama = nama;
        this.totalPertemuan = totalPertemuan;
        this.totalHadir = totalHadir;
        this.totalIzin = totalIzin;
        this.totalSakit = totalSakit;
        this.totalAlpha = totalAlpha;
    }

    public String getNim() {
        return nim;
    }

    public String getNama() {
        return nama;
    }

    public int getTotalPertemuan() {
        return totalPertemuan;
    }

    public int getTotalHadir() {
        return totalHadir;
    }

    public int getTotalIzin() {
        return totalIzin;
    }

    public int getTotalSakit() {
        return totalSakit;
    }

    public int getTotalAlpha() {
        return totalAlpha;
    }

    public double getPersentaseHadir() {
        if (totalPertemuan <= 0) {
            return 0.0;
        }
        return (totalHadir * 100.0) / totalPertemuan;
    }

    public String getKategori() {
        double persen = getPersentaseHadir();
        if (persen >= BATAS_RAJIN) {
            return "Rajin";
        }
        if (persen >= BATAS_CUKUP) {
            return "Cukup";
        }
        return "Tidak Rajin";
    }
}
