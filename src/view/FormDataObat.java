//FormDataObat.java
package view;

import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import com.toedter.calendar.JDateChooser;

public class FormDataObat extends JFrame {
    private JTable tableObat;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch, btnTambah, btnEdit, btnHapus, btnRefresh;
    
    public FormDataObat() {
        initComponents();
        loadData("");
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Kelola Data Obat");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Panel utama
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel header
        JPanel headerPanel = new JPanel(new BorderLayout());
        JLabel lblTitle = new JLabel("DATA OBAT");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        // Panel pencarian
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        txtSearch = new JTextField(20);
        btnSearch = new JButton("Cari");
        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
        searchPanel.add(new JLabel("Pencarian:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        headerPanel.add(searchPanel, BorderLayout.EAST);
        
        // Tabel
        String[] columns = {"ID", "Kode Obat", "Nama Obat", "Kategori", "Jenis", 
            "Merk", "Bentuk", "Ukuran", "Harga Beli", "Harga Jual", "Stok", "Status Stok"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableObat = new JTable(tableModel);
        tableObat.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableObat.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(2).setPreferredWidth(200);
        JScrollPane scrollPane = new JScrollPane(tableObat);
        
        // Panel tombol
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnTambah = createButton("Tambah", new Color(46, 204, 113));
        btnEdit = createButton("Edit", new Color(52, 152, 219));
        btnHapus = createButton("Hapus", new Color(231, 76, 60));
        btnRefresh = createButton("Refresh", new Color(149, 165, 166));
        
        btnTambah.addActionListener(e -> tambahObat());
        btnEdit.addActionListener(e -> editObat());
        btnHapus.addActionListener(e -> hapusObat());
        btnRefresh.addActionListener(e -> loadData(""));
        
        buttonPanel.add(btnTambah);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnRefresh);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
        
        // Enter untuk search
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));
    }
    
    private JButton createButton(String text, Color color) {
        JButton button = new JButton(text);
        button.setBackground(color);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(100, 35));
        return button;
    }
    
    private void loadData(String search) {
        tableModel.setRowCount(0);
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM view_obat_lengkap WHERE " +
                        "kode_obat LIKE ? OR nama_lengkap LIKE ? OR " +
                        "nama_merk LIKE ? OR kategori_penyakit LIKE ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            String searchPattern = "%" + search + "%";
            ps.setString(1, searchPattern);
            ps.setString(2, searchPattern);
            ps.setString(3, searchPattern);
            ps.setString(4, searchPattern);
            
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("obat_id"),
                    rs.getString("kode_obat"),
                    rs.getString("nama_lengkap"),
                    rs.getString("kategori_penyakit"),
                    rs.getString("jenis_obat"),
                    rs.getString("nama_merk"),
                    rs.getString("nama_bentuk"),
                    rs.getString("ukuran"),
                    String.format("Rp %,.0f", rs.getDouble("harga_beli")),
                    String.format("Rp %,.0f", rs.getDouble("harga_jual")),
                    rs.getInt("stok"),
                    rs.getString("status_stok")
                };
                tableModel.addRow(row);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void tambahObat() {
        DialogTambahObat dialog = new DialogTambahObat(this);
        dialog.setVisible(true);
        loadData("");
    }
    
    private void editObat() {
        int selectedRow = tableObat.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang akan diedit!");
            return;
        }
        
        int obatId = (int) tableModel.getValueAt(selectedRow, 0);
        DialogEditObat dialog = new DialogEditObat(this, obatId);
        dialog.setVisible(true);
        loadData("");
    }
    
    private void hapusObat() {
        int selectedRow = tableObat.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih obat yang akan dihapus!");
            return;
        }
        
        int obatId = (int) tableModel.getValueAt(selectedRow, 0);
        String namaObat = (String) tableModel.getValueAt(selectedRow, 2);
        
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Hapus obat: " + namaObat + "?", 
            "Konfirmasi Hapus", 
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM obat WHERE obat_id = ?";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, obatId);
                ps.executeUpdate();
                ps.close();
                
                JOptionPane.showMessageDialog(this, "Obat berhasil dihapus!");
                loadData("");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
                e.printStackTrace();
            }
        }
    }
}

// Dialog Tambah Obat
class DialogTambahObat extends JDialog {
    private JComboBox<String> cmbKategori, cmbJenis, cmbMerk, cmbBentuk;
    private JTextField txtUkuran, txtKodeObat, txtHargaBeli, txtHargaJual, txtStok, txtStokMin;
    private JDateChooser dateKadaluarsa;
    private JTextArea txtDeskripsi;
    private JButton btnSimpan, btnBatal;
    
    public DialogTambahObat(JFrame parent) {
        super(parent, "Tambah Obat", true);
        initComponents();
        loadKategori();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setSize(600, 700);
        setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.anchor = GridBagConstraints.WEST;
        
        // Form fields
        addFormField(formPanel, gbc, "Kategori Penyakit:");
        cmbKategori = new JComboBox<>();
        cmbKategori.addActionListener(e -> loadJenis());
        gbc.gridx = 1;
        formPanel.add(cmbKategori, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Jenis Obat:");
        cmbJenis = new JComboBox<>();
        cmbJenis.addActionListener(e -> loadMerk());
        gbc.gridx = 1;
        formPanel.add(cmbJenis, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Merk Obat:");
        cmbMerk = new JComboBox<>();
        cmbMerk.addActionListener(e -> loadBentuk());
        gbc.gridx = 1;
        formPanel.add(cmbMerk, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Bentuk Obat:");
        cmbBentuk = new JComboBox<>();
        gbc.gridx = 1;
        formPanel.add(cmbBentuk, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Ukuran:");
        txtUkuran = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtUkuran, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Kode Obat:");
        txtKodeObat = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtKodeObat, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Harga Beli:");
        txtHargaBeli = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtHargaBeli, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Harga Jual:");
        txtHargaJual = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtHargaJual, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Stok:");
        txtStok = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtStok, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Stok Minimum:");
        txtStokMin = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtStokMin, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Tanggal Kadaluarsa:");
        dateKadaluarsa = new JDateChooser();
        dateKadaluarsa.setDateFormatString("yyyy-MM-dd");
        gbc.gridx = 1;
        formPanel.add(dateKadaluarsa, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Deskripsi:");
        txtDeskripsi = new JTextArea(3, 20);
        txtDeskripsi.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(txtDeskripsi), gbc);
        
        // Panel tombol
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
        
        add(new JScrollPane(formPanel), BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);
    }
    
    private void loadKategori() {
        cmbKategori.removeAllItems();
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM kategori_penyakit ORDER BY nama_kategori";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            while (rs.next()) {
                cmbKategori.addItem(rs.getInt("kategori_id") + " - " + rs.getString("nama_kategori"));
            }
            rs.close();
            st.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadJenis() {
        cmbJenis.removeAllItems();
        if (cmbKategori.getSelectedItem() == null) return;
        
        String selected = cmbKategori.getSelectedItem().toString();
        int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM jenis_obat WHERE kategori_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbJenis.addItem(rs.getInt("jenis_id") + " - " + rs.getString("nama_jenis"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadMerk() {
        cmbMerk.removeAllItems();
        if (cmbJenis.getSelectedItem() == null) return;
        
        String selected = cmbJenis.getSelectedItem().toString();
        int jenisId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM merk_obat WHERE jenis_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jenisId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbMerk.addItem(rs.getInt("merk_id") + " - " + rs.getString("nama_merk"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadBentuk() {
        cmbBentuk.removeAllItems();
        if (cmbMerk.getSelectedItem() == null) return;
        
        String selected = cmbMerk.getSelectedItem().toString();
        int merkId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM bentuk_obat WHERE merk_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, merkId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbBentuk.addItem(rs.getInt("bentuk_id") + " - " + rs.getString("nama_bentuk"));
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void simpan() {
        try {
            if (cmbBentuk.getSelectedItem() == null) {
                JOptionPane.showMessageDialog(this, "Lengkapi semua data!");
                return;
            }
            
            String selectedBentuk = cmbBentuk.getSelectedItem().toString();
            int bentukId = Integer.parseInt(selectedBentuk.split(" - ")[0]);
            
            String ukuran = txtUkuran.getText().trim();
            String kodeObat = txtKodeObat.getText().trim();
            double hargaBeli = Double.parseDouble(txtHargaBeli.getText());
            double hargaJual = Double.parseDouble(txtHargaJual.getText());
            int stok = Integer.parseInt(txtStok.getText());
            int stokMin = Integer.parseInt(txtStokMin.getText());
            
            if (ukuran.isEmpty() || kodeObat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ukuran dan Kode Obat harus diisi!");
                return;
            }
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO obat (bentuk_id, ukuran, kode_obat, harga_beli, harga_jual, " +
                        "stok, stok_minimum, tanggal_kadaluarsa, deskripsi) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bentukId);
            ps.setString(2, ukuran);
            ps.setString(3, kodeObat);
            ps.setDouble(4, hargaBeli);
            ps.setDouble(5, hargaJual);
            ps.setInt(6, stok);
            ps.setInt(7, stokMin);
            
            if (dateKadaluarsa.getDate() != null) {
                ps.setDate(8, new java.sql.Date(dateKadaluarsa.getDate().getTime()));
            } else {
                ps.setNull(8, Types.DATE);
            }
            
            ps.setString(9, txtDeskripsi.getText());
            
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Obat berhasil ditambahkan!");
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format angka tidak valid!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}

// Dialog Edit Obat
class DialogEditObat extends JDialog {
    private int obatId;
    private JTextField txtUkuran, txtKodeObat, txtHargaBeli, txtHargaJual, txtStok, txtStokMin;
    private JDateChooser dateKadaluarsa;
    private JTextArea txtDeskripsi;
    private JLabel lblNamaObat;
    private JButton btnSimpan, btnBatal;
    
    public DialogEditObat(JFrame parent, int obatId) {
        super(parent, "Edit Obat", true);
        this.obatId = obatId;
        initComponents();
        loadData();
        setLocationRelativeTo(parent);
    }
    
    private void initComponents() {
        setSize(500, 550);
        setLayout(new BorderLayout(10, 10));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        addFormField(formPanel, gbc, "Nama Obat:");
        lblNamaObat = new JLabel();
        lblNamaObat.setFont(new Font("Arial", Font.BOLD, 12));
        gbc.gridx = 1;
        formPanel.add(lblNamaObat, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Ukuran:");
        txtUkuran = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtUkuran, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Kode Obat:");
        txtKodeObat = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtKodeObat, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Harga Beli:");
        txtHargaBeli = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtHargaBeli, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Harga Jual:");
        txtHargaJual = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtHargaJual, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Stok:");
        txtStok = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtStok, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Stok Minimum:");
        txtStokMin = new JTextField(20);
        gbc.gridx = 1;
        formPanel.add(txtStokMin, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Tanggal Kadaluarsa:");
        dateKadaluarsa = new JDateChooser();
        dateKadaluarsa.setDateFormatString("yyyy-MM-dd");
        gbc.gridx = 1;
        formPanel.add(dateKadaluarsa, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        addFormField(formPanel, gbc, "Deskripsi:");
        txtDeskripsi = new JTextArea(3, 20);
        txtDeskripsi.setBorder(BorderFactory.createLineBorder(Color.GRAY));
        gbc.gridx = 1;
        formPanel.add(new JScrollPane(txtDeskripsi), gbc);
        
        // Panel tombol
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
    
    private void addFormField(JPanel panel, GridBagConstraints gbc, String label) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 12));
        panel.add(lbl, gbc);
    }
    
    private void loadData() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT o.*, v.nama_lengkap FROM obat o " +
                        "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id WHERE o.obat_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, obatId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                lblNamaObat.setText(rs.getString("nama_lengkap"));
                txtUkuran.setText(rs.getString("ukuran"));
                txtKodeObat.setText(rs.getString("kode_obat"));
                txtHargaBeli.setText(String.valueOf(rs.getDouble("harga_beli")));
                txtHargaJual.setText(String.valueOf(rs.getDouble("harga_jual")));
                txtStok.setText(String.valueOf(rs.getInt("stok")));
                txtStokMin.setText(String.valueOf(rs.getInt("stok_minimum")));
                
                if (rs.getDate("tanggal_kadaluarsa") != null) {
                    dateKadaluarsa.setDate(rs.getDate("tanggal_kadaluarsa"));
                }
                
                txtDeskripsi.setText(rs.getString("deskripsi"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void simpan() {
        try {
            String ukuran = txtUkuran.getText().trim();
            String kodeObat = txtKodeObat.getText().trim();
            double hargaBeli = Double.parseDouble(txtHargaBeli.getText());
            double hargaJual = Double.parseDouble(txtHargaJual.getText());
            int stok = Integer.parseInt(txtStok.getText());
            int stokMin = Integer.parseInt(txtStokMin.getText());
            
            if (ukuran.isEmpty() || kodeObat.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Ukuran dan Kode Obat harus diisi!");
                return;
            }
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "UPDATE obat SET ukuran = ?, kode_obat = ?, harga_beli = ?, harga_jual = ?, " +
                        "stok = ?, stok_minimum = ?, tanggal_kadaluarsa = ?, deskripsi = ? WHERE obat_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, ukuran);
            ps.setString(2, kodeObat);
            ps.setDouble(3, hargaBeli);
            ps.setDouble(4, hargaJual);
            ps.setInt(5, stok);
            ps.setInt(6, stokMin);
            
            if (dateKadaluarsa.getDate() != null) {
                ps.setDate(7, new java.sql.Date(dateKadaluarsa.getDate().getTime()));
            } else {
                ps.setNull(7, Types.DATE);
            }
            
            ps.setString(8, txtDeskripsi.getText());
            ps.setInt(9, obatId);
            
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Obat berhasil diupdate!");
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format angka tidak valid!");
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
}