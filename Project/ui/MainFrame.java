package Project.ui;

import Project.dao.AbsensiDAO;
import Project.model.Absensi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.io.File;
import java.net.URL;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class MainFrame extends JFrame {
    private static final long serialVersionUID = 1L;

    private static final Color HEADER_NAVY_DARK = new Color(10, 21, 56);
    private static final Color HEADER_INDIGO = new Color(28, 52, 125);
    private static final Color ACCENT_BLUE = new Color(37, 99, 235);
    private static final Color DANGER_RED = new Color(215, 25, 70);
    private static final Color RESET_DARK = new Color(51, 65, 85);
    private static final Color BG_LIGHT = new Color(238, 242, 247);
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color BORDER_COLOR = new Color(186, 198, 214);
    private static final Color ZEBRA_ODD = new Color(241, 245, 249);

    private static final String[] STATUS_LIST = {
        "-- Pilih Status --", "Hadir", "Izin", "Sakit", "Alpha"
    };

    private final AbsensiDAO dao = new AbsensiDAO();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final PanelGrafikKeaktifan panelGrafik;

    private final JComboBox<ComboItem> comboMahasiswa = new JComboBox<>();
    private final JComboBox<ComboItem> comboMataKuliah = new JComboBox<>();
    private final JComboBox<Integer> comboPertemuan = new JComboBox<>();
    private final JTextField textTanggal = new JTextField();
    private final JComboBox<String> comboStatus = new JComboBox<>(STATUS_LIST);
    private final JTextField textKeterangan = new JTextField();
    private final JTextField textCari = new JTextField();
    private final JButton btnSimpan = new JButton("Simpan Absensi");

    private List<Absensi> currentRecords = new ArrayList<>();
    private Integer editingId = null;

    public MainFrame() {
        super("Sistem Absensi & Monitoring Keaktifan Mahasiswa - S1 Sistem Informasi");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1280, 780);
        setLocationRelativeTo(null);

        String[] columns = {
            "ID", "NIM", "Nama Mahasiswa", "Mata Kuliah", "Pert.", "Tanggal", "Status", "Keterangan"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            private static final long serialVersionUID = 1L;
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        panelGrafik = new PanelGrafikKeaktifan(dao);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(BG_LIGHT);
        root.add(createModernHeader(), BorderLayout.NORTH);

        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 14));
        tabbedPane.addTab("  Input & Data Absensi  ", createAbsensiTab());
        tabbedPane.addTab("  Grafik Keaktifan Mahasiswa  ", panelGrafik);
        tabbedPane.addChangeListener(e -> {
            if (tabbedPane.getSelectedIndex() == 1) {
                panelGrafik.refreshData();
            }
        });

        root.add(tabbedPane, BorderLayout.CENTER);
        setContentPane(root);

        initMasterData();
        loadTableData("");
        panelGrafik.refreshData();
    }

    private JPanel createAbsensiTab() {
        JPanel content = new JPanel(new BorderLayout(20, 0));
        content.setBackground(BG_LIGHT);
        content.setBorder(new EmptyBorder(18, 20, 20, 20));
        content.add(createFormPanel(), BorderLayout.WEST);
        content.add(createTablePanel(), BorderLayout.CENTER);
        return content;
    }

    private JPanel createFormPanel() {
        CardPanel card = new CardPanel(ACCENT_BLUE);
        card.setLayout(new BorderLayout());
        card.setPreferredSize(new Dimension(390, 0));

        JLabel title = new JLabel("Form Absensi Pertemuan");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(TEXT_DARK);
        title.setBorder(new EmptyBorder(4, 0, 14, 0));
        card.add(title, BorderLayout.NORTH);

        JPanel fields = new JPanel();
        fields.setLayout(new BoxLayout(fields, BoxLayout.Y_AXIS));
        fields.setOpaque(false);

        for (int i = 1; i <= 16; i++) {
            comboPertemuan.addItem(i);
        }
        textTanggal.setText(LocalDate.now().toString());

        styleInput(comboMahasiswa);
        styleInput(comboMataKuliah);
        styleInput(comboPertemuan);
        styleInput(textTanggal);
        styleInput(comboStatus);
        styleInput(textKeterangan);

        addFieldGroup(fields, "Mahasiswa (NIM - Nama)", comboMahasiswa);
        addFieldGroup(fields, "Mata Kuliah", comboMataKuliah);
        addFieldGroup(fields, "Pertemuan Ke- (1 s/d 16)", comboPertemuan);
        addFieldGroup(fields, "Tanggal (YYYY-MM-DD)", textTanggal);
        addFieldGroup(fields, "Status Kehadiran", comboStatus);
        addFieldGroup(fields, "Keterangan (Opsional)", textKeterangan);

        JLabel hint = new JLabel("Tips: Klik baris pada tabel di kanan untuk mengedit data.");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(100, 116, 139));
        hint.setAlignmentX(Component.LEFT_ALIGNMENT);
        fields.add(hint);

        card.add(fields, BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        btnPanel.setOpaque(false);
        btnPanel.setBorder(new EmptyBorder(14, 0, 2, 0));

        styleButton(btnSimpan, ACCENT_BLUE);
        JButton btnReset = new JButton("Reset Form");
        styleButton(btnReset, RESET_DARK);

        btnSimpan.addActionListener(e -> handleSave());
        btnReset.addActionListener(e -> resetForm());

        btnPanel.add(btnSimpan);
        btnPanel.add(btnReset);
        card.add(btnPanel, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createTablePanel() {
        CardPanel card = new CardPanel(DANGER_RED);
        card.setLayout(new BorderLayout(0, 14));

        JPanel topBar = new JPanel(new BorderLayout(10, 0));
        topBar.setOpaque(false);

        JLabel title = new JLabel("Riwayat Absensi Kelas SI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 18));
        title.setForeground(HEADER_NAVY_DARK);
        topBar.add(title, BorderLayout.WEST);

        JPanel actionRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionRight.setOpaque(false);

        textCari.setPreferredSize(new Dimension(210, 36));
        textCari.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textCari.setToolTipText("Cari NIM, Nama, Mata Kuliah, atau Status...");
        textCari.addActionListener(e -> loadTableData(textCari.getText()));

        JButton btnCari = new JButton("Cari");
        styleButton(btnCari, ACCENT_BLUE);
        btnCari.setPreferredSize(new Dimension(80, 36));
        btnCari.addActionListener(e -> loadTableData(textCari.getText()));

        JButton btnHapus = new JButton("Hapus");
        styleButton(btnHapus, DANGER_RED);
        btnHapus.setPreferredSize(new Dimension(95, 36));
        btnHapus.addActionListener(e -> handleDelete());

        actionRight.add(textCari);
        actionRight.add(btnCari);
        actionRight.add(btnHapus);
        topBar.add(actionRight, BorderLayout.EAST);
        card.add(topBar, BorderLayout.NORTH);

        table.setRowHeight(36);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setFillsViewportHeight(true);
        table.setGridColor(new Color(203, 213, 225));

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 13));
        header.setBackground(new Color(226, 232, 240));
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(0, 40));
        header.setReorderingAllowed(false);

        TableColumnModel cols = table.getColumnModel();
        int[] widths = {42, 95, 165, 175, 48, 92, 72, 130};
        for (int i = 0; i < widths.length; i++) {
            cols.getColumn(i).setPreferredWidth(widths[i]);
        }

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            private static final long serialVersionUID = 1L;
            @Override
            public Component getTableCellRendererComponent(
                    JTable src, Object value, boolean selected, boolean focused, int row, int col) {
                Component c = super.getTableCellRendererComponent(src, value, selected, focused, row, col);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                if (!selected) {
                    c.setBackground(row % 2 == 0 ? Color.WHITE : ZEBRA_ODD);
                    c.setForeground(TEXT_DARK);
                    if (col == 6 && value != null) {
                        String st = value.toString();
                        c.setFont(c.getFont().deriveFont(Font.BOLD));
                        if ("Hadir".equals(st)) {
                            c.setForeground(new Color(22, 163, 74));
                        } else if ("Izin".equals(st)) {
                            c.setForeground(new Color(37, 99, 235));
                        } else if ("Sakit".equals(st)) {
                            c.setForeground(new Color(217, 119, 6));
                        } else if ("Alpha".equals(st)) {
                            c.setForeground(new Color(220, 38, 38));
                        }
                    }
                }
                return c;
            }
        };
        for (int i = 0; i < table.getColumnCount(); i++) {
            cols.getColumn(i).setCellRenderer(cellRenderer);
        }

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                populateFormFromSelection();
            }
        });

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));
        card.add(scrollPane, BorderLayout.CENTER);
        return card;
    }

    private void initMasterData() {
        comboMahasiswa.removeAllItems();
        comboMahasiswa.addItem(new ComboItem("", "-- Pilih Mahasiswa --"));

        comboMataKuliah.removeAllItems();
        comboMataKuliah.addItem(new ComboItem("", "-- Pilih Mata Kuliah --"));

        try {
            Map<String, String> mhsMap = dao.findAllMahasiswa();
            for (Map.Entry<String, String> entry : mhsMap.entrySet()) {
                comboMahasiswa.addItem(new ComboItem(entry.getKey(), entry.getKey() + " - " + entry.getValue()));
            }

            Map<String, String> mkMap = dao.findAllMataKuliah();
            for (Map.Entry<String, String> entry : mkMap.entrySet()) {
                comboMataKuliah.addItem(new ComboItem(entry.getKey(), entry.getKey() + " - " + entry.getValue()));
            }
            panelGrafik.loadFilterMataKuliah(mkMap);
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                AbsensiDAO.formatError(ex),
                "Gagal Memuat Master Data",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void loadTableData(String keyword) {
        try {
            currentRecords = dao.findAll(keyword);
            tableModel.setRowCount(0);
            for (Absensi a : currentRecords) {
                tableModel.addRow(new Object[]{
                    a.getIdAbsensi(),
                    a.getNim(),
                    a.getNamaMahasiswa(),
                    a.getNamaMk(),
                    a.getPertemuanKe(),
                    a.getTanggal() != null ? a.getTanggal().toString() : "",
                    a.getStatus(),
                    a.getKeterangan()
                });
            }
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                AbsensiDAO.formatError(ex),
                "Gagal Memuat Data Absensi",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void populateFormFromSelection() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRecords.size()) {
            return;
        }
        Absensi selected = currentRecords.get(row);
        editingId = selected.getIdAbsensi();

        selectComboByKey(comboMahasiswa, selected.getNim());
        selectComboByKey(comboMataKuliah, selected.getKodeMk());
        comboPertemuan.setSelectedItem(selected.getPertemuanKe());
        textTanggal.setText(selected.getTanggal() != null ? selected.getTanggal().toString() : LocalDate.now().toString());
        comboStatus.setSelectedItem(selected.getStatus());
        textKeterangan.setText(selected.getKeterangan());
        btnSimpan.setText("Update Absensi");
    }

    private void handleSave() {
        ComboItem mhs = (ComboItem) comboMahasiswa.getSelectedItem();
        ComboItem mk = (ComboItem) comboMataKuliah.getSelectedItem();
        if (mhs == null || mhs.key.isEmpty() || mk == null || mk.key.isEmpty() || comboStatus.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih Mahasiswa, Mata Kuliah, dan Status Kehadiran terlebih dahulu!",
                "Validasi Input",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        LocalDate tanggal;
        try {
            tanggal = LocalDate.parse(textTanggal.getText().trim());
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                this,
                "Format tanggal tidak valid. Gunakan format YYYY-MM-DD (contoh: 2026-12-05).",
                "Validasi Tanggal",
                JOptionPane.ERROR_MESSAGE
            );
            return;
        }

        int pertemuan = (Integer) comboPertemuan.getSelectedItem();
        String status = (String) comboStatus.getSelectedItem();
        String keterangan = textKeterangan.getText().trim();

        Absensi data = new Absensi(mhs.key, mk.key, pertemuan, tanggal, status, keterangan);

        try {
            if (editingId != null) {
                data.setIdAbsensi(editingId);
                dao.updateById(data);
                JOptionPane.showMessageDialog(this, "Data absensi berhasil diperbarui!");
            } else if (dao.existsSession(mhs.key, mk.key, pertemuan)) {
                int confirm = JOptionPane.showConfirmDialog(
                    this,
                    "Absensi mahasiswa ini pada mata kuliah & pertemuan ke-" + pertemuan
                        + " sudah ada.\nApakah ingin memperbarui status kehadirannya?",
                    "Data Duplikat Ditemukan",
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.QUESTION_MESSAGE
                );
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
                dao.updateBySession(data);
                JOptionPane.showMessageDialog(this, "Status absensi berhasil diperbarui!");
            } else {
                dao.insert(data);
                JOptionPane.showMessageDialog(this, "Data absensi berhasil disimpan!");
            }

            resetForm();
            loadTableData(textCari.getText());
            panelGrafik.refreshData();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                AbsensiDAO.formatError(ex),
                "Error Database",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void handleDelete() {
        int row = table.getSelectedRow();
        if (row < 0 || row >= currentRecords.size()) {
            JOptionPane.showMessageDialog(
                this,
                "Pilih baris absensi yang ingin dihapus terlebih dahulu!",
                "Peringatan",
                JOptionPane.WARNING_MESSAGE
            );
            return;
        }

        Absensi target = currentRecords.get(row);
        int confirm = JOptionPane.showConfirmDialog(
            this,
            "Hapus absensi \"" + target.getNamaMahasiswa() + "\" (" + target.getNamaMk()
                + ", Pertemuan " + target.getPertemuanKe() + ")?",
            "Konfirmasi Hapus",
            JOptionPane.YES_NO_OPTION,
            JOptionPane.WARNING_MESSAGE
        );
        if (confirm != JOptionPane.YES_OPTION) {
            return;
        }

        try {
            dao.delete(target.getIdAbsensi());
            resetForm();
            loadTableData(textCari.getText());
            panelGrafik.refreshData();
            JOptionPane.showMessageDialog(this, "Data absensi berhasil dihapus!");
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(
                this,
                AbsensiDAO.formatError(ex),
                "Error Hapus Data",
                JOptionPane.ERROR_MESSAGE
            );
        }
    }

    private void resetForm() {
        editingId = null;
        if (comboMahasiswa.getItemCount() > 0) comboMahasiswa.setSelectedIndex(0);
        if (comboMataKuliah.getItemCount() > 0) comboMataKuliah.setSelectedIndex(0);
        comboPertemuan.setSelectedIndex(0);
        textTanggal.setText(LocalDate.now().toString());
        comboStatus.setSelectedIndex(0);
        textKeterangan.setText("");
        btnSimpan.setText("Simpan Absensi");
        table.clearSelection();
    }

    private void selectComboByKey(JComboBox<ComboItem> combo, String key) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            if (combo.getItemAt(i).key.equals(key)) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private JPanel createModernHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                int h = getHeight();
                g2.setPaint(new GradientPaint(0, 0, HEADER_NAVY_DARK, w, h, HEADER_INDIGO));
                g2.fillRect(0, 0, w, h);

                g2.setColor(new Color(255, 255, 255, 14));
                g2.fillPolygon(new int[]{w - 580, w - 360, w - 470}, new int[]{0, 0, h}, 3);
                g2.setColor(new Color(59, 130, 246, 28));
                g2.fillPolygon(new int[]{w - 280, w, w - 120}, new int[]{h, 0, h}, 3);
                g2.dispose();
            }
        };
        header.setBorder(new EmptyBorder(14, 24, 14, 24));

        JPanel branding = new JPanel(new BorderLayout(16, 0));
        branding.setOpaque(false);
        branding.add(createHeaderLogoLabel(), BorderLayout.WEST);

        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(new BoxLayout(titlePanel, BoxLayout.Y_AXIS));

        JLabel title = new JLabel("UNIVERSITAS HASYIM ASY'ARI");
        title.setFont(new Font("Segoe UI", Font.BOLD, 21));
        title.setForeground(Color.WHITE);

        JLabel subtitle = new JLabel("Sistem Absensi & Grafik Keaktifan Mahasiswa — S1 Sistem Informasi Semester III");
        subtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        subtitle.setForeground(new Color(203, 213, 225));

        titlePanel.add(Box.createVerticalStrut(6));
        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(4));
        titlePanel.add(subtitle);

        branding.add(titlePanel, BorderLayout.CENTER);
        header.add(branding, BorderLayout.WEST);

        JPanel container = new JPanel(new BorderLayout());
        container.add(header, BorderLayout.CENTER);

        JPanel goldAccent = new JPanel() {
            private static final long serialVersionUID = 1L;
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                LinearGradientPaint goldGrad = new LinearGradientPaint(
                    0, 0, Math.max(1, getWidth()), 0,
                    new float[]{0.0f, 0.5f, 1.0f},
                    new Color[]{
                        new Color(161, 120, 28),
                        new Color(254, 240, 138),
                        new Color(161, 120, 28)
                    }
                );
                g2.setPaint(goldGrad);
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.dispose();
            }
        };
        goldAccent.setPreferredSize(new Dimension(0, 4));
        container.add(goldAccent, BorderLayout.SOUTH);
        return container;
    }

    private JLabel createHeaderLogoLabel() {
        JLabel logo = new JLabel();
        logo.setPreferredSize(new Dimension(64, 64));
        logo.setHorizontalAlignment(SwingConstants.CENTER);
        ImageIcon icon = loadHeaderLogo();
        if (icon != null) {
            Image scaled = icon.getImage().getScaledInstance(60, 60, Image.SCALE_SMOOTH);
            logo.setIcon(new ImageIcon(scaled));
        } else {
            logo.setText("UNH");
            logo.setFont(new Font("Segoe UI", Font.BOLD, 18));
            logo.setForeground(Color.WHITE);
        }
        return logo;
    }

    private ImageIcon loadHeaderLogo() {
        String[] resourcePaths = {"/logo-unhasy.png", "/asset/logo-unhasy.png", "/Pertemuan03/logo-unhasy.png"};
        for (String path : resourcePaths) {
            URL res = MainFrame.class.getResource(path);
            if (res != null) {
                return new ImageIcon(res);
            }
        }
        File[] filePaths = {
            new File("Pertemuan03/logo-unhasy.png"),
            new File("LOGO UNHASY.png"),
            new File("logo-unhasy.png")
        };
        for (File f : filePaths) {
            if (f.isFile()) {
                return new ImageIcon(f.getAbsolutePath());
            }
        }
        return null;
    }

    private void addFieldGroup(JPanel panel, String labelText, JComponent field) {
        JLabel label = new JLabel(labelText);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(TEXT_DARK);
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        field.setAlignmentX(Component.LEFT_ALIGNMENT);

        panel.add(label);
        panel.add(Box.createVerticalStrut(5));
        panel.add(field);
        panel.add(Box.createVerticalStrut(12));
    }

    private void styleInput(JComponent comp) {
        comp.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comp.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        comp.setPreferredSize(new Dimension(330, 36));
    }

    private void styleButton(JButton btn, Color bg) {
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(0, 38));
        btn.setUI(new javax.swing.plaf.basic.BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                JButton b = (JButton) c;
                g2.setColor(b.getModel().isPressed() ? bg.darker() : bg);
                g2.fill(new RoundRectangle2D.Double(0, 0, c.getWidth(), c.getHeight(), 10, 10));
                g2.dispose();
                super.paint(g, c);
            }
        });
    }

    private static class ComboItem {
        final String key;
        final String label;

        ComboItem(String key, String label) {
            this.key = key;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class CardPanel extends JPanel {
        private static final long serialVersionUID = 1L;
        private final Color accentColor;

        CardPanel(Color accentColor) {
            this.accentColor = accentColor;
            setOpaque(false);
            setBorder(new EmptyBorder(18, 18, 18, 18));
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();
            g2.setColor(Color.WHITE);
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 14, 14));
            g2.setColor(accentColor);
            g2.fill(new RoundRectangle2D.Double(1, 1, w - 3, 7, 10, 10));
            g2.setColor(BORDER_COLOR);
            g2.draw(new RoundRectangle2D.Double(1, 1, w - 3, h - 3, 14, 14));
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }
        SwingUtilities.invokeLater(() -> new MainFrame().setVisible(true));
    }
}
