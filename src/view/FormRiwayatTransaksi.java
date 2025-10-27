package view;

import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormRiwayatTransaksi extends JFrame {
    private JTable tableTransaksi, tableDetail;
    private DefaultTableModel tableModelTransaksi, tableModelDetail;
    private JLabel lblTotalHariIni;
    
    public FormRiwayatTransaksi() {
        initComponents();
        loadData();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Riwayat Transaksi Hari Ini");
        setSize(1100, 650);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("RIWAYAT TRANSAKSI HARI INI");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        
        lblTotalHariIni = new JLabel("Total Penjualan: Rp 0");
        lblTotalHariIni.setFont(new Font("Arial", Font.BOLD, 14));
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblTotalHariIni, BorderLayout.EAST);
        
        // Tabel Transaksi
        JPanel transaksiPanel = new JPanel(new BorderLayout());
        transaksiPanel.setBorder(BorderFactory.createTitledBorder("Daftar Transaksi"));
        
        String[] columnsTransaksi = {"No. Transaksi", "Waktu", "Total Item", "Total Bayar", "Customer"};
        tableModelTransaksi = new DefaultTableModel(columnsTransaksi, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableTransaksi = new JTable(tableModelTransaksi);
        tableTransaksi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                loadDetailTransaksi();
            }
        });
        JScrollPane scrollTransaksi = new JScrollPane(tableTransaksi);
        transaksiPanel.add(scrollTransaksi, BorderLayout.CENTER);
        
        // Tabel Detail
        JPanel detailPanel = new JPanel(new BorderLayout());
        detailPanel.setBorder(BorderFactory.createTitledBorder("Detail Item"));
        
        String[] columnsDetail = {"Nama Obat", "Harga", "Jumlah", "Subtotal"};
        tableModelDetail = new DefaultTableModel(columnsDetail, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableDetail = new JTable(tableModelDetail);
        JScrollPane scrollDetail = new JScrollPane(tableDetail);
        detailPanel.add(scrollDetail, BorderLayout.CENTER);
        
        // Split pane
        JSplitPane splitPane = new JSplitPane(JSplitPane.VERTICAL_SPLIT, transaksiPanel, detailPanel);
        splitPane.setResizeWeight(0.6);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void loadData() {
        tableModelTransaksi.setRowCount(0);
        tableModelDetail.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM transaksi WHERE DATE(tanggal_transaksi) = CURDATE() " +
                        "AND user_id = ? ORDER BY tanggal_transaksi DESC";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, SessionManager.getCurrentUserId());
            ResultSet rs = ps.executeQuery();
            
            double totalHariIni = 0;
            
            while (rs.next()) {
                Object[] row = {
                    rs.getString("nomor_transaksi"),
                    rs.getTimestamp("tanggal_transaksi"),
                    rs.getInt("total_item"),
                    String.format("Rp %,.0f", rs.getDouble("total_bayar")),
                    rs.getString("nama_customer")
                };
                tableModelTransaksi.addRow(row);
                totalHariIni += rs.getDouble("total_bayar");
            }
            
            lblTotalHariIni.setText("Total Penjualan: Rp " + String.format("%,.0f", totalHariIni));
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadDetailTransaksi() {
        int selectedRow = tableTransaksi.getSelectedRow();
        if (selectedRow == -1) return;
        
        tableModelDetail.setRowCount(0);
        String nomorTransaksi = (String) tableModelTransaksi.getValueAt(selectedRow, 0);
        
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
}