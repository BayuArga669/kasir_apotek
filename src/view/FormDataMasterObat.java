package view;

import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;

public class FormDataMasterObat extends JFrame {
    private JTabbedPane tabbedPane;
    
    // Tab Kategori
    private JTable tblKategori;
    private DefaultTableModel modelKategori;
    private JTextField txtKategori, txtDeskKategori, txtSearchKategori;
    
    // Tab Jenis Obat
    private JTable tblJenis;
    private DefaultTableModel modelJenis;
    private JComboBox<String> cmbKategoriJenis, cmbJenisObat;
    private JTextField txtSearchJenis;
    
    // Tab Merk Obat
    private JTable tblMerk;
    private DefaultTableModel modelMerk;
    private JComboBox<String> cmbKategoriMerk, cmbJenisMerk;
    private JTextField txtMerk, txtPabrik, txtSearchMerk;
    
    // Tab Bentuk Obat
    private JTable tblBentuk;
    private DefaultTableModel modelBentuk;
    private JComboBox<String> cmbKategoriBentuk, cmbJenisBentuk, cmbMerkBentuk, cmbBentukObat;
    private JTextField txtSearchBentuk;
    
    public FormDataMasterObat() {
        initComponents();
        loadAllData();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Kelola Data Master Obat");
        setSize(1000, 600);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        tabbedPane = new JTabbedPane();
        
        // Tab Kategori Penyakit
        tabbedPane.addTab("Kategori Penyakit", createKategoriPanel());
        
        // Tab Jenis Obat
        tabbedPane.addTab("Jenis Obat", createJenisPanel());
        
        // Tab Merk Obat
        tabbedPane.addTab("Merk Obat", createMerkPanel());
        
        // Tab Bentuk Obat
        tabbedPane.addTab("Bentuk Obat", createBentukPanel());
        
        add(tabbedPane);
    }
    
    // ==================== PANEL KATEGORI ====================
    private JPanel createKategoriPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Kategori Penyakit"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Nama Kategori:"), gbc);
        gbc.gridx = 1;
        txtKategori = new JTextField(30);
        formPanel.add(txtKategori, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Deskripsi:"), gbc);
        gbc.gridx = 1;
        txtDeskKategori = new JTextField(30);
        formPanel.add(txtDeskKategori, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahKat = createButton("Tambah", new Color(46, 204, 113));
        JButton btnUpdateKat = createButton("Update", new Color(52, 152, 219));
        JButton btnHapusKat = createButton("Hapus", new Color(231, 76, 60));
        JButton btnResetKat = createButton("Reset", new Color(149, 165, 166));
        
        btnTambahKat.addActionListener(e -> tambahKategori());
        btnUpdateKat.addActionListener(e -> updateKategori());
        btnHapusKat.addActionListener(e -> hapusKategori());
        btnResetKat.addActionListener(e -> resetFormKategori());
        
        btnPanel.add(btnTambahKat);
        btnPanel.add(btnUpdateKat);
        btnPanel.add(btnHapusKat);
        btnPanel.add(btnResetKat);
        formPanel.add(btnPanel, gbc);
        
        // Panel Tabel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Daftar Kategori"));
        
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtSearchKategori = new JTextField(20);
        JButton btnSearchKat = createButton("Cari", new Color(52, 152, 219));
        btnSearchKat.addActionListener(e -> loadKategori(txtSearchKategori.getText()));
        searchPanel.add(new JLabel("Cari:"));
        searchPanel.add(txtSearchKategori);
        searchPanel.add(btnSearchKat);
        
        String[] colKategori = {"ID", "Nama Kategori", "Deskripsi"};
        modelKategori = new DefaultTableModel(colKategori, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblKategori = new JTable(modelKategori);
        tblKategori.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) selectKategori();
            }
        });
        
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(new JScrollPane(tblKategori), BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== PANEL JENIS OBAT ====================
    private JPanel createJenisPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Jenis Obat"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Kategori Penyakit:"), gbc);
        gbc.gridx = 1;
        cmbKategoriJenis = new JComboBox<>();
        cmbKategoriJenis.setPreferredSize(new Dimension(300, 25));
        formPanel.add(cmbKategoriJenis, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Jenis Obat:"), gbc);
        gbc.gridx = 1;
        cmbJenisObat = new JComboBox<>(new String[]{"generik", "paten"});
        cmbJenisObat.setPreferredSize(new Dimension(300, 25));
        formPanel.add(cmbJenisObat, gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahJenis = createButton("Tambah", new Color(46, 204, 113));
        JButton btnHapusJenis = createButton("Hapus", new Color(231, 76, 60));
        JButton btnResetJenis = createButton("Reset", new Color(149, 165, 166));
        
        btnTambahJenis.addActionListener(e -> tambahJenis());
        btnHapusJenis.addActionListener(e -> hapusJenis());
        btnResetJenis.addActionListener(e -> resetFormJenis());
        
        btnPanel.add(btnTambahJenis);
        btnPanel.add(btnHapusJenis);
        btnPanel.add(btnResetJenis);
        formPanel.add(btnPanel, gbc);
        
        // Panel Tabel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Daftar Jenis Obat"));
        
        String[] colJenis = {"ID", "Kategori Penyakit", "Jenis Obat"};
        modelJenis = new DefaultTableModel(colJenis, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblJenis = new JTable(modelJenis);
        
        tablePanel.add(new JScrollPane(tblJenis), BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== PANEL MERK OBAT ====================
    private JPanel createMerkPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Merk Obat"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Kategori Penyakit:"), gbc);
        gbc.gridx = 1;
        cmbKategoriMerk = new JComboBox<>();
        cmbKategoriMerk.setPreferredSize(new Dimension(300, 25));
        cmbKategoriMerk.addActionListener(e -> loadJenisForMerk());
        formPanel.add(cmbKategoriMerk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Jenis Obat:"), gbc);
        gbc.gridx = 1;
        cmbJenisMerk = new JComboBox<>();
        cmbJenisMerk.setPreferredSize(new Dimension(300, 25));
        formPanel.add(cmbJenisMerk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Nama Merk:"), gbc);
        gbc.gridx = 1;
        txtMerk = new JTextField(30);
        formPanel.add(txtMerk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Pabrik:"), gbc);
        gbc.gridx = 1;
        txtPabrik = new JTextField(30);
        formPanel.add(txtPabrik, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahMerk = createButton("Tambah", new Color(46, 204, 113));
        JButton btnUpdateMerk = createButton("Update", new Color(52, 152, 219));
        JButton btnHapusMerk = createButton("Hapus", new Color(231, 76, 60));
        JButton btnResetMerk = createButton("Reset", new Color(149, 165, 166));
        
        btnTambahMerk.addActionListener(e -> tambahMerk());
        btnUpdateMerk.addActionListener(e -> updateMerk());
        btnHapusMerk.addActionListener(e -> hapusMerk());
        btnResetMerk.addActionListener(e -> resetFormMerk());
        
        btnPanel.add(btnTambahMerk);
        btnPanel.add(btnUpdateMerk);
        btnPanel.add(btnHapusMerk);
        btnPanel.add(btnResetMerk);
        formPanel.add(btnPanel, gbc);
        
        // Panel Tabel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Daftar Merk Obat"));
        
        String[] colMerk = {"ID", "Jenis ID", "Kategori", "Jenis", "Nama Merk", "Pabrik"};
        modelMerk = new DefaultTableModel(colMerk, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblMerk = new JTable(modelMerk);
        tblMerk.getColumnModel().getColumn(1).setMinWidth(0);
        tblMerk.getColumnModel().getColumn(1).setMaxWidth(0);
        tblMerk.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) selectMerk();
            }
        });
        
        tablePanel.add(new JScrollPane(tblMerk), BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== PANEL BENTUK OBAT ====================
    private JPanel createBentukPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createTitledBorder("Form Bentuk Obat"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.anchor = GridBagConstraints.WEST;
        
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(new JLabel("Kategori Penyakit:"), gbc);
        gbc.gridx = 1;
        cmbKategoriBentuk = new JComboBox<>();
        cmbKategoriBentuk.setPreferredSize(new Dimension(300, 25));
        cmbKategoriBentuk.addActionListener(e -> loadJenisForBentuk());
        formPanel.add(cmbKategoriBentuk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1;
        formPanel.add(new JLabel("Jenis Obat:"), gbc);
        gbc.gridx = 1;
        cmbJenisBentuk = new JComboBox<>();
        cmbJenisBentuk.setPreferredSize(new Dimension(300, 25));
        cmbJenisBentuk.addActionListener(e -> loadMerkForBentuk());
        formPanel.add(cmbJenisBentuk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        formPanel.add(new JLabel("Merk Obat:"), gbc);
        gbc.gridx = 1;
        cmbMerkBentuk = new JComboBox<>();
        cmbMerkBentuk.setPreferredSize(new Dimension(300, 25));
        formPanel.add(cmbMerkBentuk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        formPanel.add(new JLabel("Bentuk Obat:"), gbc);
        gbc.gridx = 1;
        cmbBentukObat = new JComboBox<>(new String[]{"tablet", "kapsul", "cair", "salep", "sirup"});
        cmbBentukObat.setPreferredSize(new Dimension(300, 25));
        formPanel.add(cmbBentukObat, gbc);
        
        gbc.gridx = 1; gbc.gridy = 4;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        JButton btnTambahBentuk = createButton("Tambah", new Color(46, 204, 113));
        JButton btnHapusBentuk = createButton("Hapus", new Color(231, 76, 60));
        JButton btnResetBentuk = createButton("Reset", new Color(149, 165, 166));
        
        btnTambahBentuk.addActionListener(e -> tambahBentuk());
        btnHapusBentuk.addActionListener(e -> hapusBentuk());
        btnResetBentuk.addActionListener(e -> resetFormBentuk());
        
        btnPanel.add(btnTambahBentuk);
        btnPanel.add(btnHapusBentuk);
        btnPanel.add(btnResetBentuk);
        formPanel.add(btnPanel, gbc);
        
        // Panel Tabel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBorder(BorderFactory.createTitledBorder("Daftar Bentuk Obat"));
        
        String[] colBentuk = {"ID", "Merk ID", "Kategori", "Jenis", "Merk", "Bentuk"};
        modelBentuk = new DefaultTableModel(colBentuk, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblBentuk = new JTable(modelBentuk);
        tblBentuk.getColumnModel().getColumn(1).setMinWidth(0);
        tblBentuk.getColumnModel().getColumn(1).setMaxWidth(0);
        
        tablePanel.add(new JScrollPane(tblBentuk), BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== CRUD KATEGORI ====================
    private void loadKategori(String search) {
        modelKategori.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM kategori_penyakit WHERE nama_kategori LIKE ? ORDER BY nama_kategori";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + search + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                modelKategori.addRow(new Object[]{
                    rs.getInt("kategori_id"),
                    rs.getString("nama_kategori"),
                    rs.getString("deskripsi")
                });
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void tambahKategori() {
        String nama = txtKategori.getText().trim();
        String desk = txtDeskKategori.getText().trim();
        
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori harus diisi!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO kategori_penyakit (nama_kategori, deskripsi) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setString(2, desk);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Kategori berhasil ditambahkan!");
            resetFormKategori();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void updateKategori() {
        int row = tblKategori.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diupdate!");
            return;
        }
        
        int id = (int) modelKategori.getValueAt(row, 0);
        String nama = txtKategori.getText().trim();
        String desk = txtDeskKategori.getText().trim();
        
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori harus diisi!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE kategori_penyakit SET nama_kategori = ?, deskripsi = ? WHERE kategori_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nama);
            ps.setString(2, desk);
            ps.setInt(3, id);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Kategori berhasil diupdate!");
            resetFormKategori();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void hapusKategori() {
        int row = tblKategori.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus kategori ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modelKategori.getValueAt(row, 0);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM kategori_penyakit WHERE kategori_id = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                
                JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus!");
                resetFormKategori();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void selectKategori() {
        int row = tblKategori.getSelectedRow();
        if (row != -1) {
            txtKategori.setText(modelKategori.getValueAt(row, 1).toString());
            Object desk = modelKategori.getValueAt(row, 2);
            txtDeskKategori.setText(desk != null ? desk.toString() : "");
        }
    }
    
    private void resetFormKategori() {
        txtKategori.setText("");
        txtDeskKategori.setText("");
        tblKategori.clearSelection();
    }
    
    // ==================== CRUD JENIS OBAT ====================
    private void loadJenis() {
        modelJenis.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT j.*, k.nama_kategori FROM jenis_obat j " +
                        "JOIN kategori_penyakit k ON j.kategori_id = k.kategori_id ORDER BY k.nama_kategori";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                modelJenis.addRow(new Object[]{
                    rs.getInt("jenis_id"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_jenis")
                });
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void tambahJenis() {
        if (cmbKategoriJenis.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu!");
            return;
        }
        
        String selected = cmbKategoriJenis.getSelectedItem().toString();
        int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
        String jenis = cmbJenisObat.getSelectedItem().toString();
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO jenis_obat (kategori_id, nama_jenis) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ps.setString(2, jenis);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Jenis obat berhasil ditambahkan!");
            resetFormJenis();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void hapusJenis() {
        int row = tblJenis.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus jenis obat ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modelJenis.getValueAt(row, 0);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM jenis_obat WHERE jenis_id = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                
                JOptionPane.showMessageDialog(this, "Jenis obat berhasil dihapus!");
                resetFormJenis();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void resetFormJenis() {
        cmbKategoriJenis.setSelectedIndex(0);
        cmbJenisObat.setSelectedIndex(0);
        tblJenis.clearSelection();
    }
    
    // ==================== CRUD MERK OBAT ====================
    private void loadMerk() {
        modelMerk.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT m.*, j.nama_jenis, k.nama_kategori FROM merk_obat m " +
                        "JOIN jenis_obat j ON m.jenis_id = j.jenis_id " +
                        "JOIN kategori_penyakit k ON j.kategori_id = k.kategori_id " +
                        "ORDER BY k.nama_kategori, j.nama_jenis, m.nama_merk";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                modelMerk.addRow(new Object[]{
                    rs.getInt("merk_id"),
                    rs.getInt("jenis_id"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_jenis"),
                    rs.getString("nama_merk"),
                    rs.getString("pabrik")
                });
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void loadJenisForMerk() {
        cmbJenisMerk.removeAllItems();
        if (cmbKategoriMerk.getSelectedItem() == null) return;
        
        String selected = cmbKategoriMerk.getSelectedItem().toString();
        int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM jenis_obat WHERE kategori_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbJenisMerk.addItem(rs.getInt("jenis_id") + " - " + rs.getString("nama_jenis"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void tambahMerk() {
        if (cmbJenisMerk.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dan jenis terlebih dahulu!");
            return;
        }
        
        String selected = cmbJenisMerk.getSelectedItem().toString();
        int jenisId = Integer.parseInt(selected.split(" - ")[0]);
        String merk = txtMerk.getText().trim();
        String pabrik = txtPabrik.getText().trim();
        
        if (merk.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama merk harus diisi!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO merk_obat (jenis_id, nama_merk, pabrik) VALUES (?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jenisId);
            ps.setString(2, merk);
            ps.setString(3, pabrik);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Merk obat berhasil ditambahkan!");
            resetFormMerk();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void updateMerk() {
        int row = tblMerk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diupdate!");
            return;
        }
        
        if (cmbJenisMerk.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dan jenis terlebih dahulu!");
            return;
        }
        
        int id = (int) modelMerk.getValueAt(row, 0);
        String selected = cmbJenisMerk.getSelectedItem().toString();
        int jenisId = Integer.parseInt(selected.split(" - ")[0]);
        String merk = txtMerk.getText().trim();
        String pabrik = txtPabrik.getText().trim();
        
        if (merk.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama merk harus diisi!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE merk_obat SET jenis_id = ?, nama_merk = ?, pabrik = ? WHERE merk_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jenisId);
            ps.setString(2, merk);
            ps.setString(3, pabrik);
            ps.setInt(4, id);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Merk obat berhasil diupdate!");
            resetFormMerk();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void hapusMerk() {
        int row = tblMerk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus merk obat ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modelMerk.getValueAt(row, 0);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM merk_obat WHERE merk_id = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                
                JOptionPane.showMessageDialog(this, "Merk obat berhasil dihapus!");
                resetFormMerk();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void selectMerk() {
        int row = tblMerk.getSelectedRow();
        if (row != -1) {
            // Set kategori
            String kategori = modelMerk.getValueAt(row, 2).toString();
            for (int i = 0; i < cmbKategoriMerk.getItemCount(); i++) {
                if (cmbKategoriMerk.getItemAt(i).contains(kategori)) {
                    cmbKategoriMerk.setSelectedIndex(i);
                    break;
                }
            }
            
            // Set jenis
            int jenisId = (int) modelMerk.getValueAt(row, 1);
            String jenis = modelMerk.getValueAt(row, 3).toString();
            for (int i = 0; i < cmbJenisMerk.getItemCount(); i++) {
                if (cmbJenisMerk.getItemAt(i).startsWith(jenisId + " - ")) {
                    cmbJenisMerk.setSelectedIndex(i);
                    break;
                }
            }
            
            txtMerk.setText(modelMerk.getValueAt(row, 4).toString());
            Object pabrik = modelMerk.getValueAt(row, 5);
            txtPabrik.setText(pabrik != null ? pabrik.toString() : "");
        }
    }
    
    private void resetFormMerk() {
        if (cmbKategoriMerk.getItemCount() > 0) cmbKategoriMerk.setSelectedIndex(0);
        txtMerk.setText("");
        txtPabrik.setText("");
        tblMerk.clearSelection();
    }
    
    // ==================== CRUD BENTUK OBAT ====================
    private void loadBentuk() {
        modelBentuk.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT b.*, m.nama_merk, j.nama_jenis, k.nama_kategori FROM bentuk_obat b " +
                        "JOIN merk_obat m ON b.merk_id = m.merk_id " +
                        "JOIN jenis_obat j ON m.jenis_id = j.jenis_id " +
                        "JOIN kategori_penyakit k ON j.kategori_id = k.kategori_id " +
                        "ORDER BY k.nama_kategori, j.nama_jenis, m.nama_merk, b.nama_bentuk";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                modelBentuk.addRow(new Object[]{
                    rs.getInt("bentuk_id"),
                    rs.getInt("merk_id"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_jenis"),
                    rs.getString("nama_merk"),
                    rs.getString("nama_bentuk")
                });
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void loadJenisForBentuk() {
        cmbJenisBentuk.removeAllItems();
        cmbMerkBentuk.removeAllItems();
        if (cmbKategoriBentuk.getSelectedItem() == null) return;
        
        String selected = cmbKategoriBentuk.getSelectedItem().toString();
        int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM jenis_obat WHERE kategori_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbJenisBentuk.addItem(rs.getInt("jenis_id") + " - " + rs.getString("nama_jenis"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadMerkForBentuk() {
        cmbMerkBentuk.removeAllItems();
        if (cmbJenisBentuk.getSelectedItem() == null) return;
        
        String selected = cmbJenisBentuk.getSelectedItem().toString();
        int jenisId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM merk_obat WHERE jenis_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jenisId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbMerkBentuk.addItem(rs.getInt("merk_id") + " - " + rs.getString("nama_merk"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void tambahBentuk() {
        if (cmbMerkBentuk.getSelectedItem() == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori, jenis, dan merk terlebih dahulu!");
            return;
        }
        
        String selected = cmbMerkBentuk.getSelectedItem().toString();
        int merkId = Integer.parseInt(selected.split(" - ")[0]);
        String bentuk = cmbBentukObat.getSelectedItem().toString();
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO bentuk_obat (merk_id, nama_bentuk) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, merkId);
            ps.setString(2, bentuk);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Bentuk obat berhasil ditambahkan!");
            resetFormBentuk();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
        }
    }
    
    private void hapusBentuk() {
        int row = tblBentuk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this, "Hapus bentuk obat ini?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            int id = (int) modelBentuk.getValueAt(row, 0);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM bentuk_obat WHERE bentuk_id = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, id);
                ps.executeUpdate();
                ps.close();
                
                JOptionPane.showMessageDialog(this, "Bentuk obat berhasil dihapus!");
                resetFormBentuk();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }
    
    private void resetFormBentuk() {
        if (cmbKategoriBentuk.getItemCount() > 0) cmbKategoriBentuk.setSelectedIndex(0);
        cmbBentukObat.setSelectedIndex(0);
        tblBentuk.clearSelection();
    }
    
    // ==================== HELPER METHODS ====================
    private void loadAllData() {
        loadKategori("");
        loadJenis();
        loadMerk();
        loadBentuk();
        loadComboKategori();
    }
    
    private void loadComboKategori() {
        cmbKategoriJenis.removeAllItems();
        cmbKategoriMerk.removeAllItems();
        cmbKategoriBentuk.removeAllItems();
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM kategori_penyakit ORDER BY nama_kategori";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                String item = rs.getInt("kategori_id") + " - " + rs.getString("nama_kategori");
                cmbKategoriJenis.addItem(item);
                cmbKategoriMerk.addItem(item);
                cmbKategoriBentuk.addItem(item);
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 30));
        return button;
    }
}