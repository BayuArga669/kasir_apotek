package view;

import config.DatabaseConnection;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.text.*;

// Dokumen khusus untuk input angka saja
class NumericDocument extends PlainDocument {
    @Override
    public void insertString(int offs, String str, AttributeSet a) throws BadLocationException {
        if (str == null) return;
        StringBuilder filtered = new StringBuilder();
        for (char c : str.toCharArray()) {
            if (Character.isDigit(c)) {
                filtered.append(c);
            }
        }
        super.insertString(offs, filtered.toString(), a);
    }
}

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
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        JLabel lblTitle = new JLabel("DATA USER");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 22));
        lblTitle.setHorizontalAlignment(SwingConstants.CENTER);
        
        String[] columns = {"ID", "Username", "Nama Lengkap", "Alamat", "No Telepon", "Role", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableUser = new JTable(tableModel);
        tableUser.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableUser.setRowHeight(25);
        tableUser.getTableHeader().setReorderingAllowed(false);
        tableUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        
        // Atur lebar kolom
        tableUser.getColumnModel().getColumn(0).setPreferredWidth(40);  // ID
        tableUser.getColumnModel().getColumn(1).setPreferredWidth(120); // Username
        tableUser.getColumnModel().getColumn(2).setPreferredWidth(160); // Nama
        tableUser.getColumnModel().getColumn(3).setPreferredWidth(220); // Alamat
        tableUser.getColumnModel().getColumn(4).setPreferredWidth(120); // No Telepon
        tableUser.getColumnModel().getColumn(5).setPreferredWidth(80);  // Role
        tableUser.getColumnModel().getColumn(6).setPreferredWidth(80);  // Status
        
        JScrollPane scrollPane = new JScrollPane(tableUser);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Daftar User"));
        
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
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setPreferredSize(new Dimension(110, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
            JOptionPane.showMessageDialog(this, "Gagal memuat data: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Pilih user yang akan diedit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Pilih user yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int userId = (int) tableModel.getValueAt(selectedRow, 0);
        String username = (String) tableModel.getValueAt(selectedRow, 1);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            int countLog = 0, countSession = 0, countTransaksi = 0;
            
            PreparedStatement psCount = conn.prepareStatement("SELECT COUNT(*) FROM log_aktivitas WHERE user_id = ?");
            psCount.setInt(1, userId);
            ResultSet rs = psCount.executeQuery();
            if (rs.next()) countLog = rs.getInt(1);
            rs.close(); psCount.close();
            
            psCount = conn.prepareStatement("SELECT COUNT(*) FROM session_kasir WHERE user_id = ?");
            psCount.setInt(1, userId);
            rs = psCount.executeQuery();
            if (rs.next()) countSession = rs.getInt(1);
            rs.close(); psCount.close();
            
            psCount = conn.prepareStatement("SELECT COUNT(*) FROM transaksi WHERE user_id = ?");
            psCount.setInt(1, userId);
            rs = psCount.executeQuery();
            if (rs.next()) countTransaksi = rs.getInt(1);
            rs.close(); psCount.close();
            
            String warningMessage = "Apakah Anda yakin ingin menghapus user: " + username + "?\n\n";
            if (countLog > 0 || countSession > 0 || countTransaksi > 0) {
                warningMessage += "⚠ PERINGATAN: User ini memiliki data terkait:\n";
                if (countLog > 0) warningMessage += "- " + countLog + " log aktivitas\n";
                if (countSession > 0) warningMessage += "- " + countSession + " sesi kasir\n";
                if (countTransaksi > 0) warningMessage += "- " + countTransaksi + " transaksi\n";
                warningMessage += "\nSemua data terkait akan DIHAPUS PERMANEN!";
            }
            
            int confirm = JOptionPane.showConfirmDialog(this, 
                warningMessage, 
                "Konfirmasi Penghapusan", 
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (confirm == JOptionPane.YES_OPTION) {
                conn.setAutoCommit(false);
                
                try {
                    // Hapus data terkait dalam urutan yang benar
                    PreparedStatement ps;
                    
                    // 1. Hapus detail transaksi
                    ps = conn.prepareStatement(
                        "DELETE dt FROM detail_transaksi dt " +
                        "INNER JOIN transaksi t ON dt.transaksi_id = t.transaksi_id " +
                        "WHERE t.user_id = ?");
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    ps.close();
                    
                    // 2. Hapus transaksi
                    ps = conn.prepareStatement("DELETE FROM transaksi WHERE user_id = ?");
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    ps.close();
                    
                    // 3. Hapus log aktivitas
                    ps = conn.prepareStatement("DELETE FROM log_aktivitas WHERE user_id = ?");
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    ps.close();
                    
                    // 4. Hapus sesi kasir
                    ps = conn.prepareStatement("DELETE FROM session_kasir WHERE user_id = ?");
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    ps.close();
                    
                    // 5. Hapus user
                    ps = conn.prepareStatement("DELETE FROM users WHERE user_id = ?");
                    ps.setInt(1, userId);
                    ps.executeUpdate();
                    ps.close();
                    
                    conn.commit();
                    conn.setAutoCommit(true);
                    
                    JOptionPane.showMessageDialog(this, 
                        "User dan semua data terkait berhasil dihapus!", 
                        "Sukses", 
                        JOptionPane.INFORMATION_MESSAGE);
                    loadData();
                    
                } catch (SQLException e) {
                    conn.rollback();
                    conn.setAutoCommit(true);
                    throw e;
                }
            }
            
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Gagal menghapus user: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}

// ==========================================
// Dialog Tambah User
// ==========================================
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
        setSize(480, 540);
        setLayout(new BorderLayout(15, 15));
        setResizable(false);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Tambah User"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Baris 0: Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtUsername = new JTextField(20);
        formPanel.add(txtUsername, gbc);
        
        // Baris 1: Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPassword = new JPasswordField(20);
        formPanel.add(txtPassword, gbc);
        
        // Baris 2: Konfirmasi Password
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtKonfirmPassword = new JPasswordField(20);
        formPanel.add(txtKonfirmPassword, gbc);
        
        // Baris 3: Nama Lengkap
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNamaLengkap = new JTextField(20);
        formPanel.add(txtNamaLengkap, gbc);
        
        // Baris 4: Alamat
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtAlamat = new JTextField(20);
        formPanel.add(txtAlamat, gbc);
        
        // Baris 5: No Telepon
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formPanel.add(new JLabel("No Telepon:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNoTelepon = new JTextField(20);
        txtNoTelepon.setDocument(new NumericDocument()); // ✅ Numeric only
        txtNoTelepon.setToolTipText("Contoh: 081234567890");
        formPanel.add(txtNoTelepon, gbc);
        
        // Baris 6: Role
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbRole = new JComboBox<>(new String[]{"admin", "kasir"});
        formPanel.add(cmbRole, gbc);
        
        // Baris 7: Status
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbStatus = new JComboBox<>(new String[]{"aktif", "nonaktif"});
        formPanel.add(cmbStatus, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(46, 204, 113));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setPreferredSize(new Dimension(110, 38));
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpan.addActionListener(e -> simpan());
        
        btnBatal = new JButton("Batal");
        btnBatal.setBackground(new Color(149, 165, 166));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBatal.setPreferredSize(new Dimension(110, 38));
        btnBatal.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBatal.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnBatal);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // Auto-focus ke field pertama
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }
    
    private void simpan() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();
        String konfirmPassword = new String(txtKonfirmPassword.getPassword()).trim();
        String namaLengkap = txtNamaLengkap.getText().trim();
        String alamat = txtAlamat.getText().trim();
        String noTelepon = txtNoTelepon.getText().trim();
        String role = cmbRole.getSelectedItem().toString();
        String status = cmbStatus.getSelectedItem().toString();
        
        // Validasi wajib
        if (username.isEmpty() || password.isEmpty() || namaLengkap.isEmpty()) {
            JOptionPane.showMessageDialog(this, 
                "Username, Password, dan Nama Lengkap harus diisi!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (!password.equals(konfirmPassword)) {
            JOptionPane.showMessageDialog(this, 
                "Password dan Konfirmasi Password tidak sama!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validasi no telepon: jika diisi, minimal 10 digit
        if (!noTelepon.isEmpty() && noTelepon.length() < 10) {
            JOptionPane.showMessageDialog(this, 
                "No Telepon minimal 10 digit angka!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            txtNoTelepon.requestFocus();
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
            
            JOptionPane.showMessageDialog(this, 
                "User berhasil ditambahkan!", 
                "Sukses", 
                JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("duplicate entry") && e.getMessage().contains("username")) {
                JOptionPane.showMessageDialog(this, 
                    "Username '" + username + "' sudah digunakan!", 
                    "Duplikasi", 
                    JOptionPane.WARNING_MESSAGE);
                txtUsername.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Gagal menyimpan: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }
}

// ==========================================
// Dialog Edit User
// ==========================================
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
        setSize(480, 580);
        setLayout(new BorderLayout(15, 15));
        setResizable(false);
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Edit User"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Baris 0: Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0;
        formPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtUsername = new JTextField(20);
        formPanel.add(txtUsername, gbc);
        
        // Baris 1: Nama Lengkap
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        formPanel.add(new JLabel("Nama Lengkap:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNamaLengkap = new JTextField(20);
        formPanel.add(txtNamaLengkap, gbc);
        
        // Baris 2: Alamat
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        formPanel.add(new JLabel("Alamat:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtAlamat = new JTextField(20);
        formPanel.add(txtAlamat, gbc);
        
        // Baris 3: No Telepon
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        formPanel.add(new JLabel("No Telepon:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtNoTelepon = new JTextField(20);
        txtNoTelepon.setDocument(new NumericDocument()); // ✅ Numeric only
        txtNoTelepon.setToolTipText("Contoh: 081234567890");
        formPanel.add(txtNoTelepon, gbc);
        
        // Baris 4: Role
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        formPanel.add(new JLabel("Role:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbRole = new JComboBox<>(new String[]{"admin", "kasir"});
        formPanel.add(cmbRole, gbc);
        
        // Baris 5: Status
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0;
        formPanel.add(new JLabel("Status:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        cmbStatus = new JComboBox<>(new String[]{"aktif", "nonaktif"});
        formPanel.add(cmbStatus, gbc);
        
        // Baris 6: Checkbox Ganti Password
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0; gbc.gridwidth = 2;
        chkGantiPassword = new JCheckBox("Ubah Password");
        chkGantiPassword.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        chkGantiPassword.addActionListener(e -> togglePasswordFields());
        formPanel.add(chkGantiPassword, gbc);
        
        // Baris 7: Password Baru
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0; gbc.gridwidth = 1;
        formPanel.add(new JLabel("Password Baru:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtPasswordBaru = new JPasswordField(20);
        txtPasswordBaru.setEnabled(false);
        formPanel.add(txtPasswordBaru, gbc);
        
        // Baris 8: Konfirmasi Password
        gbc.gridx = 0; gbc.gridy = 8; gbc.weightx = 0;
        formPanel.add(new JLabel("Konfirmasi Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        txtKonfirmPassword = new JPasswordField(20);
        txtKonfirmPassword.setEnabled(false);
        formPanel.add(txtKonfirmPassword, gbc);
        
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        btnSimpan = new JButton("Simpan");
        btnSimpan.setBackground(new Color(52, 152, 219));
        btnSimpan.setForeground(Color.WHITE);
        btnSimpan.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnSimpan.setPreferredSize(new Dimension(110, 38));
        btnSimpan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSimpan.addActionListener(e -> simpan());
        
        btnBatal = new JButton("Batal");
        btnBatal.setBackground(new Color(149, 165, 166));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBatal.setPreferredSize(new Dimension(110, 38));
        btnBatal.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBatal.addActionListener(e -> dispose());
        
        buttonPanel.add(btnSimpan);
        buttonPanel.add(btnBatal);
        
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        SwingUtilities.invokeLater(() -> txtUsername.requestFocusInWindow());
    }
    
    private void togglePasswordFields() {
        boolean enabled = chkGantiPassword.isSelected();
        txtPasswordBaru.setEnabled(enabled);
        txtKonfirmPassword.setEnabled(enabled);
        if (enabled) {
            txtPasswordBaru.requestFocusInWindow();
        }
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
            JOptionPane.showMessageDialog(this, 
                "Gagal memuat data user: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, 
                "Username dan Nama Lengkap harus diisi!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        // Validasi no telepon
        if (!noTelepon.isEmpty() && noTelepon.length() < 10) {
            JOptionPane.showMessageDialog(this, 
                "No Telepon minimal 10 digit angka!", 
                "Validasi Gagal", 
                JOptionPane.WARNING_MESSAGE);
            txtNoTelepon.requestFocus();
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql;
            PreparedStatement ps;
            
            if (chkGantiPassword.isSelected()) {
                String password = new String(txtPasswordBaru.getPassword()).trim();
                String konfirmPassword = new String(txtKonfirmPassword.getPassword()).trim();
                
                if (password.isEmpty()) {
                    JOptionPane.showMessageDialog(this, 
                        "Password baru harus diisi!", 
                        "Validasi Gagal", 
                        JOptionPane.WARNING_MESSAGE);
                    txtPasswordBaru.requestFocus();
                    return;
                }
                
                if (!password.equals(konfirmPassword)) {
                    JOptionPane.showMessageDialog(this, 
                        "Password baru dan konfirmasi tidak sama!", 
                        "Validasi Gagal", 
                        JOptionPane.WARNING_MESSAGE);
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
            
            int rows = ps.executeUpdate();
            ps.close();
            
            if (rows > 0) {
                JOptionPane.showMessageDialog(this, 
                    "Data user berhasil diperbarui!", 
                    "Sukses", 
                    JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Tidak ada perubahan data.", 
                    "Info", 
                    JOptionPane.INFORMATION_MESSAGE);
            }
        } catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("duplicate entry") && e.getMessage().contains("username")) {
                JOptionPane.showMessageDialog(this, 
                    "Username '" + username + "' sudah digunakan oleh user lain!", 
                    "Duplikasi", 
                    JOptionPane.WARNING_MESSAGE);
                txtUsername.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, 
                    "Gagal memperbarui: " + e.getMessage(), 
                    "Error", 
                    JOptionPane.ERROR_MESSAGE);
            }
            e.printStackTrace();
        }
    }
}