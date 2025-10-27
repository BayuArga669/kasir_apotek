package view;

import util.SessionManager;
import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;

public class FormMainKasir extends JFrame {
    private JButton btnBukaKasir;
    private JButton btnTransaksi;
    private JButton btnTutupKasir;
    private JButton btnLaporan;
    private JButton btnLogout;
    private JLabel lblUser;
    private JLabel lblStatusSession;
    private JPanel statusPanel;
    
    public FormMainKasir() {
        initComponents();
        setLocationRelativeTo(null);
        checkActiveSession();
    }
    
    private void initComponents() {
        setTitle("Dashboard Kasir - Apotek Sehat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setResizable(false);
        
        // Panel utama
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("DASHBOARD KASIR");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        
        lblUser = new JLabel("User: " + SessionManager.getCurrentNamaLengkap());
        lblUser.setFont(new Font("Arial", Font.PLAIN, 14));
        lblUser.setForeground(Color.WHITE);
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);
        
        // Status Session Panel
        statusPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        statusPanel.setBackground(new Color(236, 240, 241));
        statusPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        
        lblStatusSession = new JLabel("Session: Belum Dibuka");
        lblStatusSession.setFont(new Font("Arial", Font.BOLD, 14));
        lblStatusSession.setForeground(Color.RED);
        statusPanel.add(lblStatusSession);
        
        // Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(236, 240, 241));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(30, 50, 30, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(15, 15, 15, 15);
        gbc.weightx = 1;
        gbc.weighty = 1;
        
        // Baris 1
        btnBukaKasir = createMenuButton("BUKA KASIR", "Mulai Session Kasir", 
            new Color(46, 204, 113));
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(btnBukaKasir, gbc);
        
        btnTransaksi = createMenuButton("TRANSAKSI", "Input Transaksi Penjualan", 
            new Color(52, 152, 219));
        gbc.gridx = 1;
        contentPanel.add(btnTransaksi, gbc);
        
        // Baris 2
        btnTutupKasir = createMenuButton("TUTUP KASIR", "Akhiri Session & Hitung Kas", 
            new Color(231, 76, 60));
        gbc.gridx = 0;
        gbc.gridy = 1;
        contentPanel.add(btnTutupKasir, gbc);
        
        btnLaporan = createMenuButton("RIWAYAT SESSION", "Lihat Riwayat Session Kasir", 
            new Color(241, 196, 15));
        gbc.gridx = 1;
        contentPanel.add(btnLaporan, gbc);
        
        // Baris 3
        btnLogout = createMenuButton("LOGOUT", "Keluar dari Aplikasi", 
            new Color(149, 165, 166));
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.gridwidth = 2;
        contentPanel.add(btnLogout, gbc);
        
        // Event handlers
        btnBukaKasir.addActionListener(e -> bukaKasir());
        btnTransaksi.addActionListener(e -> bukaTransaksi());
        btnTutupKasir.addActionListener(e -> tutupKasir());
        btnLaporan.addActionListener(e -> {
            new FormLaporan().setVisible(true);
        });
        btnLogout.addActionListener(e -> logout());
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(statusPanel, BorderLayout.CENTER);
        
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.add(contentPanel, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JButton createMenuButton(String title, String subtitle, Color color) {
        JButton button = new JButton();
        button.setLayout(new BorderLayout());
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createLineBorder(color.darker(), 2));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 16));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 11));
        lblSubtitle.setForeground(Color.WHITE);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(10));
        textPanel.add(lblSubtitle);
        
        button.add(textPanel, BorderLayout.CENTER);
        
        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(color.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(color);
            }
        });
        
        return button;
    }
    
    private void checkActiveSession() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT session_id, modal_awal, waktu_buka FROM session_kasir " +
                        "WHERE user_id = ? AND status = 'OPEN'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, SessionManager.getCurrentUserId());
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int sessionId = rs.getInt("session_id");
                double modalAwal = rs.getDouble("modal_awal");
                Timestamp waktBuka = rs.getTimestamp("waktu_buka");
                
                SessionManager.setCurrentSessionId(sessionId);
                
                lblStatusSession.setText(String.format(
                    "Session AKTIF | Modal: Rp %,.0f | Dibuka: %s",
                    modalAwal,
                    new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm").format(waktBuka)
                ));
                lblStatusSession.setForeground(new Color(46, 204, 113));
                
                btnBukaKasir.setEnabled(false);
                btnTransaksi.setEnabled(true);
                btnTutupKasir.setEnabled(true);
            } else {
                lblStatusSession.setText("Session: Belum Dibuka - Silakan Buka Kasir Terlebih Dahulu");
                lblStatusSession.setForeground(Color.RED);
                
                btnBukaKasir.setEnabled(true);
                btnTransaksi.setEnabled(false);
                btnTutupKasir.setEnabled(false);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void bukaKasir() {
        FormOpeningSession formOpening = new FormOpeningSession(this);
        formOpening.setVisible(true);
        
        // Refresh status setelah dialog ditutup
        checkActiveSession();
    }
    
    private void bukaTransaksi() {
        if (!SessionManager.hasActiveSession()) {
            JOptionPane.showMessageDialog(this, 
                "Silakan buka session kasir terlebih dahulu!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        new FormTransaksi().setVisible(true);
    }
    
    private void tutupKasir() {
        if (!SessionManager.hasActiveSession()) {
            JOptionPane.showMessageDialog(this, 
                "Tidak ada session yang aktif!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        FormClosingSession formClosing = new FormClosingSession(this);
        formClosing.setVisible(true);
        
        // Refresh status setelah dialog ditutup
        checkActiveSession();
    }
    
    private void logout() {
        // Cek apakah masih ada session aktif
        if (SessionManager.hasActiveSession()) {
            JOptionPane.showMessageDialog(this, 
                "Anda masih memiliki session kasir yang aktif!\n" +
                "Silakan tutup kasir terlebih dahulu sebelum logout.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin logout?", 
            "Konfirmasi Logout", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            SessionManager.logout();
            new FormLogin().setVisible(true);
            this.dispose();
        }
    }
}