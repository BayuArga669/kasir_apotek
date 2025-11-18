package view;

import util.SessionManager;
import java.awt.*;
import javax.swing.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class FormMainAdmin extends JFrame {
    private JButton btnDataObat;
    private JButton btnDataMaster;
    private JButton btnDataUser;
    private JButton btnLaporan;
    private JButton btnStokObat;
    private JButton btnRiwayatSession;
    private JButton btnLaporanKeuntungan;
    private JButton btnLogout;
    private JLabel lblUser;
    private JLabel lblDateTime;
    private Timer timer;
    
    public FormMainAdmin() {
        initComponents();
        setLocationRelativeTo(null);
        startClock();
    }
    
    private void initComponents() {
        setTitle("Dashboard Admin - Apotek Sehat");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 800);
        setResizable(false);
        
        // Panel utama dengan gradient background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        
        // Header Panel dengan gradient
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(52, 152, 219), 
                                                     getWidth(), 0, new Color(41, 128, 185));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(1100, 100));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(20, 30, 20, 30));
        
        // Left section - Title
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setOpaque(false);
        
        JLabel lblTitle = new JLabel("DASHBOARD ADMIN");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblTitle.setForeground(Color.WHITE);
        leftPanel.add(lblTitle, BorderLayout.NORTH);
        
        // Right section - User & DateTime
        JPanel rightPanel = new JPanel();
        rightPanel.setLayout(new BoxLayout(rightPanel, BoxLayout.Y_AXIS));
        rightPanel.setOpaque(false);
        
        lblUser = new JLabel("👤 " + SessionManager.getCurrentNamaLengkap());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblUser.setForeground(Color.WHITE);
        lblUser.setAlignmentX(Component.RIGHT_ALIGNMENT);
        
        lblDateTime = new JLabel();
        lblDateTime.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblDateTime.setForeground(new Color(255, 255, 255, 230));
        lblDateTime.setAlignmentX(Component.RIGHT_ALIGNMENT);
        updateDateTime();
        
        rightPanel.add(lblUser);
        rightPanel.add(Box.createVerticalStrut(5));
        rightPanel.add(lblDateTime);
        
        headerPanel.add(leftPanel, BorderLayout.WEST);
        headerPanel.add(rightPanel, BorderLayout.EAST);
        
        // Content Panel
        JPanel contentPanel = new JPanel(new GridBagLayout());
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(40, 50, 40, 50));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH;
        gbc.insets = new Insets(12, 12, 12, 12);
        gbc.weightx = 1;
        gbc.weighty = 1;
        
        // Baris 1
        btnDataMaster = createMenuButton("KELOLA DATA MASTER", "Kategori, Jenis, Merk, Bentuk", 
            new Color(155, 89, 182), "📋");
        gbc.gridx = 0;
        gbc.gridy = 0;
        contentPanel.add(btnDataMaster, gbc);
        
        btnDataObat = createMenuButton("KELOLA DATA OBAT", "Tambah, Edit, Hapus Data Obat", 
            new Color(46, 204, 113), "💊");
        gbc.gridx = 1;
        contentPanel.add(btnDataObat, gbc);
        
        btnDataUser = createMenuButton("KELOLA DATA USER", "Tambah, Edit, Hapus User", 
            new Color(52, 152, 219), "👥");
        gbc.gridx = 2;
        contentPanel.add(btnDataUser, gbc);
        
        // Baris 2
        btnStokObat = createMenuButton("STOK OBAT", "Monitoring Stok Obat", 
            new Color(241, 196, 15), "📦");
        gbc.gridx = 0;
        gbc.gridy = 1;
        contentPanel.add(btnStokObat, gbc);
        
        btnLaporan = createMenuButton("LAPORAN TRANSAKSI", "Lihat Laporan Penjualan", 
            new Color(230, 126, 34), "📊");
        gbc.gridx = 1;
        contentPanel.add(btnLaporan, gbc);
        
        btnLaporanKeuntungan = createMenuButton("LAPORAN KEUNTUNGAN", "Analisis Profit Penjualan", 
            new Color(22, 160, 133), "💰");
        gbc.gridx = 2;
        contentPanel.add(btnLaporanKeuntungan, gbc);
        
        // Baris 3
        btnRiwayatSession = createMenuButton("RIWAYAT SESSION", "Monitoring Session Kasir", 
            new Color(52, 73, 94), "🕐");
        gbc.gridx = 0;
        gbc.gridy = 2;
        contentPanel.add(btnRiwayatSession, gbc);
        
        btnLogout = createMenuButton("LOGOUT", "Keluar dari Aplikasi", 
            new Color(231, 76, 60), "🚪");
        gbc.gridx = 1;
        gbc.gridwidth = 2;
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
        
        btnRiwayatSession.addActionListener(e -> {
            new FormRiwayatSession().setVisible(true);
        });
        
        btnLaporanKeuntungan.addActionListener(e -> {
            new FormLaporanKeuntungan().setVisible(true);
        });
        
        btnLogout.addActionListener(e -> logout());
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private void startClock() {
        timer = new Timer(1000, e -> updateDateTime());
        timer.start();
    }
    
    private void updateDateTime() {
        SimpleDateFormat dateFormat = new SimpleDateFormat("EEEE, dd MMMM yyyy | HH:mm:ss");
        lblDateTime.setText("🕐 " + dateFormat.format(new Date()));
    }
    
    private JButton createMenuButton(String title, String subtitle, Color color, String icon) {
        JButton button = new JButton() {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                // Shadow effect
                g2.setColor(new Color(0, 0, 0, 30));
                g2.fillRoundRect(2, 2, getWidth()-2, getHeight()-2, 15, 15);
                
                // Button background
                if (getModel().isPressed()) {
                    g2.setColor(color.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(color.brighter());
                } else {
                    g2.setColor(color);
                }
                g2.fillRoundRect(0, 0, getWidth()-2, getHeight()-2, 15, 15);
                
                g2.dispose();
                super.paintComponent(g);
            }
        };
        
        button.setLayout(new BorderLayout());
        button.setContentAreaFilled(false);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        button.setPreferredSize(new Dimension(280, 140));
        
        JPanel textPanel = new JPanel();
        textPanel.setLayout(new BoxLayout(textPanel, BoxLayout.Y_AXIS));
        textPanel.setOpaque(false);
        textPanel.setBorder(BorderFactory.createEmptyBorder(25, 20, 25, 20));
        
        // Icon
        JLabel lblIcon = new JLabel(icon);
        lblIcon.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 32));
        lblIcon.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Title
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        // Subtitle
        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblSubtitle.setForeground(new Color(255, 255, 255, 200));
        lblSubtitle.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        textPanel.add(lblIcon);
        textPanel.add(Box.createVerticalStrut(10));
        textPanel.add(lblTitle);
        textPanel.add(Box.createVerticalStrut(5));
        textPanel.add(lblSubtitle);
        
        button.add(textPanel, BorderLayout.CENTER);
        
        // Hover effect dengan transisi smooth
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.repaint();
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.repaint();
            }
        });
        
        return button;
    }
    
    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Apakah Anda yakin ingin logout?", 
            "Konfirmasi Logout", 
            JOptionPane.YES_NO_OPTION,
            JOptionPane.QUESTION_MESSAGE);
        
        if (confirm == JOptionPane.YES_OPTION) {
            if (timer != null) {
                timer.stop();
            }
            SessionManager.logout();
            new FormLogin().setVisible(true);
            this.dispose();
        }
    }
    
    @Override
    public void dispose() {
        if (timer != null) {
            timer.stop();
        }
        super.dispose();
    }
}