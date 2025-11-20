package view;

import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.text.SimpleDateFormat;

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
        setSize(1200, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("RIWAYAT SESSION KASIR");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        // Filter Panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        
        filterPanel.add(new JLabel("Filter:"));
        cmbFilter = new JComboBox<>(new String[]{"Semua", "Hari Ini", "Minggu Ini", "Bulan Ini"});
        filterPanel.add(cmbFilter);
        
        filterPanel.add(new JLabel("Cari Kasir:"));
        txtCari = new JTextField(15);
        filterPanel.add(txtCari);
        
        btnCari = new JButton("Cari");
        btnCari.setBackground(new Color(52, 152, 219));
        btnCari.setForeground(Color.WHITE);
        btnCari.addActionListener(e -> loadData());
        filterPanel.add(btnCari);
        
        btnRefresh = new JButton("Refresh");
        btnRefresh.setBackground(new Color(46, 204, 113));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.addActionListener(e -> {
            txtCari.setText("");
            cmbFilter.setSelectedIndex(0);
            loadData();
        });
        filterPanel.add(btnRefresh);
        
        btnDetail = new JButton("Lihat Detail");
        btnDetail.setBackground(new Color(241, 196, 15));
        btnDetail.setForeground(Color.WHITE);
        btnDetail.addActionListener(e -> lihatDetail());
        filterPanel.add(btnDetail);
        
        // Table
        String[] columns = {"ID", "Kasir", "Tanggal Buka", "Waktu Buka", "Modal Awal", 
            "Tanggal Tutup", "Waktu Tutup", "Total Transaksi", "Uang Pendapatan", "Selisih", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableSession = new JTable(tableModel);
        tableSession.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableSession.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        
        // Set column widths
        tableSession.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableSession.getColumnModel().getColumn(1).setPreferredWidth(150);
        tableSession.getColumnModel().getColumn(2).setPreferredWidth(100);
        tableSession.getColumnModel().getColumn(3).setPreferredWidth(100);
        tableSession.getColumnModel().getColumn(4).setPreferredWidth(120);
        tableSession.getColumnModel().getColumn(5).setPreferredWidth(100);
        tableSession.getColumnModel().getColumn(6).setPreferredWidth(100);
        tableSession.getColumnModel().getColumn(7).setPreferredWidth(120);
        tableSession.getColumnModel().getColumn(8).setPreferredWidth(120);
        tableSession.getColumnModel().getColumn(9).setPreferredWidth(120);
        tableSession.getColumnModel().getColumn(10).setPreferredWidth(80);
        
        JScrollPane scrollPane = new JScrollPane(tableSession);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(filterPanel, BorderLayout.CENTER);
        mainPanel.add(scrollPane, BorderLayout.SOUTH);
        
        add(mainPanel);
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
                "AND DATE(t.tanggal_transaksi) = s.tanggal_buka " +
                "AND t.tanggal_transaksi >= s.waktu_buka " +
                "AND (s.waktu_tutup IS NULL OR t.tanggal_transaksi <= s.waktu_tutup) " +
                "WHERE 1=1 "
            );
            
            // Filter berdasarkan role
            if (SessionManager.isKasir()) {
                sql.append("AND s.user_id = ? ");
            }
            
            // Filter pencarian
            String keyword = txtCari.getText().trim();
            if (!keyword.isEmpty()) {
                sql.append("AND u.nama_lengkap LIKE ? ");
            }
            
            // Filter tanggal
            String filter = cmbFilter.getSelectedItem().toString();
            switch (filter) {
                case "Hari Ini":
                    sql.append("AND s.tanggal_buka = CURDATE() ");
                    break;
                case "Minggu Ini":
                    sql.append("AND YEARWEEK(s.tanggal_buka) = YEARWEEK(CURDATE()) ");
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
            SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm:ss");
            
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
                    row[5] = "-";
                    row[6] = "-";
                }
                
                row[7] = String.format("Rp %,.0f", rs.getDouble("total_trx"));
                
                if (rs.getDouble("uang_pendapatan") > 0) {
                    row[8] = String.format("Rp %,.0f", rs.getDouble("uang_pendapatan"));
                    
                    double selisih = rs.getDouble("selisih");
                    if (selisih == 0) {
                        row[9] = "Pas";
                    } else if (selisih > 0) {
                        row[9] = String.format("Kurang Rp %,.0f", selisih);
                    } else {
                        row[9] = String.format("Lebih Rp %,.0f", Math.abs(selisih));
                    }
                } else {
                    row[8] = "-";
                    row[9] = "-";
                }
                
                row[10] = rs.getString("status");
                
                tableModel.addRow(row);
            }
            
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
    
    private void lihatDetail() {
        int selectedRow = tableSession.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Pilih session yang akan dilihat!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int sessionId = (int) tableModel.getValueAt(selectedRow, 0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Query untuk data session dan total transaksi
            String sql = "SELECT s.*, u.nama_lengkap, " +
                        "COALESCE(SUM(t.total_bayar), 0) as total_trx, " +
                        "COUNT(t.transaksi_id) as jumlah_trx " +
                        "FROM session_kasir s " +
                        "LEFT JOIN users u ON s.user_id = u.user_id " +
                        "LEFT JOIN transaksi t ON t.user_id = s.user_id " +
                        "AND DATE(t.tanggal_transaksi) = s.tanggal_buka " +
                        "AND t.tanggal_transaksi >= s.waktu_buka " +
                        "AND (s.waktu_tutup IS NULL OR t.tanggal_transaksi <= s.waktu_tutup) " +
                        "WHERE s.session_id = ? " +
                        "GROUP BY s.session_id";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, sessionId);
            ResultSet rs = ps.executeQuery();
            
            // Query untuk detail pembayaran per metode
            // Ganti 'metode_pembayaran' dengan nama kolom yang sesuai di database Anda
            String sqlMetode = "SELECT " +
                        "COALESCE(SUM(CASE WHEN t.metode_pembayaran = 'Tunai' THEN t.total_bayar ELSE 0 END), 0) as tunai, " +
                        "COALESCE(SUM(CASE WHEN t.metode_pembayaran = 'Debit' THEN t.total_bayar ELSE 0 END), 0) as debit, " +
                        "COALESCE(SUM(CASE WHEN t.metode_pembayaran = 'Kredit' THEN t.total_bayar ELSE 0 END), 0) as kredit, " +
                        "COALESCE(SUM(CASE WHEN t.metode_pembayaran = 'QRIS' THEN t.total_bayar ELSE 0 END), 0) as qris, " +
                        "COALESCE(SUM(CASE WHEN t.metode_pembayaran = 'Transfer' THEN t.total_bayar ELSE 0 END), 0) as transfer, " +
                        "COUNT(CASE WHEN t.metode_pembayaran = 'Tunai' THEN 1 END) as jml_tunai, " +
                        "COUNT(CASE WHEN t.metode_pembayaran = 'Debit' THEN 1 END) as jml_debit, " +
                        "COUNT(CASE WHEN t.metode_pembayaran = 'Kredit' THEN 1 END) as jml_kredit, " +
                        "COUNT(CASE WHEN t.metode_pembayaran = 'QRIS' THEN 1 END) as jml_qris, " +
                        "COUNT(CASE WHEN t.metode_pembayaran = 'Transfer' THEN 1 END) as jml_transfer " +
                        "FROM session_kasir s " +
                        "LEFT JOIN transaksi t ON t.user_id = s.user_id " +
                        "AND DATE(t.tanggal_transaksi) = s.tanggal_buka " +
                        "AND t.tanggal_transaksi >= s.waktu_buka " +
                        "AND (s.waktu_tutup IS NULL OR t.tanggal_transaksi <= s.waktu_tutup) " +
                        "WHERE s.session_id = ?";
            PreparedStatement psMetode = conn.prepareStatement(sqlMetode);
            psMetode.setInt(1, sessionId);
            ResultSet rsMetode = psMetode.executeQuery();
            
            if (rs.next() && rsMetode.next()) {
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                
                StringBuilder detail = new StringBuilder();
                detail.append("=== DETAIL SESSION ===\n\n");
                detail.append("ID Session: ").append(rs.getInt("session_id")).append("\n");
                detail.append("Kasir: ").append(rs.getString("nama_lengkap")).append("\n");
                detail.append("Status: ").append(rs.getString("status")).append("\n\n");
                
                detail.append("=== PEMBUKAAN ===\n");
                detail.append("Waktu Buka: ").append(sdf.format(rs.getTimestamp("waktu_buka"))).append("\n");
                detail.append("Modal Awal: Rp ").append(String.format("%,.0f", rs.getDouble("modal_awal"))).append("\n\n");
                
                // Detail Metode Pembayaran
                detail.append("=== DETAIL PEMBAYARAN PER METODE ===\n");
                
                double tunai = rsMetode.getDouble("tunai");
                double debit = rsMetode.getDouble("debit");
                double kredit = rsMetode.getDouble("kredit");
                double qris = rsMetode.getDouble("qris");
                double transfer = rsMetode.getDouble("transfer");
                
                int jmlTunai = rsMetode.getInt("jml_tunai");
                int jmlDebit = rsMetode.getInt("jml_debit");
                int jmlKredit = rsMetode.getInt("jml_kredit");
                int jmlQris = rsMetode.getInt("jml_qris");
                int jmlTransfer = rsMetode.getInt("jml_transfer");
                
                detail.append(String.format("Tunai      : %3d trx  =  Rp %,15.0f\n", jmlTunai, tunai));
                detail.append(String.format("Debit      : %3d trx  =  Rp %,15.0f\n", jmlDebit, debit));
                detail.append(String.format("Kredit     : %3d trx  =  Rp %,15.0f\n", jmlKredit, kredit));
                detail.append(String.format("QRIS       : %3d trx  =  Rp %,15.0f\n", jmlQris, qris));
                detail.append(String.format("Transfer   : %3d trx  =  Rp %,15.0f\n", jmlTransfer, transfer));
                detail.append("─────────────────────────────────────────────────\n");
                detail.append(String.format("TOTAL      : %3d trx  =  Rp %,15.0f\n\n", 
                    rs.getInt("jumlah_trx"), rs.getDouble("total_trx")));
                
                if (rs.getTimestamp("waktu_tutup") != null) {
                    detail.append("=== PENUTUPAN ===\n");
                    detail.append("Waktu Tutup: ").append(sdf.format(rs.getTimestamp("waktu_tutup"))).append("\n");
                    detail.append("Uang di Kasir: Rp ").append(String.format("%,.0f", rs.getDouble("uang_pendapatan"))).append("\n");
                    
                    double seharusnya = rs.getDouble("modal_awal") + rs.getDouble("total_trx");
                    detail.append("Seharusnya: Rp ").append(String.format("%,.0f", seharusnya)).append("\n");
                    
                    double selisih = rs.getDouble("selisih");
                    detail.append("Selisih: ");
                    if (selisih == 0) {
                        detail.append("Pas (Rp 0)\n");
                    } else if (selisih > 0) {
                        detail.append("Kurang Rp ").append(String.format("%,.0f", selisih)).append("\n");
                    } else {
                        detail.append("Lebih Rp ").append(String.format("%,.0f", Math.abs(selisih))).append("\n");
                    }
                } else {
                    detail.append("=== STATUS ===\n");
                    detail.append("Session masih AKTIF\n");
                }
                
                String catatan = rs.getString("catatan");
                if (catatan != null && !catatan.trim().isEmpty()) {
                    detail.append("\n=== CATATAN ===\n");
                    detail.append(catatan).append("\n");
                }
                
                JTextArea txtDetail = new JTextArea(detail.toString());
                txtDetail.setEditable(false);
                txtDetail.setFont(new Font("Monospaced", Font.PLAIN, 12));
                JScrollPane scrollDetail = new JScrollPane(txtDetail);
                scrollDetail.setPreferredSize(new Dimension(550, 500));
                
                JOptionPane.showMessageDialog(this, 
                    scrollDetail, 
                    "Detail Session", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
            
            rsMetode.close();
            psMetode.close();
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
}