package view;

import config.DatabaseConnection;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.border.EmptyBorder;

public class FormLaporan extends JFrame {
    private JDateChooser dateDari, dateSampai;
    private JButton btnTampilkan, btnExport;
    private JTable tableLaporan, tableDetail;
    private DefaultTableModel tableModelLaporan, tableModelDetail;
    private JLabel lblTotalTransaksi, lblTotalPendapatan;
    private JLabel lblTunai, lblDebit, lblKredit, lblQris, lblTransfer;
    
    public FormLaporan() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Laporan Transaksi");
        setSize(1400, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        mainPanel.setBackground(new Color(240, 242, 245));
        
        // ===== PANEL FILTER =====
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 2),
            "📅 Filter Laporan",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(52, 152, 219)
        ));
        filterPanel.setBackground(Color.WHITE);
        
        filterPanel.add(new JLabel("Dari Tanggal:"));
        dateDari = new JDateChooser();
        dateDari.setDateFormatString("yyyy-MM-dd");
        dateDari.setPreferredSize(new Dimension(150, 30));
        dateDari.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(dateDari);
        
        filterPanel.add(new JLabel("Sampai Tanggal:"));
        dateSampai = new JDateChooser();
        dateSampai.setDateFormatString("yyyy-MM-dd");
        dateSampai.setPreferredSize(new Dimension(150, 30));
        dateSampai.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        filterPanel.add(dateSampai);
        
        btnTampilkan = new JButton("📊 Tampilkan");
        btnTampilkan.setBackground(new Color(52, 152, 219));
        btnTampilkan.setForeground(Color.WHITE);
        btnTampilkan.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnTampilkan.setFocusPainted(false);
        btnTampilkan.setBorderPainted(false);
        btnTampilkan.setPreferredSize(new Dimension(120, 30));
        btnTampilkan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnTampilkan.addActionListener(e -> loadLaporan());
        filterPanel.add(btnTampilkan);
        
        btnExport = new JButton("📥 Export Excel");
        btnExport.setBackground(new Color(46, 204, 113));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExport.setFocusPainted(false);
        btnExport.setBorderPainted(false);
        btnExport.setPreferredSize(new Dimension(130, 30));
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.addActionListener(e -> exportToExcel());
        filterPanel.add(btnExport);
        
        // ===== PANEL SUMMARY =====
        JPanel summaryPanel = new JPanel(new GridLayout(2, 1, 10, 10));
        summaryPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(46, 204, 113), 2),
            "📈 Ringkasan Transaksi",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 14),
            new Color(46, 204, 113)
        ));
        summaryPanel.setBackground(Color.WHITE);
        
        // Panel Total Transaksi & Pendapatan
        JPanel topSummary = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 10));
        topSummary.setBackground(Color.WHITE);
        
        lblTotalTransaksi = new JLabel("Total Transaksi: 0");
        lblTotalTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalTransaksi.setForeground(new Color(52, 73, 94));
        topSummary.add(lblTotalTransaksi);
        
        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblTotalPendapatan.setForeground(new Color(46, 204, 113));
        topSummary.add(lblTotalPendapatan);
        
        // Panel Metode Pembayaran
        JPanel metodePembayaranPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 5));
        metodePembayaranPanel.setBackground(Color.WHITE);
        metodePembayaranPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(155, 89, 182), 1),
            "💳 Breakdown Metode Pembayaran",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 12),
            new Color(155, 89, 182)
        ));
        
        lblTunai = createMetodeLabel("💵 TUNAI: Rp 0", new Color(46, 204, 113));
        lblDebit = createMetodeLabel("💳 DEBIT: Rp 0", new Color(52, 152, 219));
        lblKredit = createMetodeLabel("💳 KREDIT: Rp 0", new Color(231, 76, 60));
        lblQris = createMetodeLabel("📱 QRIS: Rp 0", new Color(155, 89, 182));
        lblTransfer = createMetodeLabel("🏦 TRANSFER: Rp 0", new Color(241, 196, 15));
        
        metodePembayaranPanel.add(lblTunai);
        metodePembayaranPanel.add(lblDebit);
        metodePembayaranPanel.add(lblKredit);
        metodePembayaranPanel.add(lblQris);
        metodePembayaranPanel.add(lblTransfer);
        
        summaryPanel.add(topSummary);
        summaryPanel.add(metodePembayaranPanel);
        
        // ===== PANEL TOP =====
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        topPanel.setBackground(new Color(240, 242, 245));
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(summaryPanel, BorderLayout.CENTER);
        
        // ===== TABEL LAPORAN TRANSAKSI =====
        JPanel laporanPanel = new JPanel(new BorderLayout());
        laporanPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
            "📋 Daftar Transaksi",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 13)
        ));
        laporanPanel.setBackground(Color.WHITE);
        
        String[] columnsLaporan = {"No. Transaksi", "Tanggal", "Kasir", "Total Item", 
            "Subtotal", "Diskon", "Pajak", "Total Bayar", "Metode", "Customer"};
        tableModelLaporan = new DefaultTableModel(columnsLaporan, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLaporan = new JTable(tableModelLaporan);
        tableLaporan.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableLaporan.setRowHeight(28);
        tableLaporan.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableLaporan.getTableHeader().setBackground(new Color(52, 73, 94));
        tableLaporan.getTableHeader().setForeground(Color.WHITE);
        tableLaporan.setSelectionBackground(new Color(52, 152, 219));
        tableLaporan.setSelectionForeground(Color.WHITE);
        
        // Custom renderer untuk kolom Metode Pembayaran
        tableLaporan.getColumnModel().getColumn(8).setCellRenderer(new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (!isSelected && value != null) {
                    String metode = value.toString();
                    switch (metode) {
                        case "TUNAI":
                            c.setBackground(new Color(212, 237, 218));
                            c.setForeground(new Color(40, 167, 69));
                            break;
                        case "DEBIT":
                            c.setBackground(new Color(209, 236, 241));
                            c.setForeground(new Color(23, 162, 184));
                            break;
                        case "KREDIT":
                            c.setBackground(new Color(248, 215, 218));
                            c.setForeground(new Color(220, 53, 69));
                            break;
                        case "QRIS":
                            c.setBackground(new Color(232, 209, 241));
                            c.setForeground(new Color(155, 89, 182));
                            break;
                        case "TRANSFER":
                            c.setBackground(new Color(255, 243, 205));
                            c.setForeground(new Color(255, 193, 7));
                            break;
                        default:
                            c.setBackground(Color.WHITE);
                            c.setForeground(Color.BLACK);
                    }
                    setHorizontalAlignment(SwingConstants.CENTER);
                    setFont(new Font("Segoe UI", Font.BOLD, 11));
                }
                return c;
            }
        });
        
        tableLaporan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) {
                    loadDetailTransaksi();
                }
            }
        });
        JScrollPane scrollLaporan = new JScrollPane(tableLaporan);
        scrollLaporan.setBorder(null);
        laporanPanel.add(scrollLaporan, BorderLayout.CENTER);
        
        // ===== TABEL DETAIL TRANSAKSI =====
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 73, 94), 2),
            "🔍 Detail Item Transaksi",
            0, 0,
            new Font("Segoe UI", Font.BOLD, 13)
        ));
        detailPanel.setBackground(Color.WHITE);
        
        String[] columnsDetail = {"Nama Obat", "Harga Satuan", "Jumlah", "Subtotal"};
        tableModelDetail = new DefaultTableModel(columnsDetail, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableDetail = new JTable(tableModelDetail);
        tableDetail.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableDetail.setRowHeight(26);
        tableDetail.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tableDetail.getTableHeader().setBackground(new Color(52, 73, 94));
        tableDetail.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollDetail = new JScrollPane(tableDetail);
        scrollDetail.setBorder(null);
        detailPanel.add(scrollDetail, BorderLayout.CENTER);
        
        // ===== SPLIT PANE =====
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, laporanPanel, detailPanel);
        splitPane.setResizeWeight(0.6);
        splitPane.setDividerSize(8);
        splitPane.setBorder(null);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JLabel createMetodeLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(color);
        label.setBorder(new EmptyBorder(5, 10, 5, 10));
        return label;
    }
    
    private void loadLaporan() {
        tableModelLaporan.setRowCount(0);
        tableModelDetail.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT t.*, u.nama_lengkap as kasir " +
                "FROM transaksi t " +
                "JOIN users u ON t.user_id = u.user_id " +
                "WHERE 1=1"
            );
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            if (dateDari.getDate() != null) {
                sql.append(" AND DATE(t.tanggal_transaksi) >= '").append(sdf.format(dateDari.getDate())).append("'");
            }
            
            if (dateSampai.getDate() != null) {
                sql.append(" AND DATE(t.tanggal_transaksi) <= '").append(sdf.format(dateSampai.getDate())).append("'");
            }
            
            sql.append(" ORDER BY t.tanggal_transaksi DESC");
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql.toString());
            
            int totalTransaksi = 0;
            double totalPendapatan = 0;
            double totalTunai = 0, totalDebit = 0, totalKredit = 0, totalQris = 0, totalTransfer = 0;
            
            while (rs.next()) {
                String metode = rs.getString("metode_pembayaran");
                double totalBayar = rs.getDouble("total_bayar");
                
                Object[] row = {
                    rs.getString("nomor_transaksi"),
                    rs.getTimestamp("tanggal_transaksi"),
                    rs.getString("kasir"),
                    rs.getInt("total_item"),
                    String.format("Rp %,.0f", rs.getDouble("subtotal")),
                    String.format("Rp %,.0f", rs.getDouble("diskon")),
                    String.format("Rp %,.0f", rs.getDouble("pajak")),
                    String.format("Rp %,.0f", totalBayar),
                    metode != null ? metode : "TUNAI",
                    rs.getString("nama_customer")
                };
                tableModelLaporan.addRow(row);
                
                totalTransaksi++;
                totalPendapatan += totalBayar;
                
                // Hitung per metode pembayaran
                if (metode != null) {
                    switch (metode) {
                        case "TUNAI":
                            totalTunai += totalBayar;
                            break;
                        case "DEBIT":
                            totalDebit += totalBayar;
                            break;
                        case "KREDIT":
                            totalKredit += totalBayar;
                            break;
                        case "QRIS":
                            totalQris += totalBayar;
                            break;
                        case "TRANSFER":
                            totalTransfer += totalBayar;
                            break;
                    }
                } else {
                    totalTunai += totalBayar; // Default TUNAI untuk data lama
                }
            }
            
            // Update label summary
            lblTotalTransaksi.setText("Total Transaksi: " + totalTransaksi);
            lblTotalPendapatan.setText("Total Pendapatan: Rp " + String.format("%,.0f", totalPendapatan));
            
            // Update breakdown metode pembayaran
            lblTunai.setText(String.format("💵 TUNAI: Rp %,.0f", totalTunai));
            lblDebit.setText(String.format("💳 DEBIT: Rp %,.0f", totalDebit));
            lblKredit.setText(String.format("💳 KREDIT: Rp %,.0f", totalKredit));
            lblQris.setText(String.format("📱 QRIS: Rp %,.0f", totalQris));
            lblTransfer.setText(String.format("🏦 TRANSFER: Rp %,.0f", totalTransfer));
            
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void loadDetailTransaksi() {
        int selectedRow = tableLaporan.getSelectedRow();
        if (selectedRow == -1) return;
        
        tableModelDetail.setRowCount(0);
        String nomorTransaksi = (String) tableModelLaporan.getValueAt(selectedRow, 0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT dt.* FROM detail_transaksi dt " +
                        "JOIN transaksi t ON dt.transaksi_id = t.transaksi_id " +
                        "WHERE t.nomor_transaksi = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nomorTransaksi);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("nama_obat"),
                    String.format("Rp %,.0f", rs.getDouble("harga_satuan")),
                    rs.getInt("jumlah"),
                    String.format("Rp %,.0f", rs.getDouble("subtotal"))
                };
                tableModelDetail.addRow(row);
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void exportToExcel() {
        JOptionPane.showMessageDialog(this, 
            "Fitur export ke Excel dapat diimplementasikan menggunakan Apache POI.\n" +
            "Untuk saat ini, Anda dapat copy data dari tabel dan paste ke Excel.",
            "Info", JOptionPane.INFORMATION_MESSAGE);
    }
}

// Form Stok Obat tetap sama seperti sebelumnya
class FormStokObat extends JFrame {
    private JTable tableStok;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch, btnRefresh;
    private JComboBox<String> cmbFilter;
    
    public FormStokObat() {
        initComponents();
        loadData("");
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Monitoring Stok Obat");
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("MONITORING STOK OBAT");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        // Panel filter & search
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        filterPanel.add(new JLabel("Filter:"));
        cmbFilter = new JComboBox<>(new String[]{"Semua", "Stok Menipis", "Stok Cukup"});
        cmbFilter.addActionListener(e -> filterData());
        filterPanel.add(cmbFilter);
        
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Cari");
        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
        filterPanel.add(new JLabel("Pencarian:"));
        filterPanel.add(txtSearch);
        filterPanel.add(btnSearch);
        
        headerPanel.add(filterPanel, BorderLayout.EAST);
        
        // Tabel
        String[] columns = {"ID", "Kode Obat", "Nama Obat", "Kategori", "Merk", 
            "Stok", "Stok Minimum", "Status", "Kadaluarsa"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableStok = new JTable(tableModel);
        tableStok.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, 
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                String status = table.getValueAt(row, 7).toString();
                if (!isSelected) {
                    if (status.equals("Stok Menipis")) {
                        c.setBackground(new Color(255, 200, 200));
                    } else {
                        c.setBackground(Color.WHITE);
                    }
                }
                return c;
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tableStok);
        
        // Panel tombol
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(new Color(52, 152, 219));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> loadData(""));
        buttonPanel.add(btnRefresh);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));
    }
    
    private void loadData(String search) {
        tableModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM view_obat_lengkap WHERE " +
                        "(kode_obat LIKE ? OR nama_lengkap LIKE ? OR nama_merk LIKE ?)";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            String searchPattern = "%" + search + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("obat_id"),
                    rs.getString("kode_obat"),
                    rs.getString("nama_lengkap"),
                    rs.getString("kategori_penyakit"),
                    rs.getString("nama_merk"),
                    rs.getInt("stok"),
                    rs.getInt("stok_minimum"),
                    rs.getString("status_stok"),
                    rs.getDate("tanggal_kadaluarsa")
                };
                tableModel.addRow(row);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void filterData() {
        String filter = cmbFilter.getSelectedItem().toString();
        tableModel.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM view_obat_lengkap";
            
            if (filter.equals("Stok Menipis")) {
                sql += " WHERE stok <= stok_minimum";
            } else if (filter.equals("Stok Cukup")) {
                sql += " WHERE stok > stok_minimum";
            }
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("obat_id"),
                    rs.getString("kode_obat"),
                    rs.getString("nama_lengkap"),
                    rs.getString("kategori_penyakit"),
                    rs.getString("nama_merk"),
                    rs.getInt("stok"),
                    rs.getInt("stok_minimum"),
                    rs.getString("status_stok"),
                    rs.getDate("tanggal_kadaluarsa")
                };
                tableModel.addRow(row);
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}