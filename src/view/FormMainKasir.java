package view;

import util.SessionManager;
import java.awt.*;
import javax.swing.*;

public class FormMainKasir extends JFrame {
    private JButton btnTransaksi;
    private JButton btnRiwayatTransaksi;
    private JButton btnLogout;
    private JLabel lblUser;
    
    public FormMainKasir() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Dashboard Kasir - Apotek Sehat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(700, 500);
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
        
        lblUser = new JLabel("Kasir: " + SessionManager.getCurrentNamaLengkap());
        lblUser.setFont(new Font("Arial", Font.PLAIN, 14));
        lblUser.setForeground(Color.WHITE);
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);
        
        // Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(236, 240, 241));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 60, 40, 60));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(20, 20, 20, 20);
        gbc.weightx = 1;
        gbc.weighty = 1;
        
        // Tombol Transaksi
        btnTransaksi = createMenuButton("TRANSAKSI PENJUALAN", "Proses Penjualan Obat", 
            new Color(46, 204, 113));
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(btnTransaksi, gbc);
        
        // Tombol Riwayat
        btnRiwayatTransaksi = createMenuButton("RIWAYAT TRANSAKSI", "Lihat Transaksi Hari Ini", 
            new Color(52, 152, 219));
        gbc.gridy = 1;
        contentPanel.add(btnRiwayatTransaksi, gbc);
        
        // Tombol Logout
        btnLogout = createMenuButton("LOGOUT", "Keluar dari Aplikasi", 
            new Color(231, 76, 60));
        gbc.gridy = 2;
        contentPanel.add(btnLogout, gbc);
        
        // Event handlers
        btnTransaksi.addActionListener(e -> {
            new FormTransaksi().setVisible(true);
        });
        
        btnRiwayatTransaksi.addActionListener(e -> {
            new FormRiwayatTransaksi().setVisible(true);
        });
        
        btnLogout.addActionListener(e -> logout());
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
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
        button.setPreferredSize(new Dimension(400, 80));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(new Font("Arial", Font.PLAIN, 12));
        lblSubtitle.setForeground(Color.WHITE);
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(8));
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
    
    private void logout() {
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