package view;

import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class FormClosingSession extends JDialog {
    private JTextField txtUangPendapatan;
    private JTextArea txtCatatan;
    private JLabel lblTanggal, lblWaktu, lblKasir;
    private JLabel lblModalAwal, lblTotalTransaksi, lblJumlahTransaksi, lblSelisih;
    private JButton btnTutup, btnBatal;
    private int sessionId;
    private double modalAwal;
    private double totalTransaksi;
    
    public FormClosingSession(JFrame parent) {
        super(parent, "Closing Session Kasir", true);
        if (loadSessionData()) {
            initComponents();
            setLocationRelativeTo(parent);
            updateDateTime();
        } else {
            dispose();
        }
    }
    
    private boolean loadSessionData() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Ambil session yang masih terbuka
            String sqlSession = "SELECT * FROM session_kasir " +
                              "WHERE user_id = ? AND status = 'OPEN' " +
                              "ORDER BY waktu_buka DESC LIMIT 1";
            PreparedStatement psSession = conn.prepareStatement(sqlSession);
            psSession.setInt(1, SessionManager.getCurrentUserId());
            ResultSet rsSession = psSession.executeQuery();
            
            if (!rsSession.next()) {
                JOptionPane.showMessageDialog(this, 
                    "Tidak ada session yang terbuka!\n" +
                    "Silakan buka session terlebih dahulu.", 
                    "Peringatan", 
                    JOptionPane.WARNING_MESSAGE);
                return false;
            }
            
            sessionId = rsSession.getInt("session_id");
            modalAwal = rsSession.getDouble("modal_awal");
            Timestamp waktBuka = rsSession.getTimestamp("waktu_buka");
            
            rsSession.close();
            psSession.close();
            
            // Hitung total transaksi dalam session ini
            String sqlTotal = "SELECT COALESCE(SUM(total_bayar), 0) as total, " +
                            "COUNT(*) as jumlah " +
                            "FROM transaksi " +
                            "WHERE user_id = ? " +
                            "AND tanggal_transaksi >= ? " +
                            "AND DATE(tanggal_transaksi) = CURDATE()";
            PreparedStatement psTotal = conn.prepareStatement(sqlTotal);
            psTotal.setInt(1, SessionManager.getCurrentUserId());
            psTotal.setTimestamp(2, waktBuka);
            ResultSet rsTotal = psTotal.executeQuery();
            
            if (rsTotal.next()) {
                totalTransaksi = rsTotal.getDouble("total");
            }
            
            rsTotal.close();
            psTotal.close();
            
            return true;
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error saat memuat data session: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
            return false;
        }
    }
    
    private void initComponents() {
        setSize(550, 550);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(231, 76, 60));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("TUTUP KASIR");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.CENTER);
        
        // Content
        JPanel contentPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 8, 8, 8);
        
        // Info Kasir
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(new JLabel("Kasir:"), gbc);
        
        lblKasir = new JLabel(SessionManager.getCurrentNamaLengkap());
        lblKasir.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 1;
        contentPanel.add(lblKasir, gbc);
        
        // Tanggal
        gbc.gridx = 0;
        gbc.gridy++;
        contentPanel.add(new JLabel("Tanggal:"), gbc);
        
        lblTanggal = new JLabel();
        lblTanggal.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 1;
        contentPanel.add(lblTanggal, gbc);
        
        // Waktu
        gbc.gridx = 0;
        gbc.gridy++;
        contentPanel.add(new JLabel("Waktu:"), gbc);
        
        lblWaktu = new JLabel();
        lblWaktu.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 1;
        contentPanel.add(lblWaktu, gbc);
        
        // Separator
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        contentPanel.add(new JSeparator(), gbc);
        
        // Ringkasan Session
        gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel lblRingkasan = new JLabel("RINGKASAN SESSION");
        lblRingkasan.setFont(new Font("Arial", Font.BOLD, 14));
        lblRingkasan.setForeground(new Color(52, 152, 219));
        contentPanel.add(lblRingkasan, gbc);
        
        // Modal Awal
        gbc.gridy++;
        gbc.gridwidth = 1;
        contentPanel.add(new JLabel("Modal Awal:"), gbc);
        
        lblModalAwal = new JLabel(String.format("Rp %,.0f", modalAwal));
        lblModalAwal.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 1;
        contentPanel.add(lblModalAwal, gbc);
        
        // Total Transaksi
        gbc.gridx = 0;
        gbc.gridy++;
        contentPanel.add(new JLabel("Total Penjualan:"), gbc);
        
        lblTotalTransaksi = new JLabel(String.format("Rp %,.0f", totalTransaksi));
        lblTotalTransaksi.setFont(new Font("Arial", Font.BOLD, 12));
        lblTotalTransaksi.setForeground(new Color(46, 204, 113));
        gbc.gridx = 1;
        contentPanel.add(lblTotalTransaksi, gbc);
        
        // Separator
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        contentPanel.add(new JSeparator(), gbc);
        
        // Uang Pendapatan Aktual
        gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel lblInputPendapatan = new JLabel("INPUT PENDAPATAN AKTUAL");
        lblInputPendapatan.setFont(new Font("Arial", Font.BOLD, 14));
        lblInputPendapatan.setForeground(new Color(52, 152, 219));
        contentPanel.add(lblInputPendapatan, gbc);
        
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel lblPendapatan = new JLabel("Uang di Kasir:");
        lblPendapatan.setFont(new Font("Arial", Font.BOLD, 12));
        contentPanel.add(lblPendapatan, gbc);
        
        txtUangPendapatan = new JTextField(20);
        txtUangPendapatan.setFont(new Font("Arial", Font.PLAIN, 14));
        txtUangPendapatan.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungSelisih();
            }
        });
        gbc.gridx = 1;
        contentPanel.add(txtUangPendapatan, gbc);
        
        // Selisih
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblSelisihTitle = new JLabel("Selisih:");
        lblSelisihTitle.setFont(new Font("Arial", Font.BOLD, 12));
        contentPanel.add(lblSelisihTitle, gbc);
        
        lblSelisih = new JLabel("Rp 0");
        lblSelisih.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 1;
        contentPanel.add(lblSelisih, gbc);
        
        // Info selisih
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JLabel lblInfoSelisih = new JLabel("<html><i>* Selisih = (Modal Awal + Total Penjualan) - Uang di Kasir</i></html>");
        lblInfoSelisih.setFont(new Font("Arial", Font.PLAIN, 10));
        lblInfoSelisih.setForeground(Color.GRAY);
        contentPanel.add(lblInfoSelisih, gbc);
        
        // Catatan
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel lblCatatan = new JLabel("Catatan:");
        lblCatatan.setVerticalAlignment(SwingConstants.TOP);
        contentPanel.add(lblCatatan, gbc);
        
        txtCatatan = new JTextArea(3, 20);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        txtCatatan.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        gbc.gridx = 1;
        contentPanel.add(scrollCatatan, gbc);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        
        btnTutup = new JButton("TUTUP KASIR");
        btnTutup.setBackground(new Color(231, 76, 60));
        btnTutup.setForeground(Color.WHITE);
        btnTutup.setFont(new Font("Arial", Font.BOLD, 14));
        btnTutup.setPreferredSize(new Dimension(150, 40));
        btnTutup.addActionListener(e -> tutupSession());
        
        btnBatal = new JButton("BATAL");
        btnBatal.setBackground(new Color(149, 165, 166));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFont(new Font("Arial", Font.BOLD, 14));
        btnBatal.setPreferredSize(new Dimension(150, 40));
        btnBatal.addActionListener(e -> dispose());
        
        buttonPanel.add(btnTutup);
        buttonPanel.add(btnBatal);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void updateDateTime() {
        SimpleDateFormat sdfDate = new SimpleDateFormat("dd/MM/yyyy");
        SimpleDateFormat sdfTime = new SimpleDateFormat("HH:mm:ss");
        Date now = new Date();
        
        lblTanggal.setText(sdfDate.format(now));
        lblWaktu.setText(sdfTime.format(now));
    }
    
    private void hitungSelisih() {
        try {
            String pendapatanStr = txtUangPendapatan.getText().trim();
            if (pendapatanStr.isEmpty()) {
                lblSelisih.setText("Rp 0");
                lblSelisih.setForeground(Color.BLACK);
                return;
            }
            
            double uangPendapatan = Double.parseDouble(pendapatanStr);
            double seharusnya = modalAwal + totalTransaksi;
            double selisih = seharusnya - uangPendapatan;
            
            lblSelisih.setText(String.format("Rp %,.0f", Math.abs(selisih)));
            
            if (selisih > 0) {
                lblSelisih.setForeground(Color.RED);
                lblSelisih.setText(String.format("Rp %,.0f (Kurang)", selisih));
            } else if (selisih < 0) {
                lblSelisih.setForeground(new Color(255, 140, 0));
                lblSelisih.setText(String.format("Rp %,.0f (Lebih)", Math.abs(selisih)));
            } else {
                lblSelisih.setForeground(new Color(46, 204, 113));
                lblSelisih.setText("Rp 0 (Pas)");
            }
            
        } catch (NumberFormatException e) {
            lblSelisih.setText("Format tidak valid");
            lblSelisih.setForeground(Color.RED);
        }
    }
    
    private void tutupSession() {
        String pendapatanStr = txtUangPendapatan.getText().trim();
        
        if (pendapatanStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Masukkan uang pendapatan!", 
                "Validasi", 
                JOptionPane.WARNING_MESSAGE);
            txtUangPendapatan.requestFocus();
            return;
        }
        
        try {
            double uangPendapatan = Double.parseDouble(pendapatanStr);
            
            if (uangPendapatan < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Uang pendapatan tidak boleh negatif!", 
                    "Validasi", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            double seharusnya = modalAwal + totalTransaksi;
            double selisih = seharusnya - uangPendapatan;
            
            // Konfirmasi jika ada selisih
            if (Math.abs(selisih) > 0) {
                String message = String.format(
                    "Terdapat selisih sebesar Rp %,.0f (%s)\n\n" +
                    "Modal Awal: Rp %,.0f\n" +
                    "Total Penjualan: Rp %,.0f\n" +
                    "Seharusnya: Rp %,.0f\n" +
                    "Uang di Kasir: Rp %,.0f\n\n" +
                    "Tetap lanjutkan tutup kasir?",
                    Math.abs(selisih),
                    selisih > 0 ? "KURANG" : "LEBIH",
                    modalAwal,
                    totalTransaksi,
                    seharusnya,
                    uangPendapatan
                );
                
                int confirm = JOptionPane.showConfirmDialog(this, 
                    message, 
                    "Konfirmasi Selisih", 
                    JOptionPane.YES_NO_OPTION,
                    JOptionPane.WARNING_MESSAGE);
                
                if (confirm != JOptionPane.YES_OPTION) {
                    return;
                }
            }
            
            // Update session
            Connection conn = DatabaseConnection.getConnection();
            String sqlUpdate = "UPDATE session_kasir SET " +
                             "tanggal_tutup = CURDATE(), " +
                             "waktu_tutup = NOW(), " +
                             "uang_pendapatan = ?, " +
                             "total_transaksi = ?, " +
                             "selisih = ?, " +
                             "catatan = CONCAT(COALESCE(catatan, ''), ?, ?), " +
                             "status = 'CLOSED' " +
                             "WHERE session_id = ?";
            PreparedStatement psUpdate = conn.prepareStatement(sqlUpdate);
            psUpdate.setDouble(1, uangPendapatan);
            psUpdate.setDouble(2, totalTransaksi);
            psUpdate.setDouble(3, selisih);
            psUpdate.setString(4, txtCatatan.getText().isEmpty() ? "" : "\n--- Catatan Penutupan ---\n");
            psUpdate.setString(5, txtCatatan.getText().trim());
            psUpdate.setInt(6, sessionId);
            psUpdate.executeUpdate();
            psUpdate.close();
            
            // Clear session ID dari SessionManager
            SessionManager.clearSessionId();
            
            // Tampilkan ringkasan
            String summary = String.format(
                "Session kasir berhasil ditutup!\n\n" +
                "=== RINGKASAN ===\n" +
                "Modal Awal: Rp %,.0f\n" +
                "Total Penjualan: Rp %,.0f\n" +
                "Seharusnya: Rp %,.0f\n" +
                "Uang di Kasir: Rp %,.0f\n" +
                "Selisih: Rp %,.0f %s",
                modalAwal,
                totalTransaksi,
                seharusnya,
                uangPendapatan,
                Math.abs(selisih),
                selisih > 0 ? "(Kurang)" : selisih < 0 ? "(Lebih)" : "(Pas)"
            );
            
            JOptionPane.showMessageDialog(this, 
                summary, 
                "Session Ditutup", 
                JOptionPane.INFORMATION_MESSAGE);
            
            dispose();
            
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, 
                "Format angka tidak valid!", 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error database: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}