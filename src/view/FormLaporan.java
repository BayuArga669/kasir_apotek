package view;

import config.DatabaseConnection;
import com.toedter.calendar.JDateChooser;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormLaporan extends JFrame {
    private JDateChooser dateDari, dateSampai;
    private JButton btnTampilkan, btnExport;
    private JTable tableLaporan, tableDetail;
    private DefaultTableModel tableModelLaporan, tableModelDetail;
    private JLabel lblTotalTransaksi, lblTotalPendapatan;
    
    public FormLaporan() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Laporan Transaksi");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel Filter
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Laporan"));
        
        filterPanel.add(new JLabel("Dari Tanggal:"));
        dateDari = new JDateChooser();
        dateDari.setDateFormatString("yyyy-MM-dd");
        dateDari.setPreferredSize(new Dimension(150, 25));
        filterPanel.add(dateDari);
        
        filterPanel.add(new JLabel("Sampai Tanggal:"));
        dateSampai = new JDateChooser();
        dateSampai.setDateFormatString("yyyy-MM-dd");
        dateSampai.setPreferredSize(new Dimension(150, 25));
        filterPanel.add(dateSampai);
        
        btnTampilkan = new JButton("Tampilkan");
        btnTampilkan.setBackground(new Color(52, 152, 219));
        btnTampilkan.setForeground(Color.WHITE);
        btnTampilkan.addActionListener(e -> loadLaporan());
        filterPanel.add(btnTampilkan);
        
        btnExport = new JButton("Export Excel");
        btnExport.setBackground(new Color(46, 204, 113));
        btnExport.setForeground(Color.WHITE);
        btnExport.addActionListener(e -> exportToExcel());
        filterPanel.add(btnExport);
        
        // Panel Summary
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 10));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Ringkasan"));
        
        lblTotalTransaksi = new JLabel("Total Transaksi: 0");
        lblTotalTransaksi.setFont(new Font("Arial", Font.BOLD, 14));
        summaryPanel.add(lblTotalTransaksi);
        
        lblTotalPendapatan = new JLabel("Total Pendapatan: Rp 0");
        lblTotalPendapatan.setFont(new Font("Arial", Font.BOLD, 14));
        summaryPanel.add(lblTotalPendapatan);
        
        // Panel Top
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(summaryPanel, BorderLayout.CENTER);
        
        // Tabel Laporan Transaksi
        JPanel laporanPanel = new JPanel(new BorderLayout());
        laporanPanel.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi"));
        
        String[] columnsLaporan = {"No. Transaksi", "Tanggal", "Kasir", "Total Item", 
            "Subtotal", "Diskon", "Pajak", "Total Bayar", "Customer"};
        tableModelLaporan = new DefaultTableModel(columnsLaporan, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLaporan = new JTable(tableModelLaporan);
        tableLaporan.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) {
                    loadDetailTransaksi();
                }
            }
        });
        JScrollPane scrollLaporan = new JScrollPane(tableLaporan);
        laporanPanel.add(scrollLaporan, BorderLayout.CENTER);
        
        // Tabel Detail Transaksi
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Detail Transaksi"));
        
        String[] columnsDetail = {"Nama Obat", "Harga Satuan", "Jumlah", "Subtotal"};
        tableModelDetail = new DefaultTableModel(columnsDetail, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableDetail = new JTable(tableModelDetail);
        JScrollPane scrollDetail = new JScrollPane(tableDetail);
        detailPanel.add(scrollDetail, BorderLayout.CENTER);
        
        // Split pane untuk tabel
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, laporanPanel, detailPanel);
        splitPane.setResizeWeight(0.6);
        
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void loadLaporan() {
        tableModelLaporan.setRowCount(0);
        tableModelDetail.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            StringBuilder sql = new StringBuilder("SELECT * FROM view_laporan_transaksi WHERE 1=1");
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            if (dateDari.getDate() != null) {
                sql.append(" AND DATE(tanggal_transaksi) >= '").append(sdf.format(dateDari.getDate())).append("'");
            }
            
            if (dateSampai.getDate() != null) {
                sql.append(" AND DATE(tanggal_transaksi) <= '").append(sdf.format(dateSampai.getDate())).append("'");
            }
            
            sql.append(" ORDER BY tanggal_transaksi DESC");
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql.toString());
            
            int totalTransaksi = 0;
            double totalPendapatan = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("nomor_transaksi"),
                    rs.getTimestamp("tanggal_transaksi"),
                    rs.getString("kasir"),
                    rs.getInt("total_item"),
                    String.format("Rp %,.0f", rs.getDouble("subtotal")),
                    String.format("Rp %,.0f", rs.getDouble("diskon")),
                    String.format("Rp %,.0f", rs.getDouble("pajak")),
                    String.format("Rp %,.0f", rs.getDouble("total_bayar")),
                    rs.getString("nama_customer")
                };
                tableModelLaporan.addRow(row);
                totalTransaksi++;
                totalPendapatan += rs.getDouble("total_bayar");
            }
            
            lblTotalTransaksi.setText("Total Transaksi: " + totalTransaksi);
            lblTotalPendapatan.setText("Total Pendapatan: Rp " + String.format("%,.0f", totalPendapatan));
            
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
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

// Form Stok Obat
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