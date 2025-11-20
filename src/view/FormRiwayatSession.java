package view;

import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;
import javax.swing.table.JTableHeader;

public class FormRiwayatSession extends JFrame {
    private JTable tableSession;
    private DefaultTableModel tableModel;
    private JTextField txtCari;
    private JButton btnCari, btnRefresh, btnDetail;
    private JComboBox<String> cmbFilter;

    public FormRiwayatSession() {
        initComponents();
        loadData();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Riwayat Session Kasir");
        setSize(1250, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());

        // === HEADER ===
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(26, 188, 156));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel lblTitle = new JLabel("📝 RIWAYAT SESSION KASIR");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);

        // === FILTER PANEL ===
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 12));
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)), "Filter & Pencarian"));

        filterPanel.add(new JLabel("Status:"));
        cmbFilter = new JComboBox<>(new String[]{"Semua", "Hari Ini", "Minggu Ini", "Bulan Ini"});
        cmbFilter.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilter.setPreferredSize(new Dimension(120, 30));
        filterPanel.add(cmbFilter);

        filterPanel.add(Box.createHorizontalStrut(15));
        filterPanel.add(new JLabel("Cari Kasir:"));
        txtCari = new JTextField(18);
        txtCari.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtCari.setPreferredSize(new Dimension(0, 30));
        txtCari.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(180, 180, 180)),
            BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        filterPanel.add(txtCari);

        btnCari = createButton("🔍 Cari", new Color(26, 188, 156));
        btnRefresh = createButton("🔄 Refresh", new Color(52, 152, 219));
        btnDetail = createButton("👁 Lihat Detail", new Color(241, 196, 15));

        filterPanel.add(Box.createHorizontalStrut(10));
        filterPanel.add(btnCari);
        filterPanel.add(btnRefresh);
        filterPanel.add(btnDetail);

        // === TABLE ===
        String[] columns = {
            "ID", "Kasir", "Tgl Buka", "Jam Buka", "Modal Awal",
            "Tgl Tutup", "Jam Tutup", "Total Transaksi", "Pendapatan", "Selisih", "Status"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        // ✅ Pastikan tableSession dibuat dulu, baru styling
        tableSession = new JTable(tableModel);
        tableSession.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableSession.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableSession.setRowHeight(30);

        // ✅ Styling header — dipanggil setelah tableSession ada
        JTableHeader header = tableSession.getTableHeader(); // ✅ AMAN
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(240, 242, 245));
        header.setForeground(new Color(52, 58, 64));

        // Kolom width
        tableSession.getColumnModel().getColumn(0).setMinWidth(0);
        tableSession.getColumnModel().getColumn(0).setMaxWidth(1); // hide ID
        tableSession.getColumnModel().getColumn(1).setPreferredWidth(160);
        tableSession.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableSession.getColumnModel().getColumn(3).setPreferredWidth(80);
        tableSession.getColumnModel().getColumn(4).setPreferredWidth(110);
        tableSession.getColumnModel().getColumn(5).setPreferredWidth(90);
        tableSession.getColumnModel().getColumn(6).setPreferredWidth(80);
        tableSession.getColumnModel().getColumn(7).setPreferredWidth(110);
        tableSession.getColumnModel().getColumn(8).setPreferredWidth(110);
        tableSession.getColumnModel().getColumn(9).setPreferredWidth(110);
        tableSession.getColumnModel().getColumn(10).setPreferredWidth(90);

        // Renderer status
        DefaultTableCellRenderer statusRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                String status = value == null ? "" : value.toString();
                if ("Aktif".equals(status)) {
                    c.setBackground(new Color(212, 237, 218));
                    c.setForeground(new Color(40, 167, 69));
                } else if ("Selesai".equals(status)) {
                    c.setBackground(new Color(217, 237, 247));
                    c.setForeground(new Color(49, 117, 172));
                } else {
                    c.setBackground(new Color(253, 247, 236));
                    c.setForeground(new Color(217, 132, 47));
                }
                if (isSelected) {
                    c.setBackground(new Color(200, 220, 240));
                }
                return c;
            }
        };
        tableSession.getColumnModel().getColumn(10).setCellRenderer(statusRenderer);

        JScrollPane scrollPane = new JScrollPane(tableSession);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar Session"));

        // === ACTION LISTENERS ===
        btnCari.addActionListener(e -> loadData());
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            loadData();
        });
        btnDetail.addActionListener(e -> lihatDetail());

        // === LAYOUT ===
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        centerPanel.add(filterPanel, BorderLayout.NORTH);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        add(centerPanel, BorderLayout.CENTER);
    }

    private JButton createButton(String text, Color bgColor) {
        JButton btn = new JButton(text);
        btn.setBackground(bgColor);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setPreferredSize(new Dimension(120, 34));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void loadData() {
        tableModel.setRowCount(0);

        try {
            Connection conn = DatabaseConnection.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT s.*, u.nama_lengkap, " +
                "COALESCE(SUM(t.total_bayar), 0) as total_trx " +
                "FROM session_kasir s " +
                "LEFT JOIN users u ON s.user_id = u.user_id " +
                "LEFT JOIN transaksi t ON t.user_id = s.user_id " +
                "  AND DATE(t.tanggal_transaksi) = s.tanggal_buka " +
                "  AND t.tanggal_transaksi >= s.waktu_buka " +
                "  AND (s.waktu_tutup IS NULL OR t.tanggal_transaksi <= s.waktu_tutup) " +
                "WHERE 1=1 "
            );

            if (SessionManager.isKasir()) {
                sql.append("AND s.user_id = ? ");
            }

            String keyword = txtCari.getText().trim();
            if (!keyword.isEmpty()) {
                sql.append("AND u.nama_lengkap LIKE ? ");
            }

            String filter = cmbFilter.getSelectedItem().toString();
            switch (filter) {
                case "Hari Ini":
                    sql.append("AND s.tanggal_buka = CURDATE() ");
                    break;
                case "Minggu Ini":
                    sql.append("AND YEARWEEK(s.tanggal_buka, 1) = YEARWEEK(CURDATE(), 1) ");
                    break;
                case "Bulan Ini":
                    sql.append("AND MONTH(s.tanggal_buka) = MONTH(CURDATE()) " +
                             "AND YEAR(s.tanggal_buka) = YEAR(CURDATE()) ");
                    break;
            }

            sql.append("GROUP BY s.session_id ORDER BY s.waktu_buka DESC");

            PreparedStatement ps = conn.prepareStatement(sql.toString());
            int paramIndex = 1;

            if (SessionManager.isKasir()) {
                ps.setInt(paramIndex++, SessionManager.getCurrentUserId());
            }
            if (!keyword.isEmpty()) {
                ps.setString(paramIndex++, "%" + keyword + "%");
            }

            ResultSet rs = ps.executeQuery();
            SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy");
            SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm");

            while (rs.next()) {
                Object[] row = new Object[11];
                row[0] = rs.getInt("session_id");
                row[1] = rs.getString("nama_lengkap");
                row[2] = sdfDate.format(rs.getDate("tanggal_buka"));
                row[3] = sdfTime.format(rs.getTime("waktu_buka"));
                row[4] = String.format("Rp %,.0f", rs.getDouble("modal_awal"));

                if (rs.getDate("tanggal_tutup") != null) {
                    row[5] = sdfDate.format(rs.getDate("tanggal_tutup"));
                    row[6] = sdfTime.format(rs.getTime("waktu_tutup"));
                } else {
                    row[5] = "—";
                    row[6] = "—";
                }

                double totalTrx = rs.getDouble("total_trx");
                row[7] = String.format("Rp %,.0f", totalTrx);

                double uangPendapatan = rs.getDouble("uang_pendapatan");
                if (uangPendapatan > 0) {
                    row[8] = String.format("Rp %,.0f", uangPendapatan);
                    double selisih = rs.getDouble("selisih");
                    if (selisih == 0) {
                        row[9] = "✅ Pas";
                    } else if (selisih > 0) {
                        row[9] = "⚠️ Kurang\nRp " + String.format("%,.0f", selisih);
                    } else {
                        row[9] = "⚠️ Lebih\nRp " + String.format("%,.0f", Math.abs(selisih));
                    }
                } else {
                    row[8] = "—";
                    row[9] = "—";
                }

                row[10] = rs.getString("status");
                tableModel.addRow(row);
            }

            rs.close();
            ps.close();

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Gagal memuat data: " + e.getMessage(),
                "Error Database",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    private void lihatDetail() {
        int selectedRow = tableSession.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Pilih session yang ingin dilihat detailnya.",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        int sessionId = (int) tableModel.getValueAt(selectedRow, 0);

        try (Connection conn = DatabaseConnection.getConnection()) {
            // ✅ Kompatibel: cek kedua nilai "KARTU KREDIT" dan "KREDIT"
            String sqlMetode = """
                SELECT 
                    COALESCE(SUM(CASE WHEN t.metode_pembayaran IN ('TUNAI', 'Tunai') THEN t.total_bayar ELSE 0 END), 0) as tunai,
                    COALESCE(SUM(CASE WHEN t.metode_pembayaran IN ('DEBIT', 'Debit') THEN t.total_bayar ELSE 0 END), 0) as debit,
                    COALESCE(SUM(CASE WHEN t.metode_pembayaran IN ('KARTU KREDIT', 'KREDIT', 'Kredit') THEN t.total_bayar ELSE 0 END), 0) as kartu_kredit,
                    COALESCE(SUM(CASE WHEN t.metode_pembayaran IN ('QRIS', 'Qris') THEN t.total_bayar ELSE 0 END), 0) as qris,
                    COALESCE(SUM(CASE WHEN t.metode_pembayaran IN ('TRANSFER', 'Transfer') THEN t.total_bayar ELSE 0 END), 0) as transfer,
                    COUNT(CASE WHEN t.metode_pembayaran IN ('TUNAI', 'Tunai') THEN 1 END) as jml_tunai,
                    COUNT(CASE WHEN t.metode_pembayaran IN ('DEBIT', 'Debit') THEN 1 END) as jml_debit,
                    COUNT(CASE WHEN t.metode_pembayaran IN ('KARTU KREDIT', 'KREDIT', 'Kredit') THEN 1 END) as jml_kartu_kredit,
                    COUNT(CASE WHEN t.metode_pembayaran IN ('QRIS', 'Qris') THEN 1 END) as jml_qris,
                    COUNT(CASE WHEN t.metode_pembayaran IN ('TRANSFER', 'Transfer') THEN 1 END) as jml_transfer
                FROM session_kasir s
                LEFT JOIN transaksi t ON t.user_id = s.user_id
                    AND DATE(t.tanggal_transaksi) = s.tanggal_buka
                    AND t.tanggal_transaksi BETWEEN s.waktu_buka AND COALESCE(s.waktu_tutup, NOW())
                WHERE s.session_id = ?
                """;

            String sqlMain = """
                SELECT s.*, u.nama_lengkap,
                    COALESCE(SUM(t.total_bayar), 0) as total_trx,
                    COUNT(t.transaksi_id) as jumlah_trx
                FROM session_kasir s
                LEFT JOIN users u ON s.user_id = u.user_id
                LEFT JOIN transaksi t ON t.user_id = s.user_id
                    AND DATE(t.tanggal_transaksi) = s.tanggal_buka
                    AND t.tanggal_transaksi >= s.waktu_buka
                    AND (s.waktu_tutup IS NULL OR t.tanggal_transaksi <= s.waktu_tutup)
                WHERE s.session_id = ?
                GROUP BY s.session_id
                """;

            try (PreparedStatement psMetode = conn.prepareStatement(sqlMetode);
                 PreparedStatement psMain = conn.prepareStatement(sqlMain)) {

                psMetode.setInt(1, sessionId);
                psMain.setInt(1, sessionId);

                try (ResultSet rsMetode = psMetode.executeQuery();
                     ResultSet rsMain = psMain.executeQuery()) {

                    if (rsMain.next() && rsMetode.next()) {
                        StringBuilder sb = new StringBuilder();
                        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy HH:mm");

                        sb.append("📋 ID Session         : ").append(sessionId).append("\n");
                        sb.append("👤 Kasir              : ").append(rsMain.getString("nama_lengkap")).append("\n");
                        sb.append("📊 Status             : ").append(rsMain.getString("status")).append("\n\n");

                        sb.append("🚪 DIBUKA PADA        : ").append(sdf.format(rsMain.getTimestamp("waktu_buka"))).append("\n");
                        sb.append("💰 Modal Awal         : Rp ").append(String.format("%,.0f", rsMain.getDouble("modal_awal"))).append("\n\n");

                        double tunai = rsMetode.getDouble("tunai");
                        double debit = rsMetode.getDouble("debit");
                        double kartuKredit = rsMetode.getDouble("kartu_kredit");
                        double qris = rsMetode.getDouble("qris");
                        double transfer = rsMetode.getDouble("transfer");

                        int jmlTunai = rsMetode.getInt("jml_tunai");
                        int jmlDebit = rsMetode.getInt("jml_debit");
                        int jmlKartuKredit = rsMetode.getInt("jml_kartu_kredit");
                        int jmlQris = rsMetode.getInt("jml_qris");
                        int jmlTransfer = rsMetode.getInt("jml_transfer");

                        sb.append("💳 REKAP PEMBAYARAN\n");
                        sb.append("   Tunai       : ").append(String.format("%2d × Rp %,12.0f", jmlTunai, tunai)).append("\n");
                        sb.append("   Debit       : ").append(String.format("%2d × Rp %,12.0f", jmlDebit, debit)).append("\n");
                        sb.append("   Kartu Kredit: ").append(String.format("%2d × Rp %,12.0f", jmlKartuKredit, kartuKredit)).append("\n");
                        sb.append("   QRIS        : ").append(String.format("%2d × Rp %,12.0f", jmlQris, qris)).append("\n");
                        sb.append("   Transfer    : ").append(String.format("%2d × Rp %,12.0f", jmlTransfer, transfer)).append("\n");
                        sb.append("   ───────────────────────────────\n");
                        sb.append("   TOTAL       : ").append(String.format("%2d × Rp %,12.0f", rsMain.getInt("jumlah_trx"), rsMain.getDouble("total_trx"))).append("\n\n");

                        if (rsMain.getTimestamp("waktu_tutup") != null) {
                            sb.append("🔐 DITUTUP PADA       : ").append(sdf.format(rsMain.getTimestamp("waktu_tutup"))).append("\n");
                            sb.append("💵 Uang di Kasir      : Rp ").append(String.format("%,.0f", rsMain.getDouble("uang_pendapatan"))).append("\n");

                            double seharusnya = rsMain.getDouble("modal_awal") + rsMain.getDouble("total_trx");
                            sb.append("🧮 Seharusnya          : Rp ").append(String.format("%,.0f", seharusnya)).append("\n");

                            double selisih = rsMain.getDouble("selisih");
                            if (selisih == 0) {
                                sb.append("⚖️  Selisih             : PAS (Rp 0)\n");
                            } else if (selisih > 0) {
                                sb.append("📉 Selisih              : **KURANG** Rp ").append(String.format("%,.0f", selisih)).append("\n");
                            } else {
                                sb.append("📈 Selisih              : **LEBIH** Rp ").append(String.format("%,.0f", Math.abs(selisih))).append("\n");
                            }
                        } else {
                            sb.append("⏳ SESSION MASIH AKTIF\n");
                        }

                        String catatan = rsMain.getString("catatan");
                        if (catatan != null && !catatan.trim().isEmpty()) {
                            sb.append("\n📝 CATATAN PENUTUPAN\n");
                            sb.append("   ").append(catatan.replaceAll("\\n", "\n   ")).append("\n");
                        }

                        JTextArea txt = new JTextArea(sb.toString());
                        txt.setFont(new Font("Consolas", Font.PLAIN, 12));
                        txt.setEditable(false);
                        txt.setLineWrap(true);
                        txt.setWrapStyleWord(true);
                        txt.setBackground(new Color(248, 250, 252));
                        txt.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));

                        JScrollPane scroll = new JScrollPane(txt);
                        scroll.setPreferredSize(new Dimension(620, 520));

                        JOptionPane.showMessageDialog(this,
                            scroll,
                            "Detail Session #" + sessionId,
                            JOptionPane.PLAIN_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(this,
                            "Session tidak ditemukan.",
                            "Info",
                            JOptionPane.WARNING_MESSAGE);
                    }
                }
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Error membuka detail: " + e.getMessage(),
                "Error",
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}