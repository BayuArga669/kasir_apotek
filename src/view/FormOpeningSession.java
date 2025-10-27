package view;

import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;

public class FormOpeningSession extends JDialog {
    private JTextField txtModalAwal;
    private JTextArea txtCatatan;
    private JLabel lblTanggal, lblWaktu, lblKasir;
    private JButton btnBuka, btnBatal;
    
    public FormOpeningSession(JFrame parent) {
        super(parent, "Opening Session Kasir", true);
        initComponents();
        setLocationRelativeTo(parent);
        updateDateTime();
    }
    
    private void initComponents() {
        setSize(500, 400);
        setResizable(false);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(46, 204, 113));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("BUKA KASIR");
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
        
        // Modal Awal
        gbc.gridy++;
        gbc.gridwidth = 1;
        JLabel lblModal = new JLabel("Modal Awal:");
        lblModal.setFont(new Font("Arial", Font.BOLD, 12));
        contentPanel.add(lblModal, gbc);
        
        txtModalAwal = new JTextField(20);
        txtModalAwal.setFont(new Font("Arial", Font.PLAIN, 14));
        gbc.gridx = 1;
        contentPanel.add(txtModalAwal, gbc);
        
        // Catatan
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblCatatan = new JLabel("Catatan:");
        lblCatatan.setVerticalAlignment(SwingConstants.TOP);
        contentPanel.add(lblCatatan, gbc);
        
        txtCatatan = new JTextArea(4, 20);
        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        txtCatatan.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        JScrollPane scrollCatatan = new JScrollPane(txtCatatan);
        gbc.gridx = 1;
        contentPanel.add(scrollCatatan, gbc);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        
        btnBuka = new JButton("BUKA KASIR");
        btnBuka.setBackground(new Color(46, 204, 113));
        btnBuka.setForeground(Color.WHITE);
        btnBuka.setFont(new Font("Arial", Font.BOLD, 14));
        btnBuka.setPreferredSize(new Dimension(150, 40));
        btnBuka.addActionListener(e -> bukaSession());
        
        btnBatal = new JButton("BATAL");
        btnBatal.setBackground(new Color(231, 76, 60));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFont(new Font("Arial", Font.BOLD, 14));
        btnBatal.setPreferredSize(new Dimension(150, 40));
        btnBatal.addActionListener(e -> dispose());
        
        buttonPanel.add(btnBuka);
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
    
    private void bukaSession() {
        String modalStr = txtModalAwal.getText().trim();
        
        if (modalStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Masukkan modal awal!", 
                "Validasi", 
                JOptionPane.WARNING_MESSAGE);
            txtModalAwal.requestFocus();
            return;
        }
        
        try {
            double modalAwal = Double.parseDouble(modalStr);
            
            if (modalAwal < 0) {
                JOptionPane.showMessageDialog(this, 
                    "Modal awal tidak boleh negatif!", 
                    "Validasi", 
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            // Cek apakah sudah ada session terbuka
            Connection conn = DatabaseConnection.getConnection();
            String sqlCheck = "SELECT session_id FROM session_kasir " +
                             "WHERE user_id = ? AND status = 'OPEN'";
            PreparedStatement psCheck = conn.prepareStatement(sqlCheck);
            psCheck.setInt(1, SessionManager.getCurrentUserId());
            ResultSet rs = psCheck.executeQuery();
            
            if (rs.next()) {
                JOptionPane.showMessageDialog(this, 
                    "Anda masih memiliki session yang belum ditutup!\n" +
                    "Silakan tutup session sebelumnya terlebih dahulu.", 
                    "Peringatan", 
                    JOptionPane.WARNING_MESSAGE);
                rs.close();
                psCheck.close();
                return;
            }
            rs.close();
            psCheck.close();
            
            // Insert session baru
            String sqlInsert = "INSERT INTO session_kasir " +
                             "(user_id, tanggal_buka, waktu_buka, modal_awal, catatan, status) " +
                             "VALUES (?, CURDATE(), NOW(), ?, ?, 'OPEN')";
            PreparedStatement psInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
            psInsert.setInt(1, SessionManager.getCurrentUserId());
            psInsert.setDouble(2, modalAwal);
            psInsert.setString(3, txtCatatan.getText().trim());
            psInsert.executeUpdate();
            
            ResultSet rsKey = psInsert.getGeneratedKeys();
            int sessionId = 0;
            if (rsKey.next()) {
                sessionId = rsKey.getInt(1);
            }
            rsKey.close();
            psInsert.close();
            
            // Simpan session ID ke SessionManager
            SessionManager.setCurrentSessionId(sessionId);
            
            JOptionPane.showMessageDialog(this, 
                "Session kasir berhasil dibuka!\n" +
                "Modal Awal: Rp " + String.format("%,.0f", modalAwal), 
                "Sukses", 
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