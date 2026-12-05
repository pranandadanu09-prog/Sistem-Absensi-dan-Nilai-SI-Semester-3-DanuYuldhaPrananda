package Project.ui;

import Project.dao.AbsensiDAO;
import Project.model.StatistikKehadiran;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class PanelGrafikKeaktifan extends JPanel {
    private static final long serialVersionUID = 1L;

    private static final Color BG_LIGHT = new Color(238, 242, 247);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(71, 85, 105);
    private static final Color BORDER_COLOR = new Color(195, 205, 218);

    private static final Color COLOR_RAJIN = new Color(22, 163, 74);
    private static final Color COLOR_CUKUP = new Color(217, 119, 6);
    private static final Color COLOR_TIDAK_RAJIN = new Color(220, 38, 38);

    private final AbsensiDAO dao;
    private final JComboBox<FilterItem> comboFilterMk;
    private final JLabel lblRajinCount;
    private final JLabel lblCukupCount;
    private final JLabel lblTidakRajinCount;
    private final ChartCanvas chartCanvas;

    private List<StatistikKehadiran> dataStatistik = new ArrayList<>();

    public PanelGrafikKeaktifan(AbsensiDAO dao) {
        this.dao = dao;
        setLayout(new BorderLayout(0, 14));
        setBackground(BG_LIGHT);
        setBorder(new EmptyBorder(16, 18, 18, 18));

        // Top Bar: Title + Filter + Refresh
        JPanel topBar = new JPanel(new BorderLayout(12, 0));
        topBar.setOpaque(false);

        JLabel title = new JLabel("Grafik Keaktifan Mahasiswa (Rajin vs Tidak Rajin)");
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(TEXT_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.setOpaque(false);

        JLabel lblFilter = new JLabel("Filter Mata Kuliah:");
        lblFilter.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblFilter.setForeground(TEXT_DARK);

        comboFilterMk = new JComboBox<>();
        comboFilterMk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboFilterMk.setPreferredSize(new Dimension(280, 34));
        comboFilterMk.addItem(new FilterItem("ALL", "Semua Mata Kuliah"));

        JButton btnRefresh = new JButton("Refresh Grafik");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnRefresh.setFocusPainted(false);
        btnRefresh.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshData());

        comboFilterMk.addActionListener(e -> {
            if (comboFilterMk.getSelectedItem() != null) {
                refreshData();
            }
        });

        filterPanel.add(lblFilter);
        filterPanel.add(comboFilterMk);
        filterPanel.add(btnRefresh);
        topBar.add(filterPanel, BorderLayout.EAST);

        // Summary Cards Row
        JPanel summaryPanel = new JPanel(new GridLayout(1, 3, 16, 0));
        summaryPanel.setOpaque(false);

        lblRajinCount = new JLabel("0 Mahasiswa");
        lblCukupCount = new JLabel("0 Mahasiswa");
        lblTidakRajinCount = new JLabel("0 Mahasiswa");

        summaryPanel.add(createSummaryCard("Rajin (>= 75% Hadir)", lblRajinCount, COLOR_RAJIN));
        summaryPanel.add(createSummaryCard("Cukup (50% - 74% Hadir)", lblCukupCount, COLOR_CUKUP));
        summaryPanel.add(createSummaryCard("Tidak Rajin (< 50% Hadir)", lblTidakRajinCount, COLOR_TIDAK_RAJIN));

        JPanel northWrapper = new JPanel(new BorderLayout(0, 14));
        northWrapper.setOpaque(false);
        northWrapper.add(topBar, BorderLayout.NORTH);
        northWrapper.add(summaryPanel, BorderLayout.CENTER);
        add(northWrapper, BorderLayout.NORTH);

        // Chart Area
        chartCanvas = new ChartCanvas();
        JScrollPane scrollPane = new JScrollPane(chartCanvas);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        scrollPane.getViewport().setBackground(Color.WHITE);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Legend
        JPanel legendPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 6));
        legendPanel.setBackground(Color.WHITE);
        legendPanel.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        legendPanel.add(createLegendItem(COLOR_RAJIN, "Rajin: Kehadiran >= 75%"));
        legendPanel.add(createLegendItem(COLOR_CUKUP, "Cukup: Kehadiran 50% - 74%"));
        legendPanel.add(createLegendItem(COLOR_TIDAK_RAJIN, "Tidak Rajin: Kehadiran < 50%"));
        add(legendPanel, BorderLayout.SOUTH);
    }

    public void loadFilterMataKuliah(Map<String, String> mataKuliahMap) {
        FilterItem selected = (FilterItem) comboFilterMk.getSelectedItem();
        String prevCode = selected != null ? selected.code : "ALL";

        comboFilterMk.removeAllItems();
        comboFilterMk.addItem(new FilterItem("ALL", "Semua Mata Kuliah"));
        for (Map.Entry<String, String> entry : mataKuliahMap.entrySet()) {
            comboFilterMk.addItem(new FilterItem(entry.getKey(), entry.getKey() + " - " + entry.getValue()));
        }

        for (int i = 0; i < comboFilterMk.getItemCount(); i++) {
            if (comboFilterMk.getItemAt(i).code.equals(prevCode)) {
                comboFilterMk.setSelectedIndex(i);
                break;
            }
        }
    }

    public void refreshData() {
        FilterItem selected = (FilterItem) comboFilterMk.getSelectedItem();
        String kodeMk = selected != null ? selected.code : "ALL";
        try {
            dataStatistik = dao.getStatistikKehadiran(kodeMk);
            updateSummaryCards();
            chartCanvas.updateData(dataStatistik);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                AbsensiDAO.formatError(ex),
                "Gagal Memuat Grafik",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void updateSummaryCards() {
        int rajin = 0;
        int cukup = 0;
        int tidakRajin = 0;

        for (StatistikKehadiran s : dataStatistik) {
            String kategori = s.getKategori();
            if ("Rajin".equals(kategori)) {
                rajin++;
            } else if ("Cukup".equals(kategori)) {
                cukup++;
            } else {
                tidakRajin++;
            }
        }

        int total = dataStatistik.size();
        lblRajinCount.setText(formatCount(rajin, total));
        lblCukupCount.setText(formatCount(cukup, total));
        lblTidakRajinCount.setText(formatCount(tidakRajin, total));
    }

    private String formatCount(int count, int total) {
        if (total == 0) {
            return "0 Mahasiswa";
        }
        double pct = (count * 100.0) / total;
        return String.format("%d Mahasiswa (%.0f%%)", count, pct);
    }

    private JPanel createSummaryCard(String title, JLabel valueLabel, Color accentColor) {
        JPanel card = new JPanel(new BorderLayout(0, 6));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(4, 1, 1, 1, accentColor),
            new EmptyBorder(12, 16, 12, 16)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblTitle.setForeground(TEXT_MUTED);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valueLabel.setForeground(accentColor);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private JPanel createLegendItem(Color color, String text) {
        JPanel item = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        item.setOpaque(false);

        JPanel box = new JPanel();
        box.setBackground(color);
        box.setPreferredSize(new Dimension(14, 14));

        JLabel lbl = new JLabel(text);
        lbl.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lbl.setForeground(TEXT_DARK);

        item.add(box);
        item.add(lbl);
        return item;
    }

    private static class FilterItem {
        final String code;
        final String label;

        FilterItem(String code, String label) {
            this.code = code;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class ChartCanvas extends JPanel {
        private static final long serialVersionUID = 1L;
        private List<StatistikKehadiran> rows = new ArrayList<>();

        private static final int TOP_PADDING = 38;
        private static final int ROW_HEIGHT = 44;
        private static final int BAR_HEIGHT = 24;
        private static final int LEFT_LABEL_WIDTH = 245;
        private static final int RIGHT_INFO_WIDTH = 235;

        ChartCanvas() {
            setBackground(Color.WHITE);
        }

        void updateData(List<StatistikKehadiran> newRows) {
            this.rows = new ArrayList<>(newRows);
            int preferredHeight = Math.max(320, TOP_PADDING + rows.size() * ROW_HEIGHT + 30);
            setPreferredSize(new Dimension(920, preferredHeight));
            revalidate();
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int width = getWidth();
            int height = getHeight();

            if (rows.isEmpty()) {
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 15));
                g2.setColor(TEXT_MUTED);
                String msg = "Belum ada data absensi tercatat untuk ditampilkan pada grafik.";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(msg, (width - fm.stringWidth(msg)) / 2, Math.max(120, height / 2));
                g2.dispose();
                return;
            }

            int chartStartX = LEFT_LABEL_WIDTH;
            int chartWidth = Math.max(200, width - LEFT_LABEL_WIDTH - RIGHT_INFO_WIDTH);
            int chartBottomY = TOP_PADDING + rows.size() * ROW_HEIGHT;

            // Grid vertikal 0%, 25%, 50%, 75%, 100%
            g2.setFont(new Font("Segoe UI", Font.BOLD, 11));
            int[] ticks = {0, 25, 50, 75, 100};
            for (int tick : ticks) {
                int x = chartStartX + (int) Math.round(chartWidth * (tick / 100.0));
                if (tick == 50 || tick == 75) {
                    g2.setColor(tick == 75 ? new Color(22, 163, 74, 120) : new Color(217, 119, 6, 120));
                    g2.setStroke(new BasicStroke(1.2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL,
                        0, new float[]{4, 4}, 0));
                } else {
                    g2.setColor(new Color(226, 232, 240));
                    g2.setStroke(new BasicStroke(1f));
                }
                g2.drawLine(x, TOP_PADDING - 10, x, chartBottomY);

                g2.setColor(TEXT_MUTED);
                String tickLabel = tick + "%";
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(tickLabel, x - fm.stringWidth(tickLabel) / 2, TOP_PADDING - 16);
            }

            // Gambar tiap baris mahasiswa
            for (int i = 0; i < rows.size(); i++) {
                StatistikKehadiran stat = rows.get(i);
                int rowTop = TOP_PADDING + i * ROW_HEIGHT;
                int barY = rowTop + (ROW_HEIGHT - BAR_HEIGHT) / 2;

                // Zebra striping halus
                if (i % 2 == 1) {
                    g2.setColor(new Color(248, 250, 252));
                    g2.fillRect(10, rowTop, width - 20, ROW_HEIGHT);
                }

                // Nama & NIM di kiri
                g2.setColor(TEXT_DARK);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String displayName = stat.getNama();
                if (displayName.length() > 26) {
                    displayName = displayName.substring(0, 24) + "...";
                }
                g2.drawString(displayName, 18, barY + 11);

                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                g2.drawString(stat.getNim(), 18, barY + 25);

                // Track background 100%
                g2.setColor(new Color(226, 232, 240));
                g2.fill(new RoundRectangle2D.Double(chartStartX, barY, chartWidth, BAR_HEIGHT, 8, 8));

                // Bar persentase kehadiran
                double persen = stat.getPersentaseHadir();
                Color barColor;
                if (persen >= StatistikKehadiran.BATAS_RAJIN) {
                    barColor = COLOR_RAJIN;
                } else if (persen >= StatistikKehadiran.BATAS_CUKUP) {
                    barColor = COLOR_CUKUP;
                } else {
                    barColor = COLOR_TIDAK_RAJIN;
                }

                int filledWidth = (int) Math.round(chartWidth * (persen / 100.0));
                if (filledWidth > 0) {
                    g2.setColor(barColor);
                    g2.fill(new RoundRectangle2D.Double(
                        chartStartX, barY, Math.max(8, filledWidth), BAR_HEIGHT, 8, 8
                    ));
                }

                // Info persentase & status di kanan
                int infoX = chartStartX + chartWidth + 14;
                g2.setColor(barColor);
                g2.setFont(new Font("Segoe UI", Font.BOLD, 12));
                String statusText = String.format("%.0f%% - %s", persen, stat.getKategori());
                g2.drawString(statusText, infoX, barY + 11);

                g2.setColor(TEXT_MUTED);
                g2.setFont(new Font("Segoe UI", Font.PLAIN, 11));
                String detail = String.format(
                    "H:%d  I:%d  S:%d  A:%d  (Total:%d)",
                    stat.getTotalHadir(), stat.getTotalIzin(),
                    stat.getTotalSakit(), stat.getTotalAlpha(), stat.getTotalPertemuan()
                );
                g2.drawString(detail, infoX, barY + 25);
            }

            g2.dispose();
        }
    }
}
