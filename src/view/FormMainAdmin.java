package view;

import util.SessionManager;
import java.awt.*;
import javax.swing.*;

public class FormMainAdmin extends JFrame {
    private JButton btnDataObat;
    private JButton btnDataMaster;
    private JButton btnDataUser;
    private JButton btnLaporan;
    private JButton btnStokObat;
    private JButton btnLogout;
    private JLabel lblUser;
    
    public FormMainAdmin() {
        initComponents();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Dashboard Admin - Apotek Sehat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setResizable(false);
        
        // Panel utama
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(41, 128, 185));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("DASHBOARD ADMIN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        
        lblUser = new JLabel("User: " + SessionManager.getCurrentNamaLengkap());
        lblUser.setFont(new Font("Arial", Font.PLAIN, 14));
        lblUser.setForeground(Color.WHITE);
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);
        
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
        btnDataMaster = createMenuButton("KELOLA DATA MASTER", "Kategori, Jenis, Merk, Bentuk", 
            new Color(155, 89, 182));
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(btnDataMaster, gbc);
        
        btnDataObat = createMenuButton("KELOLA DATA OBAT", "Tambah, Edit, Hapus Data Obat", 
            new Color(46, 204, 113));
        gbc.gridx = 1;
        contentPanel.add(btnDataObat, gbc);
        
        // Baris 2
        btnDataUser = createMenuButton("KELOLA DATA USER", "Tambah, Edit, Hapus User", 
            new Color(52, 152, 219));
        gbc.gridx = 0;
        gbc.gridy = 1;
        contentPanel.add(btnDataUser, gbc);
        
        btnStokObat = createMenuButton("STOK OBAT", "Monitoring Stok Obat", 
            new Color(241, 196, 15));
        gbc.gridx = 1;
        contentPanel.add(btnStokObat, gbc);
        
        // Baris 3
        btnLaporan = createMenuButton("LAPORAN TRANSAKSI", "Lihat Laporan Penjualan", 
            new Color(230, 126, 34));
        gbc.gridx = 0;
        gbc.gridy = 2;
        contentPanel.add(btnLaporan, gbc);
        
        btnLogout = createMenuButton("LOGOUT", "Keluar dari Aplikasi", 
            new Color(231, 76, 60));
        gbc.gridx = 1;
        contentPanel.add(btnLogout, gbc);
        
        // Event handlers
        btnDataMaster.addActionListener(e -> {
            new FormDataMasterObat().setVisible(true);
        });
        
        btnDataObat.addActionListener(e -> {
            new FormDataObat().setVisible(true);
        });
        
        btnDataUser.addActionListener(e -> {
            new FormDataUser().setVisible(true);
        });
        
        btnStokObat.addActionListener(e -> {
            new FormStokObat().setVisible(true);
        });
        
        btnLaporan.addActionListener(e -> {
            new FormLaporan().setVisible(true);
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