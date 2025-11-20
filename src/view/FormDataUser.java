package view;

import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormDataUser extends JFrame {
    private JTable tableUser;
    private DefaultTableModel tableModel;
    private JButton btnTambah, btnEdit, btnHapus, btnRefresh;
    
    public FormDataUser() {
        initComponents();
        loadData();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Kelola Data User");
        setSize(1100, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        JLabel lblTitle = new JLabel("DATA USER");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        
        String[] columns = {"ID", "Username", "Nama Lengkap", "Alamat", "No Telepon", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableUser = new JTable(tableModel);
        tableUser.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableUser.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableUser.getColumnModel().getColumn(2).setPreferredWidth(150);
        tableUser.getColumnModel().getColumn(3).setPreferredWidth(200);
        tableUser.getColumnModel().getColumn(4).setPreferredWidth(100);
        tableUser.getColumnModel().getColumn(5).setPreferredWidth(70);
        tableUser.getColumnModel().getColumn(6).setPreferredWidth(70);
        
        JScrollPane scrollPane = new JScrollPane(tableUser);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnTambah = createButton("Tambah", new Color(46, 204, 113));
        btnEdit = createButton("Edit", new Color(52, 152, 219));
        btnHapus = createButton("Hapus", new Color(231, 76, 60));
        btnRefresh = createButton("Refresh", new Color(149, 165, 166));
        
        btnTambah.addActionListener(e -> tambahUser());
        btnEdit.addActionListener(e -> editUser());
        btnHapus.addActionListener(e -> hapusUser());
        btnRefresh.addActionListener(e -> loadData());
        
        buttonPanel.add(btnTambah);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnRefresh);
        
        mainPanel.add(lblTitle, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        return button;
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM users ORDER BY user_id";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("user_id"),
                    rs.getString("username"),
                    rs.getString("nama_lengkap"),
                    rs.getString("alamat"),
                    rs.getString("no_telepon"),
                    rs.getString("role"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void tambahUser() {
        DialogTambahUser dialog = new DialogTambahUser(this);
        dialog.setVisible(true);
        loadData();
    }
    
    private void editUser() {
        int selectedRow = tableUser.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan diedit!");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        DialogEditUser dialog = new DialogEditUser(this, userId);
        dialog.setVisible(true);
        loadData();
    }
    
    private void hapusUser() {
        int selectedRow = tableUser.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih user yang akan dihapus!");
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        
        // Cek jumlah data terkait
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Hitung data terkait
            int countLog = 0, countSession = 0, countTransaksi = 0;
            
            PreparedStatement psCount = conn.prepareStatement("SELECT COUNT(*) FROM log_aktivitas WHERE user_id = ?");
            psCount.setInt(1, userId);
            ResultSet rs = psCount.executeQuery();
            if (rs.next()) countLog = rs.getInt(1);
            rs.close();
            psCount.close();
            
            psCount = conn.prepareStatement("SELECT COUNT(*) FROM session_kasir WHERE user_id = ?");
            psCount.setInt(1, userId);
            rs = psCount.executeQuery();
            if (rs.next()) countSession = rs.getInt(1);
            rs.close();
            psCount.close();
            
            psCount = conn.prepareStatement("SELECT COUNT(*) FROM transaksi WHERE user_id = ?");
            psCount.setInt(1, userId);
            rs = psCount.executeQuery();
            if (rs.next()) countTransaksi = rs.getInt(1);
            rs.close();
            psCount.close();
            
            // Tampilkan peringatan jika ada data terkait
            String warningMessage = "Hapus user: " + username + "?\n\n";
            if (countLog > 0 || countSession > 0 || countTransaksi > 0) {
                warningMessage += "PERINGATAN: User ini memiliki data terkait:\n";
                if (countLog > 0) warningMessage += "- " + countLog + " log aktivitas\n";
                if (countSession > 0) warningMessage += "- " + countSession + " session kasir\n";
                if (countTransaksi > 0) warningMessage += "- " + countTransaksi + " transaksi\n";
                warningMessage += "\nSemua data terkait akan DIHAPUS PERMANEN!";
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                warningMessage, 
                "Konfirmasi Hapus", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                // Gunakan transaction untuk menghapus semua data terkait
                conn.setAutoCommit(false);
                
                try {
                    // 1. Hapus log aktivitas
                    PreparedStatement ps1 = conn.prepareStatement("DELETE FROM log_aktivitas WHERE user_id = ?");
                    ps1.setInt(1, userId);
                    ps1.executeUpdate();
                    ps1.close();
                    
                    // 2. Hapus detail transaksi dulu (jika ada foreign key)
                    PreparedStatement ps2 = conn.prepareStatement(
                        "DELETE dt FROM detail_transaksi dt " +
                        "INNER JOIN transaksi t ON dt.transaksi_id = t.transaksi_id " +
                        "WHERE t.user_id = ?");
                    ps2.setInt(1, userId);
                    ps2.executeUpdate();
                    ps2.close();
                    
                    // 3. Hapus transaksi
                    PreparedStatement ps3 = conn.prepareStatement("DELETE FROM transaksi WHERE user_id = ?");
                    ps3.setInt(1, userId);
                    ps3.executeUpdate();
                    ps3.close();
                    
                    // 4. Hapus session kasir
                    PreparedStatement ps4 = conn.prepareStatement("DELETE FROM session_kasir WHERE user_id = ?");
                    ps4.setInt(1, userId);
                    ps4.executeUpdate();
                    ps4.close();
                    
                    // 5. Hapus user
                    PreparedStatement ps5 = conn.prepareStatement("DELETE FROM users WHERE user_id = ?");
                    ps5.setInt(1, userId);
                    ps5.executeUpdate();
                    ps5.close();
                    
                    // Commit transaction
                    conn.commit();
                    conn.setAutoCommit(true);
                    
                    JOptionPane.showMessageDialog(this, "User dan semua data terkait berhasil dihapus!");
                    loadData();
                    
                } catch (SQLException e) {
                    // Rollback jika terjadi error
                    try {
                        conn.rollback();
                        conn.setAutoCommit(true);
                    } catch (SQLException ex) {
                        ex.printStackTrace();
                    }
                    
                    JOptionPane.showMessageDialog(this, 
                        "Error saat menghapus: " + e.getMessage(), 
                        "Error", 
                        JOptionPane.ERROR_MESSAGE);
                    e.printStackTrace();
                }
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Error: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

class DialogTambahUser extends JDialog {
    private JTextField txtUsername, txtNamaLengkap, txtAlamat, txtNoTelepon;
    private JPasswordField txtPassword, txtKonfirmPassword;
    private JComboBox<String> cmbRole, cmbStatus;
    private JButton btnSimpan, btnBatal;
    
    public DialogTambahUser(JFrame parent) {
        super(parent, "Tambah User", true);
        initComponents();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setSize(450, 500);
        setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        formPanel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Password:"), gbc);
        txtPassword = new JPasswordField(20);
        gbc.gridx = 1;
        formPanel.add(txtPassword, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        txtKonfirmPassword = new JPasswordField(20);
        gbc.gridx = 1;
        formPanel.add(txtKonfirmPassword, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        txtNamaLengkap = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtNamaLengkap, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Alamat:"), gbc);
        txtAlamat = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtAlamat, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("No Telepon:"), gbc);
        txtNoTelepon = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtNoTelepon, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Role:"), gbc);
        cmbRole = new JComboBox<>(new String[]{"admin", "kasir"});
        gbc.gridx = 1;
        formPanel.add(cmbRole, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Status:"), gbc);
        cmbStatus = new JComboBox<>(new String[]{"aktif", "nonaktif"});
        gbc.gridx = 1;
        formPanel.add(cmbStatus, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(46, 204, 113));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setPreferredSize(new Dimension(100, 35));
        btnSimpan.addActionListener(e -> simpan());
        
        btnBatal = new JButton("Batal");
        btnBatal.setBackground(new Color(149, 165, 166));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setPreferredSize(new Dimension(100, 35));
        btnBatal.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnBatal);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void simpan() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());
        String konfirmPassword = new String(txtKonfirmPassword.getPassword());
        String namaLengkap = txtNamaLengkap.getText().trim();
        String alamat = txtAlamat.getText().trim();
        String noTelepon = txtNoTelepon.getText().trim();
        String role = cmbRole.getSelectedItem().toString();
        String status = cmbStatus.getSelectedItem().toString();
        
        if (username.isEmpty() || password.isEmpty() || namaLengkap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username, Password, dan Nama Lengkap harus diisi!");
            return;
        }
        
        if (!password.equals(konfirmPassword)) {
            JOptionPane.showMessageDialog(this, "Password tidak sama!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO users (username, password, nama_lengkap, alamat, no_telepon, role, status) " +
                        "VALUES (?, MD5(?), ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, username);
            ps.setString(2, password);
            ps.setString(3, namaLengkap);
            ps.setString(4, alamat.isEmpty() ? null : alamat);
            ps.setString(5, noTelepon.isEmpty() ? null : noTelepon);
            ps.setString(6, role);
            ps.setString(7, status);
            
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "User berhasil ditambahkan!");
            dispose();
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan!");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }
}

class DialogEditUser extends JDialog {
    private int userId;
    private JTextField txtUsername, txtNamaLengkap, txtAlamat, txtNoTelepon;
    private JPasswordField txtPasswordBaru, txtKonfirmPassword;
    private JComboBox<String> cmbRole, cmbStatus;
    private JCheckBox chkGantiPassword;
    private JButton btnSimpan, btnBatal;
    
    public DialogEditUser(JFrame parent, int userId) {
        super(parent, "Edit User", true);
        this.userId = userId;
        initComponents();
        loadData();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setSize(450, 550);
        setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        formPanel.add(new JLabel("Username:"), gbc);
        txtUsername = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtUsername, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        txtNamaLengkap = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtNamaLengkap, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Alamat:"), gbc);
        txtAlamat = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtAlamat, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("No Telepon:"), gbc);
        txtNoTelepon = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtNoTelepon, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Role:"), gbc);
        cmbRole = new JComboBox<>(new String[]{"admin", "kasir"});
        gbc.gridx = 1;
        formPanel.add(cmbRole, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Status:"), gbc);
        cmbStatus = new JComboBox<>(new String[]{"aktif", "nonaktif"});
        gbc.gridx = 1;
        formPanel.add(cmbStatus, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        chkGantiPassword = new JCheckBox("Ganti Password");
        chkGantiPassword.addActionListener(e -> togglePasswordFields());
        formPanel.add(chkGantiPassword, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Password Baru:"), gbc);
        txtPasswordBaru = new JPasswordField(20);
        txtPasswordBaru.setEnabled(false);
        gbc.gridx = 1;
        formPanel.add(txtPasswordBaru, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        txtKonfirmPassword = new JPasswordField(20);
        txtKonfirmPassword.setEnabled(false);
        gbc.gridx = 1;
        formPanel.add(txtKonfirmPassword, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(52, 152, 219));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setPreferredSize(new Dimension(100, 35));
        btnSimpan.addActionListener(e -> simpan());
        
        btnBatal = new JButton("Batal");
        btnBatal.setBackground(new Color(149, 165, 166));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setPreferredSize(new Dimension(100, 35));
        btnBatal.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnBatal);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void togglePasswordFields() {
        boolean enabled = chkGantiPassword.isSelected();
        txtPasswordBaru.setEnabled(enabled);
        txtKonfirmPassword.setEnabled(enabled);
    }
    
    private void loadData() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM users WHERE user_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                txtUsername.setText(rs.getString("username"));
                txtNamaLengkap.setText(rs.getString("nama_lengkap"));
                txtAlamat.setText(rs.getString("alamat"));
                txtNoTelepon.setText(rs.getString("no_telepon"));
                cmbRole.setSelectedItem(rs.getString("role"));
                cmbStatus.setSelectedItem(rs.getString("status"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void simpan() {
        String username = txtUsername.getText().trim();
        String namaLengkap = txtNamaLengkap.getText().trim();
        String alamat = txtAlamat.getText().trim();
        String noTelepon = txtNoTelepon.getText().trim();
        String role = cmbRole.getSelectedItem().toString();
        String status = cmbStatus.getSelectedItem().toString();
        
        if (username.isEmpty() || namaLengkap.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Username dan Nama Lengkap harus diisi!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql;
            PreparedStatement ps;
            
            if (chkGantiPassword.isSelected()) {
                String password = new String(txtPasswordBaru.getPassword());
                String konfirmPassword = new String(txtKonfirmPassword.getPassword());
                
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Password baru harus diisi!");
                    return;
                }
                
                if (!password.equals(konfirmPassword)) {
                    JOptionPane.showMessageDialog(this, "Password tidak sama!");
                    return;
                }
                
                sql = "UPDATE users SET username = ?, password = MD5(?), nama_lengkap = ?, " +
                      "alamat = ?, no_telepon = ?, role = ?, status = ? WHERE user_id = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, password);
                ps.setString(3, namaLengkap);
                ps.setString(4, alamat.isEmpty() ? null : alamat);
                ps.setString(5, noTelepon.isEmpty() ? null : noTelepon);
                ps.setString(6, role);
                ps.setString(7, status);
                ps.setInt(8, userId);
            } else {
                sql = "UPDATE users SET username = ?, nama_lengkap = ?, alamat = ?, " +
                      "no_telepon = ?, role = ?, status = ? WHERE user_id = ?";
                ps = conn.prepareStatement(sql);
                ps.setString(1, username);
                ps.setString(2, namaLengkap);
                ps.setString(3, alamat.isEmpty() ? null : alamat);
                ps.setString(4, noTelepon.isEmpty() ? null : noTelepon);
                ps.setString(5, role);
                ps.setString(6, status);
                ps.setInt(7, userId);
            }
            
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "User berhasil diupdate!");
            dispose();
        } catch (SQLException e) {
            if (e.getMessage().contains("Duplicate entry")) {
                JOptionPane.showMessageDialog(this, "Username sudah digunakan!");
            } else {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
            e.printStackTrace();
        }
    }
}