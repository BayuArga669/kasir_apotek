package view;

import config.DatabaseConnection;
import model.User;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;

public class FormLogin extends JFrame {
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnExit;

    public FormLogin() {
        initComponents();
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Login - Aplikasi Kasir Apotek");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 600);
        setResizable(false);
        setUndecorated(true); // Hilangkan border frame
        setLocationRelativeTo(null);

        // Gradient background
        JPanel mainPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                Color color1 = new Color(37, 117, 252);
                Color color2 = new Color(42, 201, 152);
                GradientPaint gp = new GradientPaint(0, 0, color1, 0, getHeight(), color2);
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        mainPanel.setLayout(new BorderLayout());

        // Header panel (logo + title)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setOpaque(false);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(40, 0, 20, 0));

        // Logo panel
        JLabel logoLabel = new JLabel();
        ImageIcon logoIcon = new ImageIcon(getClass().getResource("/resources/logo.png")); // Ganti path jika perlu

        if (logoIcon.getIconWidth() > 0 && logoIcon.getIconHeight() > 0) {
            Image scaledImage = logoIcon.getImage().getScaledInstance(100, 100, Image.SCALE_SMOOTH);
            logoLabel.setIcon(new ImageIcon(scaledImage));
        } else {
            // Fallback: logo default
            logoLabel = new JLabel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                    // Draw cross in circle
                    g2d.setColor(Color.WHITE);
                    g2d.setStroke(new BasicStroke(4));
                    int centerX = getWidth() / 2;
                    int centerY = getHeight() / 2;
                    int size = Math.min(getWidth(), getHeight()) / 3;

                    // Circle
                    g2d.drawOval(centerX - size/2, centerY - size/2, size, size);
                    // Cross
                    g2d.drawLine(centerX, centerY - size/2, centerX, centerY + size/2);
                    g2d.drawLine(centerX - size/2, centerY, centerX + size/2, centerY);
                }
            };
            logoLabel.setPreferredSize(new Dimension(100, 100));
        }
        logoLabel.setHorizontalAlignment(JLabel.CENTER);
        headerPanel.add(logoLabel, BorderLayout.CENTER);

        // Title
        JLabel lblTitle = new JLabel("APOTEK BAROKAH", JLabel.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 32));
        lblTitle.setForeground(Color.WHITE);
        lblTitle.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));
        headerPanel.add(lblTitle, BorderLayout.SOUTH);

        // Form panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setOpaque(false);
        formPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);

        // Username label
        JLabel lblUsername = new JLabel("Username");
        lblUsername.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblUsername.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        formPanel.add(lblUsername, gbc);

        // Username field (diperlebar)
        txtUsername = new JTextField(20);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15) // Lebih lebar padding kiri-kanan
        ));
        txtUsername.setOpaque(true);
        txtUsername.setBackground(Color.WHITE);
        txtUsername.setForeground(new Color(44, 62, 80));
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Perlebar field
        formPanel.add(txtUsername, gbc);

        // Password label
        JLabel lblPassword = new JLabel("Password");
        lblPassword.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblPassword.setForeground(Color.WHITE);
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(lblPassword, gbc);

        // Password field (diperlebar)
        txtPassword = new JPasswordField(20);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 15, 10, 15) // Lebih lebar padding kiri-kanan
        ));
        txtPassword.setOpaque(true);
        txtPassword.setBackground(Color.WHITE);
        txtPassword.setForeground(new Color(44, 62, 80));
        gbc.gridy = 3;
        gbc.fill = GridBagConstraints.HORIZONTAL; // Perlebar field
        formPanel.add(txtPassword, gbc);

        // Button panel
        JPanel buttonPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        buttonPanel.setOpaque(false);
        buttonPanel.setBorder(BorderFactory.createEmptyBorder(30, 0, 0, 0));

        btnLogin = createStyledButton("Login", new Color(46, 204, 113));
        btnLogin.addActionListener(e -> login());

        btnExit = createStyledButton("Keluar", new Color(231, 76, 60));
        btnExit.addActionListener(e -> System.exit(0));

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnExit);

        gbc.gridy = 4;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(buttonPanel, gbc);

        // Info panel
        JPanel infoPanel = new JPanel();
        infoPanel.setOpaque(false);
        JLabel lblInfo = new JLabel("<html><div style='text-align: center; color: white; font-family: Segoe UI; font-size: 12px;'>Default Login:<br/>Admin: admin/admin123<br/>Kasir: kasir1/kasir123</div></html>");
        lblInfo.setHorizontalAlignment(JLabel.CENTER);
        infoPanel.add(lblInfo);
        gbc.gridy = 5;
        gbc.insets = new Insets(30, 0, 0, 0);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        formPanel.add(infoPanel, gbc);

        // Add panels to main panel
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(formPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Action when pressing Enter
        txtPassword.addActionListener(e -> login());
        txtUsername.addActionListener(e -> txtPassword.requestFocus());

        // Focus to username field
        txtUsername.requestFocus();
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 16));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        button.setBorderPainted(false); // Hilangkan border default tombol
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(120, 45));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Pastikan tombol punya background yang solid
        button.setOpaque(true);
        button.setContentAreaFilled(true); // Ini penting!

        // Hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
            }
        });

        return button;
    }

    private void login() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Password harus diisi!",
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM users WHERE username = ? AND password = MD5(?) AND status = 'aktif'";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);

            ResultSet rs = ps.executeQuery();

            if (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setNamaLengkap(rs.getString("nama_lengkap"));
                user.setRole(rs.getString("role"));
                user.setStatus(rs.getString("status"));

                SessionManager.setCurrentUser(user);

                JOptionPane.showMessageDialog(this, "Login berhasil!\nSelamat datang " + user.getNamaLengkap(),
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);

                // Buka form utama sesuai role
                if (user.isAdmin()) {
                    new FormMainAdmin().setVisible(true);
                } else {
                    new FormMainKasir().setVisible(true);
                }

                this.dispose();
            } else {
                JOptionPane.showMessageDialog(this, "Username atau Password salah!",
                    "Login Gagal", JOptionPane.ERROR_MESSAGE);
                txtPassword.setText("");
                txtUsername.requestFocus();
            }

            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                "Error Database", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }

    // Inner class untuk splash screen
    private class SplashScreen extends JWindow {
        private int duration;

        public SplashScreen(int duration) {
            this.duration = duration;
        }

        public void showSplash() {
            JPanel content = (JPanel) getContentPane();
            content.setBackground(new Color(37, 117, 252));

            // Main panel
            JPanel mainPanel = new JPanel(new BorderLayout());
            mainPanel.setBackground(new Color(37, 117, 252));

            // Logo panel
            JLabel logoLabel = new JLabel();
            ImageIcon logoIcon = new ImageIcon(getClass().getResource("/resources/logo.png")); // Ganti path jika perlu

            if (logoIcon.getIconWidth() > 0 && logoIcon.getIconHeight() > 0) {
                Image scaledImage = logoIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
                logoLabel.setIcon(new ImageIcon(scaledImage));
            } else {
                // Fallback: logo default
                logoLabel = new JLabel() {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2d = (Graphics2D) g;
                        g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                        // Draw cross in circle
                        g2d.setColor(Color.WHITE);
                        g2d.setStroke(new BasicStroke(4));
                        int centerX = getWidth() / 2;
                        int centerY = getHeight() / 2;
                        int size = Math.min(getWidth(), getHeight()) / 3;

                        // Circle
                        g2d.drawOval(centerX - size/2, centerY - size/2, size, size);
                        // Cross
                        g2d.drawLine(centerX, centerY - size/2, centerX, centerY + size/2);
                        g2d.drawLine(centerX - size/2, centerY, centerX + size/2, centerY);
                    }
                };
                logoLabel.setPreferredSize(new Dimension(150, 150));
            }
            logoLabel.setHorizontalAlignment(JLabel.CENTER);
            mainPanel.add(logoLabel, BorderLayout.CENTER);

            // Title
            JLabel titleLabel = new JLabel("APOTEK SEHAT", JLabel.CENTER);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 36));
            titleLabel.setForeground(Color.WHITE);
            titleLabel.setBorder(BorderFactory.createEmptyBorder(20, 0, 0, 0));
            mainPanel.add(titleLabel, BorderLayout.SOUTH);

            content.add(mainPanel);

            // Center the window
            int screenWidth = Toolkit.getDefaultToolkit().getScreenSize().width;
            int screenHeight = Toolkit.getDefaultToolkit().getScreenSize().height;
            int x = (screenWidth - 500) / 2;
            int y = (screenHeight - 300) / 2;
            setBounds(x, y, 500, 300);

            setVisible(true);

            try {
                Thread.sleep(duration);
            } catch (InterruptedException e) {
                e.printStackTrace();
            }

            setVisible(false);
        }
    }

    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            // Show splash screen in a separate thread
            Thread splashThread = new Thread(() -> {
                FormLogin form = new FormLogin();
                SplashScreen splash = form.new SplashScreen(3000); // 3 seconds
                splash.showSplash();

                // Then show login form in the EDT
                SwingUtilities.invokeLater(() -> {
                    form.setVisible(true);
                });
            });

            splashThread.start();
        });
    }
}