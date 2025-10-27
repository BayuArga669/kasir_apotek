package view;

import util.StrukPrinter;
import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.JOptionPane;

public class FormTransaksi extends JFrame {
    
    private JComboBox<String> cmbKategori, cmbJenis, cmbMerk, cmbBentuk, cmbUkuran;
    private JTextField txtKodeObat, txtNamaObat, txtHarga, txtJumlah, txtNamaCustomer;
    private JTextField txtSubtotal, txtDiskon, txtPajak, txtTotal, txtBayar, txtKembalian;
    private JButton btnTambah, btnHapus, btnBayar, btnBatal, btnCariKode;
    private JTable tableKeranjang;
    private DefaultTableModel tableModel;
    private String nomorTransaksi;
    
    public FormTransaksi() {
        initComponents();
        generateNomorTransaksi();
        loadKategori();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Transaksi Penjualan");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("TRANSAKSI PENJUALAN");
        lblTitle.setFont(new Font("Arial", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblInfo = new JLabel("No: " + nomorTransaksi + " | Kasir: " + SessionManager.getCurrentNamaLengkap());
        lblInfo.setFont(new Font("Arial", Font.PLAIN, 14));
        lblInfo.setForeground(Color.WHITE);
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblInfo, BorderLayout.EAST);
        
        // Content Panel (Split Left & Right)
        JPanel contentPanel = new JPanel(new GridLayout(1, 2, 10, 10));
        
        // LEFT PANEL - Pilih Obat
        JPanel leftPanel = new JPanel(new BorderLayout(5, 5));
        leftPanel.setBorder(BorderFactory.createTitledBorder("Pilih Obat"));
        
        JPanel formObatPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        // Kategori
        formObatPanel.add(new JLabel("Kategori Penyakit:"), gbc);
        cmbKategori = new JComboBox<>();
        cmbKategori.addActionListener(e -> loadJenis());
        gbc.gridx = 1;
        formObatPanel.add(cmbKategori, gbc);
        
        // Jenis
        gbc.gridx = 0;
        gbc.gridy++;
        formObatPanel.add(new JLabel("Jenis (Generik/Paten):"), gbc);
        cmbJenis = new JComboBox<>();
        cmbJenis.addActionListener(e -> loadMerk());
        gbc.gridx = 1;
        formObatPanel.add(cmbJenis, gbc);
        
        // Merk
        gbc.gridx = 0;
        gbc.gridy++;
        formObatPanel.add(new JLabel("Merk Obat:"), gbc);
        cmbMerk = new JComboBox<>();
        cmbMerk.addActionListener(e -> loadBentuk());
        gbc.gridx = 1;
        formObatPanel.add(cmbMerk, gbc);
        
        // Bentuk
        gbc.gridx = 0;
        gbc.gridy++;
        formObatPanel.add(new JLabel("Bentuk Obat:"), gbc);
        cmbBentuk = new JComboBox<>();
        cmbBentuk.addActionListener(e -> loadUkuran());
        gbc.gridx = 1;
        formObatPanel.add(cmbBentuk, gbc);
        
        // Ukuran
        gbc.gridx = 0;
        gbc.gridy++;
        formObatPanel.add(new JLabel("Ukuran:"), gbc);
        cmbUkuran = new JComboBox<>();
        cmbUkuran.addActionListener(e -> loadDetailObat());
        gbc.gridx = 1;
        formObatPanel.add(cmbUkuran, gbc);
        
        // Separator
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formObatPanel.add(new JSeparator(), gbc);
        
        // Cari dengan Kode
        gbc.gridy++;
        gbc.gridwidth = 1;
        formObatPanel.add(new JLabel("Atau Cari Kode Obat:"), gbc);
        JPanel panelCari = new JPanel(new FlowLayout(FlowLayout.LEFT, 5, 0));
        txtKodeObat = new JTextField(15);
        btnCariKode = new JButton("Cari");
        btnCariKode.addActionListener(e -> cariObatByKode());
        panelCari.add(txtKodeObat);
        panelCari.add(btnCariKode);
        gbc.gridx = 1;
        formObatPanel.add(panelCari, gbc);
        
        // Detail Obat
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        formObatPanel.add(new JSeparator(), gbc);
        
        gbc.gridy++;
        gbc.gridwidth = 1;
        formObatPanel.add(new JLabel("Nama Obat:"), gbc);
        txtNamaObat = new JTextField(20);
        txtNamaObat.setEditable(false);
        txtNamaObat.setBackground(Color.LIGHT_GRAY);
        gbc.gridx = 1;
        formObatPanel.add(txtNamaObat, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formObatPanel.add(new JLabel("Harga:"), gbc);
        txtHarga = new JTextField(20);
        txtHarga.setEditable(false);
        txtHarga.setBackground(Color.LIGHT_GRAY);
        gbc.gridx = 1;
        formObatPanel.add(txtHarga, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        formObatPanel.add(new JLabel("Jumlah:"), gbc);
        txtJumlah = new JTextField(20);
        gbc.gridx = 1;
        formObatPanel.add(txtJumlah, gbc);
        
        // Tombol Tambah
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        btnTambah = new JButton("Tambah ke Keranjang");
        btnTambah.setBackground(new Color(46, 204, 113));
        btnTambah.setForeground(Color.WHITE);
        btnTambah.setPreferredSize(new Dimension(200, 40));
        btnTambah.addActionListener(e -> tambahKeKeranjang());
        formObatPanel.add(btnTambah, gbc);
        
        leftPanel.add(formObatPanel, BorderLayout.NORTH);
        
        // RIGHT PANEL - Keranjang & Pembayaran
        JPanel rightPanel = new JPanel(new BorderLayout(5, 5));
        
        // Tabel Keranjang
        JPanel keranjangPanel = new JPanel(new BorderLayout());
        keranjangPanel.setBorder(BorderFactory.createTitledBorder("Keranjang Belanja"));
        
        String[] columns = {"ID Obat", "Nama Obat", "Harga", "Jumlah", "Subtotal"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableKeranjang = new JTable(tableModel);
        JScrollPane scrollPane = new JScrollPane(tableKeranjang);
        
        btnHapus = new JButton("Hapus Item");
        btnHapus.setBackground(new Color(231, 76, 60));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.addActionListener(e -> hapusDariKeranjang());
        
        JPanel btnHapusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        btnHapusPanel.add(btnHapus);
        
        keranjangPanel.add(scrollPane, BorderLayout.CENTER);
        keranjangPanel.add(btnHapusPanel, BorderLayout.SOUTH);
        
        // Panel Pembayaran
        JPanel pembayaranPanel = new JPanel(new GridBagLayout());
        pembayaranPanel.setBorder(BorderFactory.createTitledBorder("Pembayaran"));
        
        gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.gridx = 0;
        gbc.gridy = 0;
        
        pembayaranPanel.add(new JLabel("Nama Customer:"), gbc);
        txtNamaCustomer = new JTextField(15);
        gbc.gridx = 1;
        pembayaranPanel.add(txtNamaCustomer, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        pembayaranPanel.add(new JLabel("Subtotal:"), gbc);
        txtSubtotal = new JTextField(15);
        txtSubtotal.setEditable(false);
        txtSubtotal.setBackground(Color.LIGHT_GRAY);
        gbc.gridx = 1;
        pembayaranPanel.add(txtSubtotal, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        pembayaranPanel.add(new JLabel("Diskon (Rp):"), gbc);
        txtDiskon = new JTextField(15);
        txtDiskon.setText("0");
        txtDiskon.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungTotal();
            }
        });
        gbc.gridx = 1;
        pembayaranPanel.add(txtDiskon, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        pembayaranPanel.add(new JLabel("Pajak (Rp):"), gbc);
        txtPajak = new JTextField(15);
        txtPajak.setText("0");
        txtPajak.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungTotal();
            }
        });
        gbc.gridx = 1;
        pembayaranPanel.add(txtPajak, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblTotal = new JLabel("TOTAL:");
        lblTotal.setFont(new Font("Arial", Font.BOLD, 14));
        pembayaranPanel.add(lblTotal, gbc);
        txtTotal = new JTextField(15);
        txtTotal.setEditable(false);
        txtTotal.setBackground(Color.YELLOW);
        txtTotal.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 1;
        pembayaranPanel.add(txtTotal, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        pembayaranPanel.add(new JLabel("Uang Bayar:"), gbc);
        txtBayar = new JTextField(15);
        txtBayar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungKembalian();
            }
        });
        gbc.gridx = 1;
        pembayaranPanel.add(txtBayar, gbc);
        
        gbc.gridx = 0;
        gbc.gridy++;
        JLabel lblKembalian = new JLabel("KEMBALIAN:");
        lblKembalian.setFont(new Font("Arial", Font.BOLD, 14));
        pembayaranPanel.add(lblKembalian, gbc);
        txtKembalian = new JTextField(15);
        txtKembalian.setEditable(false);
        txtKembalian.setBackground(Color.LIGHT_GRAY);
        txtKembalian.setFont(new Font("Arial", Font.BOLD, 14));
        gbc.gridx = 1;
        pembayaranPanel.add(txtKembalian, gbc);
        
        // Tombol Aksi
        gbc.gridx = 0;
        gbc.gridy++;
        gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        btnBayar = new JButton("PROSES BAYAR");
        btnBayar.setBackground(new Color(46, 204, 113));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFont(new Font("Arial", Font.BOLD, 14));
        btnBayar.setPreferredSize(new Dimension(150, 40));
        btnBayar.addActionListener(e -> prosesBayar());
        
        btnBatal = new JButton("BATAL");
        btnBatal.setBackground(new Color(231, 76, 60));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFont(new Font("Arial", Font.BOLD, 14));
        btnBatal.setPreferredSize(new Dimension(150, 40));
        btnBatal.addActionListener(e -> batalTransaksi());
        
        btnPanel.add(btnBayar);
        btnPanel.add(btnBatal);
        pembayaranPanel.add(btnPanel, gbc);
        
        rightPanel.add(keranjangPanel, BorderLayout.CENTER);
        rightPanel.add(pembayaranPanel, BorderLayout.SOUTH);
        
        contentPanel.add(leftPanel);
        contentPanel.add(rightPanel);
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);
        
        add(mainPanel);
        
        // Init values
        txtSubtotal.setText("0");
        txtTotal.setText("0");
        txtKembalian.setText("0");
    }
    
    private void generateNomorTransaksi() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        nomorTransaksi = "TRX" + sdf.format(new Date());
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
        cmbMerk.removeAllItems();
        cmbBentuk.removeAllItems();
        cmbUkuran.removeAllItems();
        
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
        cmbBentuk.removeAllItems();
        cmbUkuran.removeAllItems();
        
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
        cmbUkuran.removeAllItems();
        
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
    
    private void loadUkuran() {
        cmbUkuran.removeAllItems();
        
        if (cmbBentuk.getSelectedItem() == null) return;
        
        String selected = cmbBentuk.getSelectedItem().toString();
        int bentukId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM obat WHERE bentuk_id = ? AND stok > 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, bentukId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                cmbUkuran.addItem(rs.getInt("obat_id") + " - " + rs.getString("ukuran") + 
                    " (Stok: " + rs.getInt("stok") + ")");
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadDetailObat() {
        if (cmbUkuran.getSelectedItem() == null) return;
        
        String selected = cmbUkuran.getSelectedItem().toString();
        int obatId = Integer.parseInt(selected.split(" - ")[0]);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM view_obat_lengkap WHERE obat_id = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, obatId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                txtNamaObat.setText(rs.getString("nama_lengkap"));
                txtHarga.setText(String.valueOf(rs.getDouble("harga_jual")));
                txtKodeObat.setText(rs.getString("kode_obat"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void cariObatByKode() {
        String kode = txtKodeObat.getText().trim();
        if (kode.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Masukkan kode obat!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM view_obat_lengkap WHERE kode_obat = ? AND stok > 0";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                txtNamaObat.setText(rs.getString("nama_lengkap"));
                txtHarga.setText(String.valueOf(rs.getDouble("harga_jual")));
                txtJumlah.requestFocus();
            } else {
                JOptionPane.showMessageDialog(this, "Obat tidak ditemukan atau stok habis!");
                txtKodeObat.setText("");
                txtNamaObat.setText("");
                txtHarga.setText("");
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void tambahKeKeranjang() {
        try {
            String kode = txtKodeObat.getText().trim();
            String namaObat = txtNamaObat.getText().trim();
            String hargaStr = txtHarga.getText().trim();
            String jumlahStr = txtJumlah.getText().trim();
            
            if (kode.isEmpty() || namaObat.isEmpty() || hargaStr.isEmpty() || jumlahStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Lengkapi data obat dan jumlah!");
                return;
            }
            
            double harga = Double.parseDouble(hargaStr);
            int jumlah = Integer.parseInt(jumlahStr);
            
            if (jumlah <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0!");
                return;
            }
            
            // Cek stok
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT obat_id, stok FROM obat WHERE kode_obat = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, kode);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                int obatId = rs.getInt("obat_id");
                int stok = rs.getInt("stok");
                
                if (jumlah > stok) {
                    JOptionPane.showMessageDialog(this, "Stok tidak mencukupi! Stok tersedia: " + stok);
                    return;
                }
                
                double subtotal = harga * jumlah;
                Object[] row = {obatId, namaObat, String.format("Rp %,.0f", harga), jumlah, 
                    String.format("Rp %,.0f", subtotal)};
                tableModel.addRow(row);
                
                // Clear form
                txtKodeObat.setText("");
                txtNamaObat.setText("");
                txtHarga.setText("");
                txtJumlah.setText("");
                cmbUkuran.setSelectedIndex(-1);
                
                hitungSubtotal();
            }
            
            rs.close();
            ps.close();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Format angka tidak valid!");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void showSuccessDialog(int transaksiId, double total, double bayar, double kembalian, String nomorTransaksiLama, String customer) {
        // Buat dialog custom
        JDialog successDialog = new JDialog(this, "Transaksi Berhasil", true);
        successDialog.setLayout(new BorderLayout());
        successDialog.setSize(400, 350);
        successDialog.setLocationRelativeTo(this);

        // Panel konten
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Icon sukses
        JLabel iconLabel = new JLabel("✓", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Arial", Font.BOLD, 48));
        iconLabel.setForeground(new Color(46, 204, 113));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Pesan sukses
        JLabel messageLabel = new JLabel("TRANSAKSI BERHASIL");
        messageLabel.setFont(new Font("Arial", Font.BOLD, 18));
        messageLabel.setForeground(new Color(46, 204, 113));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        // Detail transaksi
        JPanel detailPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        detailPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 10, 0));

        JLabel noLabel = new JLabel("No. Transaksi: " + nomorTransaksiLama);
        JLabel totalLabel = new JLabel("Total: Rp " + String.format("%,.0f", total));
        JLabel bayarLabel = new JLabel("Bayar: Rp " + String.format("%,.0f", bayar));
        JLabel kembalianLabel = new JLabel("Kembalian: Rp " + String.format("%,.0f", kembalian));

        noLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        totalLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        bayarLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        kembalianLabel.setFont(new Font("Arial", Font.PLAIN, 12));

        detailPanel.add(noLabel);
        detailPanel.add(totalLabel);
        detailPanel.add(bayarLabel);
        detailPanel.add(kembalianLabel);

        // Tombol
        JPanel buttonPanel = new JPanel(new FlowLayout());

        JButton btnPrint = new JButton("Cetak Struk");
        btnPrint.setBackground(new Color(52, 152, 219));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.addActionListener(e -> {
            printStruk(transaksiId);
            successDialog.dispose();
        });

        JButton btnNewTransaction = new JButton("Transaksi Baru");
        btnNewTransaction.setBackground(new Color(46, 204, 113));
        btnNewTransaction.setForeground(Color.WHITE);
        btnNewTransaction.addActionListener(e -> {
            successDialog.dispose();
            // Form sudah direset, jadi siap untuk transaksi baru
        });

        JButton btnClose = new JButton("Tutup");
        btnClose.setBackground(new Color(231, 76, 60));
        btnClose.setForeground(Color.WHITE);
        btnClose.addActionListener(e -> {
            successDialog.dispose();
        });

        buttonPanel.add(btnPrint);
        buttonPanel.add(btnNewTransaction);
        buttonPanel.add(btnClose);

        // Tambahkan semua komponen
        contentPanel.add(iconLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 10)));
        contentPanel.add(messageLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(detailPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 15)));
        contentPanel.add(buttonPanel);

        successDialog.add(contentPanel, BorderLayout.CENTER);
        successDialog.setVisible(true);
    }
    
    private void hapusDariKeranjang() {
        int selectedRow = tableKeranjang.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item yang akan dihapus!");
            return;
        }
        
        tableModel.removeRow(selectedRow);
        hitungSubtotal();
    }
    
    private void hitungSubtotal() {
        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String subtotalStr = tableModel.getValueAt(i, 4).toString();
            subtotalStr = subtotalStr.replace("Rp ", "").replace(",", "").replace(".", "");
            total += Double.parseDouble(subtotalStr);
        }
        txtSubtotal.setText(String.format("Rp %,.0f", total));
        hitungTotal();
    }
    
    private void hitungTotal() {
        try {
            String subtotalStr = txtSubtotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            double subtotal = Double.parseDouble(subtotalStr);
            double diskon = Double.parseDouble(txtDiskon.getText().isEmpty() ? "0" : txtDiskon.getText());
            double pajak = Double.parseDouble(txtPajak.getText().isEmpty() ? "0" : txtPajak.getText());
            
            double total = subtotal - diskon + pajak;
            txtTotal.setText(String.format("Rp %,.0f", total));
            hitungKembalian();
        } catch (NumberFormatException e) {
            txtTotal.setText("0");
        }
    }
    
    private void hitungKembalian() {
        try {
            String totalStr = txtTotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            double total = Double.parseDouble(totalStr);
            double bayar = Double.parseDouble(txtBayar.getText().isEmpty() ? "0" : txtBayar.getText());
            
            double kembalian = bayar - total;
            txtKembalian.setText(String.format("Rp %,.0f", kembalian));
        } catch (NumberFormatException e) {
            txtKembalian.setText("0");
        }
    }
    
    private void prosesBayar() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!");
            return;
        }
        
        try {
            String totalStr = txtTotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            String bayarStr = txtBayar.getText();
            String kembalianStr = txtKembalian.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            
            if (bayarStr.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Masukkan uang bayar!");
                return;
            }
            
            double total = Double.parseDouble(totalStr);
            double bayar = Double.parseDouble(bayarStr);
            double kembalian = Double.parseDouble(kembalianStr);
            
            if (bayar < total) {
                JOptionPane.showMessageDialog(this, "Uang bayar kurang!");
                return;
            }
            
            // Simpan transaksi
            Connection conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            try {
                String subtotalStr = txtSubtotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
                double subtotal = Double.parseDouble(subtotalStr);
                double diskon = Double.parseDouble(txtDiskon.getText().isEmpty() ? "0" : txtDiskon.getText());
                double pajak = Double.parseDouble(txtPajak.getText().isEmpty() ? "0" : txtPajak.getText());
                
                // Insert transaksi
                String sqlTrx = "INSERT INTO transaksi (nomor_transaksi, user_id, total_item, subtotal, " +
                    "diskon, pajak, total_bayar, uang_bayar, kembalian, nama_customer) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
                PreparedStatement psTrx = conn.prepareStatement(sqlTrx, Statement.RETURN_GENERATED_KEYS);
                psTrx.setString(1, nomorTransaksi);
                psTrx.setInt(2, SessionManager.getCurrentUserId());
                psTrx.setInt(3, tableModel.getRowCount());
                psTrx.setDouble(4, subtotal);
                psTrx.setDouble(5, diskon);
                psTrx.setDouble(6, pajak);
                psTrx.setDouble(7, total);
                psTrx.setDouble(8, bayar);
                psTrx.setDouble(9, kembalian);
                psTrx.setString(10, txtNamaCustomer.getText().trim());
                psTrx.executeUpdate();
                
                ResultSet rsKey = psTrx.getGeneratedKeys();
                int transaksiId = 0;
                if (rsKey.next()) {
                    transaksiId = rsKey.getInt(1);
                }
                
                // Insert detail dan update stok
                String sqlDetail = "INSERT INTO detail_transaksi (transaksi_id, obat_id, nama_obat, " +
                    "harga_satuan, jumlah, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                
                String sqlUpdateStok = "UPDATE obat SET stok = stok - ? WHERE obat_id = ?";
                PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    int obatId = (int) tableModel.getValueAt(i, 0);
                    String namaObat = tableModel.getValueAt(i, 1).toString();
                    String hargaStr = tableModel.getValueAt(i, 2).toString().replace("Rp ", "").replace(",", "").replace(".", "");
                    int jumlah = (int) tableModel.getValueAt(i, 3);
                    String subtotalItemStr = tableModel.getValueAt(i, 4).toString().replace("Rp ", "").replace(",", "").replace(".", "");
                    
                    double hargaSatuan = Double.parseDouble(hargaStr);
                    double subtotalItem = Double.parseDouble(subtotalItemStr);
                    
                    psDetail.setInt(1, transaksiId);
                    psDetail.setInt(2, obatId);
                    psDetail.setString(3, namaObat);
                    psDetail.setDouble(4, hargaSatuan);
                    psDetail.setInt(5, jumlah);
                    psDetail.setDouble(6, subtotalItem);
                    psDetail.executeUpdate();
                    
                    psStok.setInt(1, jumlah);
                    psStok.setInt(2, obatId);
                    psStok.executeUpdate();
                }
                
                conn.commit();
                
                // SIMPAN DATA SEBELUM RESET (untuk ditampilkan di dialog)
                String currentNomorTransaksi = nomorTransaksi;
                String currentCustomer = txtNamaCustomer.getText();
                
                // RESET FORM SEKARANG - sebelum menampilkan dialog sukses
                resetFormSetelahTransaksi();
                
                JOptionPane.showMessageDialog(this, "Transaksi berhasil!\nNomor: " + currentNomorTransaksi + 
                    "\nTotal: Rp " + String.format("%,.0f", total) + 
                    "\nBayar: Rp " + String.format("%,.0f", bayar) + 
                    "\nKembalian: Rp " + String.format("%,.0f", kembalian));
                
                // Dialog sukses dengan opsi cetak - gunakan data yang disimpan
                showSuccessDialog(transaksiId, total, bayar, kembalian, currentNomorTransaksi, currentCustomer);
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private void printStruk(int transaksiId) {
        try {
            StrukPrinter strukPrinter = new StrukPrinter(transaksiId);
            
            // Tampilkan opsi print atau preview terminal
            Object[] options = {"Print Struk", "Preview di Terminal", "Batal"};
            int choice = JOptionPane.showOptionDialog(
                this,
                "Pilih aksi untuk struk:",
                "Cetak Struk",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
            );
            
            if (choice == 0) {
                strukPrinter.printStruk();
            } else if (choice == 1) {
                strukPrinter.previewStrukTerminal();
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, 
                "Error saat mencetak struk: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void batalTransaksi() {
        int confirm = JOptionPane.showConfirmDialog(this, 
            "Batalkan transaksi?", "Konfirmasi", JOptionPane.YES_NO_OPTION);
        if (confirm == JOptionPane.YES_OPTION) {
            dispose();
        }
    }
    
    private void resetFormSetelahTransaksi() {
        // Clear keranjang
        tableModel.setRowCount(0);
        
        // Clear form pembayaran
        txtNamaCustomer.setText("");
        txtSubtotal.setText("0");
        txtDiskon.setText("0");
        txtPajak.setText("0");
        txtTotal.setText("0");
        txtBayar.setText("");
        txtKembalian.setText("0");
        
        // Clear form obat
        txtKodeObat.setText("");
        txtNamaObat.setText("");
        txtHarga.setText("");
        txtJumlah.setText("");
        
        // Reset combobox
        cmbKategori.setSelectedIndex(-1);
        cmbJenis.setSelectedIndex(-1);
        cmbMerk.setSelectedIndex(-1);
        cmbBentuk.setSelectedIndex(-1);
        cmbUkuran.setSelectedIndex(-1);
        
        // Generate nomor transaksi baru
        generateNomorTransaksi();
        
        // Refresh header
        refreshHeaderInfo();
    }

    private void refreshHeaderInfo() {
        // Refresh info di header (nomor transaksi dan kasir)
        Component[] components = getContentPane().getComponents();
        for (Component comp : components) {
            if (comp instanceof JPanel) {
                JPanel panel = (JPanel) comp;
                Component[] subComps = panel.getComponents();
                for (Component subComp : subComps) {
                    if (subComp instanceof JPanel) {
                        JPanel headerPanel = (JPanel) subComp;
                        Component[] headerComps = headerPanel.getComponents();
                        for (Component headerComp : headerComps) {
                            if (headerComp instanceof JLabel) {
                                JLabel label = (JLabel) headerComp;
                                if (label.getText().contains("No:")) {
                                    label.setText("No: " + nomorTransaksi + " | Kasir: " + SessionManager.getCurrentNamaLengkap());
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}