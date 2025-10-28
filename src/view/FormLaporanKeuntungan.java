package view;

import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;

public class FormLaporanKeuntungan extends JFrame {
    private JTable tableLaporan;
    private DefaultTableModel tableModel;
    private JDateChooser dateFrom, dateTo;
    private JButton btnCari, btnRefresh, btnExport;
    private JComboBox<String> cmbPeriode;
    private JLabel lblTotalPenjualan, lblTotalModalBeli, lblTotalKeuntungan, lblPersentaseProfit;
    private JTextField txtCariObat;
    
    public FormLaporanKeuntungan() {
        initComponents();
        loadData();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Laporan Keuntungan Penjualan");
        setSize(1400, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(22, 160, 133));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("LAPORAN KEUNTUNGAN PENJUALAN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        filterPanel.setBorder(BorderFactory.createTitledBorder("Filter Laporan"));
        
        // Periode
        filterPanel.add(new JLabel("Periode:"));
        cmbPeriode = new JComboBox<>(new String[]{
            "Semua", "Hari Ini", "Minggu Ini", "Bulan Ini", "Custom Range"
        });
        cmbPeriode.addActionListener(e -> {
            String selected = cmbPeriode.getSelectedItem().toString();
            boolean customEnabled = "Custom Range".equals(selected);
            dateFrom.setEnabled(customEnabled);
            dateTo.setEnabled(customEnabled);
            
            if (!customEnabled) {
                loadData();
            }
        });
        filterPanel.add(cmbPeriode);
        
        // Date Range
        filterPanel.add(new JLabel("Dari:"));
        dateFrom = new JDateChooser();
        dateFrom.setPreferredSize(new Dimension(120, 25));
        dateFrom.setEnabled(false);
        filterPanel.add(dateFrom);
        
        filterPanel.add(new JLabel("Sampai:"));
        dateTo = new JDateChooser();
        dateTo.setPreferredSize(new Dimension(120, 25));
        dateTo.setEnabled(false);
        filterPanel.add(dateTo);
        
        // Cari Obat
        filterPanel.add(new JLabel("Cari Obat:"));
        txtCariObat = new JTextField(15);
        filterPanel.add(txtCariObat);
        
        // Buttons
        btnCari = new JButton("Cari");
        btnCari.setBackground(new Color(52, 152, 219));
        btnCari.setForeground(Color.WHITE);
        btnCari.addActionListener(e -> loadData());
        filterPanel.add(btnCari);
        
        btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(new Color(46, 204, 113));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> {
            cmbPeriode.setSelectedIndex(0);
            txtCariObat.setText("");
            dateFrom.setDate(null);
            dateTo.setDate(null);
            loadData();
        });
        filterPanel.add(btnRefresh);
        
        btnExport = new JButton("Export Excel");
        btnExport.setBackground(new Color(39, 174, 96));
        btnExport.setForeground(Color.WHITE);
        btnExport.addActionListener(e -> exportToExcel());
        filterPanel.add(btnExport);
        
        // Summary Panel
        JPanel summaryPanel = new JPanel(new GridLayout(1, 4, 10, 10));
        summaryPanel.setBorder(BorderFactory.createTitledBorder("Ringkasan"));
        summaryPanel.setPreferredSize(new Dimension(0, 100));
        
        summaryPanel.add(createSummaryCard("Total Penjualan", "0", new Color(52, 152, 219)));
        summaryPanel.add(createSummaryCard("Total Modal", "0", new Color(231, 76, 60)));
        summaryPanel.add(createSummaryCard("Total Keuntungan", "0", new Color(46, 204, 113)));
        summaryPanel.add(createSummaryCard("Persentase Profit", "0%", new Color(155, 89, 182)));
        
        // Table
        String[] columns = {
            "ID", "Kode Obat", "Nama Obat", "Qty Terjual", 
            "Harga Beli", "Harga Jual", "Total Modal", "Total Penjualan", 
            "Keuntungan", "Margin (%)"
        };
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableLaporan = new JTable(tableModel);
        tableLaporan.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        // Set column widths
        tableLaporan.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableLaporan.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableLaporan.getColumnModel().getColumn(2).setPreferredWidth(250);
        tableLaporan.getColumnModel().getColumn(3).setPreferredWidth(80);
        tableLaporan.getColumnModel().getColumn(4).setPreferredWidth(100);
        tableLaporan.getColumnModel().getColumn(5).setPreferredWidth(100);
        tableLaporan.getColumnModel().getColumn(6).setPreferredWidth(120);
        tableLaporan.getColumnModel().getColumn(7).setPreferredWidth(120);
        tableLaporan.getColumnModel().getColumn(8).setPreferredWidth(120);
        tableLaporan.getColumnModel().getColumn(9).setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(tableLaporan);
        
        // Layout
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(filterPanel, BorderLayout.NORTH);
        topPanel.add(summaryPanel, BorderLayout.CENTER);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(topPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JPanel createSummaryCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(color);
        card.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
        
        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 12));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 5, 5, 5));
        
        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("Arial", Font.BOLD, 18));
        lblValue.setForeground(Color.WHITE);
        lblValue.setBorder(BorderFactory.createEmptyBorder(5, 5, 10, 5));
        
        // Store labels for later update
        if (title.contains("Penjualan")) {
            lblTotalPenjualan = lblValue;
        } else if (title.contains("Modal")) {
            lblTotalModalBeli = lblValue;
        } else if (title.contains("Keuntungan")) {
            lblTotalKeuntungan = lblValue;
        } else if (title.contains("Persentase")) {
            lblPersentaseProfit = lblValue;
        }
        
        card.add(lblTitle, BorderLayout.NORTH);
        card.add(lblValue, BorderLayout.CENTER);
        
        return card;
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            StringBuilder sql = new StringBuilder(
                "SELECT " +
                "    o.obat_id, " +
                "    o.kode_obat, " +
                "    vol.nama_lengkap AS nama_obat, " +
                "    SUM(dt.jumlah) AS qty_terjual, " +
                "    o.harga_beli, " +
                "    o.harga_jual, " +
                "    (o.harga_beli * SUM(dt.jumlah)) AS total_modal, " +
                "    SUM(dt.subtotal) AS total_penjualan, " +
                "    (SUM(dt.subtotal) - (o.harga_beli * SUM(dt.jumlah))) AS keuntungan, " +
                "    ROUND(((o.harga_jual - o.harga_beli) / o.harga_beli * 100), 2) AS margin_persen " +
                "FROM detail_transaksi dt " +
                "JOIN transaksi t ON dt.transaksi_id = t.transaksi_id " +
                "JOIN obat o ON dt.obat_id = o.obat_id " +
                "JOIN view_obat_lengkap vol ON o.obat_id = vol.obat_id " +
                "WHERE 1=1 "
            );
            
            // Filter berdasarkan periode
            String periode = cmbPeriode.getSelectedItem().toString();
            switch (periode) {
                case "Hari Ini":
                    sql.append("AND DATE(t.tanggal_transaksi) = CURDATE() ");
                    break;
                case "Minggu Ini":
                    sql.append("AND YEARWEEK(t.tanggal_transaksi) = YEARWEEK(CURDATE()) ");
                    break;
                case "Bulan Ini":
                    sql.append("AND MONTH(t.tanggal_transaksi) = MONTH(CURDATE()) ")
                       .append("AND YEAR(t.tanggal_transaksi) = YEAR(CURDATE()) ");
                    break;
                case "Custom Range":
                    if (dateFrom.getDate() != null && dateTo.getDate() != null) {
                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                        sql.append("AND DATE(t.tanggal_transaksi) BETWEEN '")
                           .append(sdf.format(dateFrom.getDate()))
                           .append("' AND '")
                           .append(sdf.format(dateTo.getDate()))
                           .append("' ");
                    }
                    break;
            }
            
            // Filter pencarian obat
            String keyword = txtCariObat.getText().trim();
            if (!keyword.isEmpty()) {
                sql.append("AND (vol.nama_lengkap LIKE ? OR o.kode_obat LIKE ?) ");
            }
            
            sql.append("GROUP BY o.obat_id, o.kode_obat, vol.nama_lengkap, o.harga_beli, o.harga_jual ")
               .append("ORDER BY keuntungan DESC");
            
            PreparedStatement ps = conn.prepareStatement(sql.toString());
            
            if (!keyword.isEmpty()) {
                ps.setString(1, "%" + keyword + "%");
                ps.setString(2, "%" + keyword + "%");
            }
            
            ResultSet rs = ps.executeQuery();
            
            double grandTotalPenjualan = 0;
            double grandTotalModal = 0;
            double grandTotalKeuntungan = 0;
            
            while (rs.next()) {
                int qtyTerjual = rs.getInt("qty_terjual");
                double hargaBeli = rs.getDouble("harga_beli");
                double hargaJual = rs.getDouble("harga_jual");
                double totalModal = rs.getDouble("total_modal");
                double totalPenjualan = rs.getDouble("total_penjualan");
                double keuntungan = rs.getDouble("keuntungan");
                double marginPersen = rs.getDouble("margin_persen");
                
                Object[] row = {
                    rs.getInt("obat_id"),
                    rs.getString("kode_obat"),
                    rs.getString("nama_obat"),
                    qtyTerjual,
                    String.format("Rp %,.0f", hargaBeli),
                    String.format("Rp %,.0f", hargaJual),
                    String.format("Rp %,.0f", totalModal),
                    String.format("Rp %,.0f", totalPenjualan),
                    String.format("Rp %,.0f", keuntungan),
                    String.format("%.2f%%", marginPersen)
                };
                tableModel.addRow(row);
                
                grandTotalPenjualan += totalPenjualan;
                grandTotalModal += totalModal;
                grandTotalKeuntungan += keuntungan;
            }
            
            // Update summary
            lblTotalPenjualan.setText(String.format("Rp %,.0f", grandTotalPenjualan));
            lblTotalModalBeli.setText(String.format("Rp %,.0f", grandTotalModal));
            lblTotalKeuntungan.setText(String.format("Rp %,.0f", grandTotalKeuntungan));
            
            double persentaseProfit = grandTotalModal > 0 
                ? (grandTotalKeuntungan / grandTotalModal * 100) 
                : 0;
            lblPersentaseProfit.setText(String.format("%.2f%%", persentaseProfit));
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void exportToExcel() {
        JOptionPane.showMessageDialog(this, 
            "Fitur export Excel akan segera hadir!\n" +
            "Saat ini Anda bisa copy data dari tabel.", 
            "Info", 
            JOptionPane.INFORMATION_MESSAGE);
        
        // TODO: Implementasi export ke Excel menggunakan Apache POI
        // Untuk saat ini, user bisa copy paste manual dari tabel
    }
}