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
import javax.swing.border.EmptyBorder;

public class FormTransaksi extends JFrame {
    
    private JPanel panelKategori, panelProduk;
    private JTextField txtSearch;
    private JTextField txtKodeTransaksi, txtSubtotal, txtDiskon, txtPajak, txtTotal, txtBayar, txtKembalian;
    private JComboBox<String> cmbMetodePembayaran;
    private JButton btnBayar, btnBatal;
    private JTable tableKeranjang;
    private DefaultTableModel tableModel;
    private String nomorTransaksi;
    private int selectedKategoriId = 0;
    private JLabel lblHeaderInfo;
    
    public FormTransaksi() {
        generateNomorTransaksi();
        initComponents();
        loadKategori();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("POS - Apotek");
        setSize(1600, 900);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new BorderLayout());
        
        // HEADER
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(26, 188, 156));
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));
        
        JLabel lblTitle = new JLabel("⚕ POINT OF SALE");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        
        lblHeaderInfo = new JLabel(nomorTransaksi + " • " + SessionManager.getCurrentNamaLengkap());
        lblHeaderInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblHeaderInfo.setForeground(new Color(255, 255, 255, 200));
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblHeaderInfo, BorderLayout.EAST);
        
        // MAIN CONTENT
        JPanel mainPanel = new JPanel(new GridLayout(1, 2, 12, 0));
        mainPanel.setBorder(new EmptyBorder(12, 12, 12, 12));
        mainPanel.setBackground(new Color(240, 242, 245));
        
        // ===== LEFT PANEL - PRODUK =====
        JPanel leftPanel = new JPanel(new BorderLayout(0, 8));
        leftPanel.setBackground(Color.WHITE);
        leftPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 228), 1));
        
        // Top Panel: Search + Kategori
        JPanel topPanel = new JPanel(new BorderLayout(0, 0));
        topPanel.setBackground(Color.WHITE);
        
        // Search Bar
        JPanel searchPanel = new JPanel(new BorderLayout(8, 0));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(new EmptyBorder(12, 12, 8, 12));
        
        txtSearch = new JTextField();
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setPreferredSize(new Dimension(0, 36));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1, true),
            new EmptyBorder(6, 12, 6, 12)
        ));
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchProduk();
            }
        });
        
        JLabel lblSearchIcon = new JLabel("🔍");
        lblSearchIcon.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblSearchIcon.setBorder(new EmptyBorder(0, 0, 0, 8));
        
        JPanel searchInputPanel = new JPanel(new BorderLayout());
        searchInputPanel.setBackground(Color.WHITE);
        searchInputPanel.add(lblSearchIcon, BorderLayout.WEST);
        searchInputPanel.add(txtSearch, BorderLayout.CENTER);
        
        searchPanel.add(searchInputPanel, BorderLayout.CENTER);
        
        // Panel Kategori
        panelKategori = new JPanel();
        panelKategori.setLayout(new FlowLayout(FlowLayout.LEFT, 8, 8));
        panelKategori.setBackground(Color.WHITE);
        panelKategori.setBorder(new EmptyBorder(0, 12, 8, 12));
        
        JScrollPane scrollKategori = new JScrollPane(panelKategori);
        scrollKategori.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
        scrollKategori.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_NEVER);
        scrollKategori.setPreferredSize(new Dimension(0, 70));
        scrollKategori.setBorder(null);
        scrollKategori.getHorizontalScrollBar().setUnitIncrement(16);
        
        topPanel.add(searchPanel, BorderLayout.NORTH);
        topPanel.add(scrollKategori, BorderLayout.CENTER);
        
        // Separator
        JSeparator separator = new JSeparator();
        separator.setForeground(new Color(233, 236, 239));
        
        // Panel Produk (Grid)
        JPanel produkContainer = new JPanel(new BorderLayout());
        produkContainer.setBackground(Color.WHITE);
        
        panelProduk = new JPanel();
        panelProduk.setLayout(new GridLayout(0, 3, 10, 10));
        panelProduk.setBackground(Color.WHITE);
        panelProduk.setBorder(new EmptyBorder(12, 12, 12, 12));
        
        JScrollPane scrollProduk = new JScrollPane(panelProduk);
        scrollProduk.setVerticalScrollBarPolicy(JScrollPane.VERTICAL_SCROLLBAR_ALWAYS);
        scrollProduk.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scrollProduk.getVerticalScrollBar().setUnitIncrement(16);
        scrollProduk.setBorder(null);
        scrollProduk.setBackground(Color.WHITE);
        
        produkContainer.add(scrollProduk, BorderLayout.CENTER);
        
        leftPanel.add(topPanel, BorderLayout.NORTH);
        leftPanel.add(produkContainer, BorderLayout.CENTER);
        
        // ===== RIGHT PANEL - KERANJANG & PEMBAYARAN =====
        JPanel rightPanel = new JPanel(new BorderLayout(0, 0));
        rightPanel.setBackground(Color.WHITE);
        rightPanel.setBorder(BorderFactory.createLineBorder(new Color(220, 224, 228), 1));
        
        // Keranjang Header
        JPanel keranjangHeader = new JPanel(new BorderLayout());
        keranjangHeader.setBackground(new Color(248, 249, 250));
        keranjangHeader.setBorder(new EmptyBorder(12, 15, 12, 15));
        
        JLabel lblKeranjang = new JLabel("🛒 KERANJANG");
        lblKeranjang.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblKeranjang.setForeground(new Color(52, 58, 64));
        
        JButton btnClearAll = new JButton("Kosongkan");
        btnClearAll.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        btnClearAll.setForeground(new Color(220, 53, 69));
        btnClearAll.setBackground(Color.WHITE);
        btnClearAll.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 53, 69), 1),
            new EmptyBorder(4, 12, 4, 12)
        ));
        btnClearAll.setFocusPainted(false);
        btnClearAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClearAll.addActionListener(e -> {
            if (tableModel.getRowCount() > 0) {
                int confirm = JOptionPane.showConfirmDialog(this, "Kosongkan keranjang?", 
                    "Konfirmasi", JOptionPane.YES_NO_OPTION);
                if (confirm == JOptionPane.YES_OPTION) {
                    tableModel.setRowCount(0);
                    hitungSubtotal();
                }
            }
        });
        
        keranjangHeader.add(lblKeranjang, BorderLayout.WEST);
        keranjangHeader.add(btnClearAll, BorderLayout.EAST);
        
        // Table Keranjang
        String[] columns = {"Produk", "Harga", "Qty", "Subtotal", "ID"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        tableKeranjang = new JTable(tableModel);
        tableKeranjang.getColumnModel().getColumn(4).setMinWidth(0);
        tableKeranjang.getColumnModel().getColumn(4).setMaxWidth(0);
        tableKeranjang.getColumnModel().getColumn(0).setPreferredWidth(180);
        tableKeranjang.getColumnModel().getColumn(1).setPreferredWidth(90);
        tableKeranjang.getColumnModel().getColumn(2).setPreferredWidth(50);
        tableKeranjang.getColumnModel().getColumn(3).setPreferredWidth(90);
        tableKeranjang.setRowHeight(32);
        tableKeranjang.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableKeranjang.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tableKeranjang.getTableHeader().setBackground(new Color(248, 249, 250));
        tableKeranjang.setSelectionBackground(new Color(224, 247, 250));
        tableKeranjang.setSelectionForeground(new Color(52, 58, 64));
        tableKeranjang.setShowVerticalLines(false);
        tableKeranjang.setIntercellSpacing(new Dimension(0, 1));
        
        JScrollPane scrollKeranjang = new JScrollPane(tableKeranjang);
        scrollKeranjang.setBorder(null);
        
        // Panel tombol keranjang dengan 2 tombol
        JPanel keranjangBtnPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        keranjangBtnPanel.setBackground(Color.WHITE);
        keranjangBtnPanel.setBorder(new EmptyBorder(8, 15, 8, 15));

        JButton btnKurangi = new JButton("➖ Kurangi");
        btnKurangi.setBackground(new Color(255, 193, 7));
        btnKurangi.setForeground(Color.WHITE);
        btnKurangi.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnKurangi.setFocusPainted(false);
        btnKurangi.setBorderPainted(false);
        btnKurangi.setPreferredSize(new Dimension(0, 32));
        btnKurangi.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKurangi.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnKurangi.setBackground(new Color(235, 173, 0));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnKurangi.setBackground(new Color(255, 193, 7));
            }
        });
        btnKurangi.addActionListener(e -> kurangiItemKeranjang());

        JButton btnHapus = new JButton("🗑 Hapus");
        btnHapus.setBackground(new Color(220, 53, 69));
        btnHapus.setForeground(Color.WHITE);
        btnHapus.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btnHapus.setFocusPainted(false);
        btnHapus.setBorderPainted(false);
        btnHapus.setPreferredSize(new Dimension(0, 32));
        btnHapus.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnHapus.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnHapus.setBackground(new Color(200, 35, 51));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnHapus.setBackground(new Color(220, 53, 69));
            }
        });
        btnHapus.addActionListener(e -> hapusDariKeranjang());

        keranjangBtnPanel.add(btnKurangi);
        keranjangBtnPanel.add(btnHapus);
        
        JPanel keranjangPanel = new JPanel(new BorderLayout());
        keranjangPanel.setBackground(Color.WHITE);
        keranjangPanel.add(keranjangHeader, BorderLayout.NORTH);
        keranjangPanel.add(scrollKeranjang, BorderLayout.CENTER);
        keranjangPanel.add(keranjangBtnPanel, BorderLayout.SOUTH);
        
        // Pembayaran Panel
        JPanel pembayaranPanel = new JPanel(new GridBagLayout());
        pembayaranPanel.setBackground(new Color(248, 249, 250));
        pembayaranPanel.setBorder(new EmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(4, 0, 4, 0);
        
        // Kode Transaksi
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.35;
        pembayaranPanel.add(createLabel("Kode Transaksi"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        txtKodeTransaksi = createTextField();
        txtKodeTransaksi.setEditable(false);
        txtKodeTransaksi.setBackground(new Color(255, 243, 205));
        txtKodeTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 13));
        txtKodeTransaksi.setForeground(new Color(52, 58, 64));
        txtKodeTransaksi.setText(nomorTransaksi);
        pembayaranPanel.add(txtKodeTransaksi, gbc);
        
        // Subtotal
        gbc.gridx = 0; gbc.gridy++; gbc.weightx = 0.35;
        pembayaranPanel.add(createLabel("Subtotal"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        txtSubtotal = createTextField();
        txtSubtotal.setEditable(false);
        txtSubtotal.setBackground(Color.WHITE);
        txtSubtotal.setText("Rp 0");
        pembayaranPanel.add(txtSubtotal, gbc);
        
        // Diskon
        gbc.gridx = 0; gbc.gridy++;
        pembayaranPanel.add(createLabel("Diskon"), gbc);
        gbc.gridx = 1;
        txtDiskon = createTextField();
        txtDiskon.setText("0");
        txtDiskon.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungTotal();
            }
        });
        pembayaranPanel.add(txtDiskon, gbc);
        
        // Pajak
        gbc.gridx = 0; gbc.gridy++;
        pembayaranPanel.add(createLabel("Pajak"), gbc);
        gbc.gridx = 1;
        txtPajak = createTextField();
        txtPajak.setText("0");
        txtPajak.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungTotal();
            }
        });
        pembayaranPanel.add(txtPajak, gbc);
        
        // Separator
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        gbc.insets = new Insets(8, 0, 8, 0);
        JSeparator sep = new JSeparator();
        pembayaranPanel.add(sep, gbc);
        
        // Total
        gbc.gridy++; gbc.gridwidth = 1;
        gbc.insets = new Insets(4, 0, 4, 0);
        gbc.gridx = 0;
        JLabel lblTotal = new JLabel("TOTAL");
        lblTotal.setFont(new Font("Segoe UI", Font.BOLD, 15));
        lblTotal.setForeground(new Color(52, 58, 64));
        pembayaranPanel.add(lblTotal, gbc);
        gbc.gridx = 1;
        txtTotal = createTextField();
        txtTotal.setEditable(false);
        txtTotal.setFont(new Font("Segoe UI", Font.BOLD, 16));
        txtTotal.setBackground(new Color(255, 243, 205));
        txtTotal.setForeground(new Color(52, 58, 64));
        txtTotal.setText("Rp 0");
        pembayaranPanel.add(txtTotal, gbc);
        
        // Metode Pembayaran
        gbc.gridx = 0; gbc.gridy++;
        pembayaranPanel.add(createLabel("Metode Pembayaran"), gbc);
        gbc.gridx = 1;
        String[] metodePembayaran = {"TUNAI", "DEBIT", "KREDIT", "QRIS", "TRANSFER"};
        cmbMetodePembayaran = new JComboBox<>(metodePembayaran);
        cmbMetodePembayaran.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbMetodePembayaran.setPreferredSize(new Dimension(0, 34));
        cmbMetodePembayaran.setBackground(Color.WHITE);
        cmbMetodePembayaran.setBorder(BorderFactory.createLineBorder(new Color(206, 212, 218), 1));
        cmbMetodePembayaran.addActionListener(e -> {
            String metode = (String) cmbMetodePembayaran.getSelectedItem();
            if (!"TUNAI".equals(metode)) {
                txtKembalian.setText("Rp 0");
                txtBayar.setEnabled(false);
                txtBayar.setBackground(new Color(248, 249, 250));
            } else {
                txtBayar.setEnabled(true);
                txtBayar.setBackground(Color.WHITE);
                hitungKembalian();
            }
        });
        pembayaranPanel.add(cmbMetodePembayaran, gbc);
        
        // Bayar
        gbc.gridx = 0; gbc.gridy++;
        pembayaranPanel.add(createLabel("Bayar"), gbc);
        gbc.gridx = 1;
        txtBayar = createTextField();
        txtBayar.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                hitungKembalian();
            }
        });
        pembayaranPanel.add(txtBayar, gbc);
        
        // Kembalian
        gbc.gridx = 0; gbc.gridy++;
        JLabel lblKembalian = new JLabel("KEMBALIAN");
        lblKembalian.setFont(new Font("Segoe UI", Font.BOLD, 13));
        lblKembalian.setForeground(new Color(40, 167, 69));
        pembayaranPanel.add(lblKembalian, gbc);
        gbc.gridx = 1;
        txtKembalian = createTextField();
        txtKembalian.setEditable(false);
        txtKembalian.setFont(new Font("Segoe UI", Font.BOLD, 14));
        txtKembalian.setBackground(new Color(212, 237, 218));
        txtKembalian.setForeground(new Color(40, 167, 69));
        txtKembalian.setText("Rp 0");
        pembayaranPanel.add(txtKembalian, gbc);
        
        // Separator sebelum tombol
        gbc.gridx = 0; gbc.gridy++; gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 0, 12, 0);
        JSeparator sep2 = new JSeparator();
        pembayaranPanel.add(sep2, gbc);
        
        // Buttons
        gbc.gridy++;
        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.insets = new Insets(0, 0, 0, 0);
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 0;
        
        JPanel btnContainer = new JPanel();
        btnContainer.setLayout(new GridLayout(1, 2, 12, 0));
        btnContainer.setBackground(new Color(248, 249, 250));
        btnContainer.setPreferredSize(new Dimension(0, 52));
        
        btnBatal = new JButton("❌ BATAL");
        btnBatal.setBackground(new Color(220, 53, 69));
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBatal.setFocusPainted(false);
        btnBatal.setBorderPainted(false);
        btnBatal.setOpaque(true);
        btnBatal.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBatal.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnBatal.setBackground(new Color(200, 35, 51));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnBatal.setBackground(new Color(220, 53, 69));
            }
        });
        btnBatal.addActionListener(e -> batalTransaksi());
        
        btnBayar = new JButton("💳 BAYAR SEKARANG");
        btnBayar.setBackground(new Color(40, 167, 69));
        btnBayar.setForeground(Color.WHITE);
        btnBayar.setFont(new Font("Segoe UI", Font.BOLD, 15));
        btnBayar.setFocusPainted(false);
        btnBayar.setBorderPainted(false);
        btnBayar.setOpaque(true);
        btnBayar.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnBayar.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                btnBayar.setBackground(new Color(33, 136, 56));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                btnBayar.setBackground(new Color(40, 167, 69));
            }
        });
        btnBayar.addActionListener(e -> prosesBayar());
        
        btnContainer.add(btnBatal);
        btnContainer.add(btnBayar);
        
        pembayaranPanel.add(btnContainer, gbc);
        
        rightPanel.add(keranjangPanel, BorderLayout.CENTER);
        rightPanel.add(pembayaranPanel, BorderLayout.SOUTH);
        
        mainPanel.add(leftPanel);
        mainPanel.add(rightPanel);
        
        add(headerPanel, BorderLayout.NORTH);
        add(mainPanel, BorderLayout.CENTER);
    }
    
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        label.setForeground(new Color(73, 80, 87));
        return label;
    }
    
    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        field.setPreferredSize(new Dimension(0, 34));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(206, 212, 218), 1),
            new EmptyBorder(4, 10, 4, 10)
        ));
        return field;
    }
    
    private void generateNomorTransaksi() {
        SimpleDateFormat sdf = new SimpleDateFormat("yyyyMMddHHmmss");
        nomorTransaksi = "TRX" + sdf.format(new Date());
    }
    
    private void loadKategori() {
        panelKategori.removeAll();
        
        JButton btnSemua = createKategoriButton("SEMUA", 0);
        btnSemua.setBackground(new Color(26, 188, 156));
        btnSemua.setForeground(Color.WHITE);
        btnSemua.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(26, 188, 156), 1),
            new EmptyBorder(8, 16, 8, 16)
        ));
        panelKategori.add(btnSemua);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM kategori_penyakit ORDER BY nama_kategori";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while (rs.next()) {
                int id = rs.getInt("kategori_id");
                String nama = rs.getString("nama_kategori");
                panelKategori.add(createKategoriButton(nama, id));
            }
            
            rs.close();
            st.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        panelKategori.revalidate();
        panelKategori.repaint();
        
        loadProduk(0);
    }
    
    private JButton createKategoriButton(String nama, int kategoriId) {
        JButton btn = new JButton(nama.toUpperCase());
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBackground(new Color(255, 255, 255));
        btn.setForeground(new Color(52, 58, 64));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
            new EmptyBorder(8, 16, 8, 16)
        ));
        btn.setPreferredSize(new Dimension(120, 38));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setOpaque(true);
        
        btn.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (selectedKategoriId != kategoriId) {
                    btn.setBackground(new Color(248, 249, 250));
                }
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (selectedKategoriId != kategoriId) {
                    btn.setBackground(Color.WHITE);
                }
            }
        });
        
        btn.addActionListener(e -> {
            selectedKategoriId = kategoriId;
            for (Component comp : panelKategori.getComponents()) {
                if (comp instanceof JButton) {
                    JButton b = (JButton) comp;
                    b.setBackground(Color.WHITE);
                    b.setForeground(new Color(52, 58, 64));
                    b.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
                        new EmptyBorder(8, 16, 8, 16)
                    ));
                }
            }
            btn.setBackground(new Color(26, 188, 156));
            btn.setForeground(Color.WHITE);
            btn.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(26, 188, 156), 1),
                new EmptyBorder(8, 16, 8, 16)
            ));
            
            loadProduk(kategoriId);
        });
        
        return btn;
    }
    
    private void loadProduk(int kategoriId) {
        panelProduk.removeAll();
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql;
            PreparedStatement ps;
            
            if (kategoriId == 0) {
                sql = "SELECT DISTINCT o.obat_id, v.nama_lengkap, o.harga_jual, o.stok, o.kode_obat " +
                      "FROM obat o " +
                      "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id " +
                      "WHERE o.stok > 0 ORDER BY v.nama_lengkap LIMIT 100";
                ps = conn.prepareStatement(sql);
            } else {
                sql = "SELECT DISTINCT o.obat_id, v.nama_lengkap, o.harga_jual, o.stok, o.kode_obat " +
                      "FROM obat o " +
                      "JOIN bentuk_obat bo ON o.bentuk_id = bo.bentuk_id " +
                      "JOIN merk_obat mo ON bo.merk_id = mo.merk_id " +
                      "JOIN jenis_obat jo ON mo.jenis_id = jo.jenis_id " +
                      "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id " +
                      "WHERE jo.kategori_id = ? AND o.stok > 0 ORDER BY v.nama_lengkap";
                ps = conn.prepareStatement(sql);
                ps.setInt(1, kategoriId);
            }
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                int obatId = rs.getInt("obat_id");
                String nama = rs.getString("nama_lengkap");
                double harga = rs.getDouble("harga_jual");
                int stok = rs.getInt("stok");
                String kode = rs.getString("kode_obat");
                
                panelProduk.add(createProdukCard(obatId, nama, harga, stok, kode));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        panelProduk.revalidate();
        panelProduk.repaint();
    }
    
    private JPanel createProdukCard(int obatId, String nama, double harga, int stok, String kode) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(0, 8));
        card.setBackground(new Color(248, 249, 250));
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
            new EmptyBorder(12, 12, 12, 12)
        ));
        card.setPreferredSize(new Dimension(200, 145));
        card.setMinimumSize(new Dimension(200, 145));
        card.setMaximumSize(new Dimension(200, 145));
        card.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(248, 249, 250));
        headerPanel.setPreferredSize(new Dimension(176, 24));
        headerPanel.setMaximumSize(new Dimension(176, 24));
        
        JLabel iconLabel = new JLabel("💊");
        iconLabel.setFont(new Font("Segoe UI", Font.PLAIN, 20));
        
        JLabel badgeStok = new JLabel(String.valueOf(stok));
        badgeStok.setFont(new Font("Segoe UI", Font.BOLD, 10));
        badgeStok.setForeground(Color.WHITE);
        badgeStok.setOpaque(true);
        badgeStok.setBackground(stok > 10 ? new Color(40, 167, 69) : new Color(255, 193, 7));
        badgeStok.setHorizontalAlignment(SwingConstants.CENTER);
        badgeStok.setBorder(new EmptyBorder(3, 8, 3, 8));
        
        headerPanel.add(iconLabel, BorderLayout.WEST);
        headerPanel.add(badgeStok, BorderLayout.EAST);
        
        JTextArea txtNama = new JTextArea(nama);
        txtNama.setFont(new Font("Segoe UI", Font.BOLD, 11));
        txtNama.setForeground(new Color(33, 37, 41));
        txtNama.setBackground(new Color(248, 249, 250));
        txtNama.setLineWrap(true);
        txtNama.setWrapStyleWord(true);
        txtNama.setEditable(false);
        txtNama.setFocusable(false);
        txtNama.setBorder(null);
        txtNama.setRows(3);
        txtNama.setCursor(new Cursor(Cursor.HAND_CURSOR));
        txtNama.setPreferredSize(new Dimension(176, 58));
        txtNama.setMaximumSize(new Dimension(176, 58));
        
        JLabel lblHarga = new JLabel(String.format("Rp %,.0f", harga));
        lblHarga.setFont(new Font("Segoe UI", Font.BOLD, 14));
        lblHarga.setForeground(new Color(26, 188, 156));
        lblHarga.setPreferredSize(new Dimension(176, 22));
        
        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(new Color(248, 249, 250));
        contentPanel.add(headerPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 5)));
        contentPanel.add(txtNama);
        
        card.add(contentPanel, BorderLayout.CENTER);
        card.add(lblHarga, BorderLayout.SOUTH);
        
        java.awt.event.MouseAdapter hoverListener = new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                tambahKeKeranjang(obatId, nama, harga, stok);
            }
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                card.setBackground(Color.WHITE);
                headerPanel.setBackground(Color.WHITE);
                contentPanel.setBackground(Color.WHITE);
                txtNama.setBackground(Color.WHITE);
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(26, 188, 156), 2),
                    new EmptyBorder(11, 11, 11, 11)
                ));
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                card.setBackground(new Color(248, 249, 250));
                headerPanel.setBackground(new Color(248, 249, 250));
                contentPanel.setBackground(new Color(248, 249, 250));
                txtNama.setBackground(new Color(248, 249, 250));
                card.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(new Color(222, 226, 230), 1),
                    new EmptyBorder(12, 12, 12, 12)
                ));
            }
        };
        
        card.addMouseListener(hoverListener);
        txtNama.addMouseListener(hoverListener);
        
        return card;
    }
    
    private void searchProduk() {
        String keyword = txtSearch.getText().trim().toLowerCase();
        if (keyword.isEmpty()) {
            loadProduk(selectedKategoriId);
            return;
        }
        
        panelProduk.removeAll();
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT DISTINCT o.obat_id, v.nama_lengkap, o.harga_jual, o.stok, o.kode_obat " +
                        "FROM obat o " +
                        "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id " +
                        "WHERE (LOWER(v.nama_lengkap) LIKE ? OR LOWER(o.kode_obat) LIKE ?) " +
                        "AND o.stok > 0 ORDER BY v.nama_lengkap LIMIT 100";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ps.setString(2, "%" + keyword + "%");
            
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                int obatId = rs.getInt("obat_id");
                String nama = rs.getString("nama_lengkap");
                double harga = rs.getDouble("harga_jual");
                int stok = rs.getInt("stok");
                String kode = rs.getString("kode_obat");
                
                panelProduk.add(createProdukCard(obatId, nama, harga, stok, kode));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        
        panelProduk.revalidate();
        panelProduk.repaint();
    }
    
    private void tambahKeKeranjang(int obatId, String namaObat, double harga, int stokTersedia) {
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            int id = (int) tableModel.getValueAt(i, 4);
            if (id == obatId) {
                int jumlahSekarang = (int) tableModel.getValueAt(i, 2);
                if (jumlahSekarang < stokTersedia) {
                    int jumlahBaru = jumlahSekarang + 1;
                    double subtotal = harga * jumlahBaru;
                    tableModel.setValueAt(jumlahBaru, i, 2);
                    tableModel.setValueAt(String.format("Rp %,.0f", subtotal), i, 3);
                    hitungSubtotal();
                } else {
                    JOptionPane.showMessageDialog(this, "Stok tidak mencukupi!", 
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                }
                return;
            }
        }
        
        double subtotal = harga;
        Object[] row = {
            namaObat,
            String.format("Rp %,.0f", harga),
            1,
            String.format("Rp %,.0f", subtotal),
            obatId
        };
        tableModel.addRow(row);
        hitungSubtotal();
    }
    
    private void kurangiItemKeranjang() {
        int selectedRow = tableKeranjang.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item yang akan dikurangi!", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int jumlahSekarang = (int) tableModel.getValueAt(selectedRow, 2);
        
        if (jumlahSekarang > 1) {
            // Kurangi quantity
            String hargaStr = tableModel.getValueAt(selectedRow, 1).toString()
                .replace("Rp ", "").replace(",", "").replace(".", "");
            double harga = Double.parseDouble(hargaStr);
            
            int jumlahBaru = jumlahSekarang - 1;
            double subtotal = harga * jumlahBaru;
            
            tableModel.setValueAt(jumlahBaru, selectedRow, 2);
            tableModel.setValueAt(String.format("Rp %,.0f", subtotal), selectedRow, 3);
            hitungSubtotal();
        } else {
            // Jika quantity = 1, hapus item
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Quantity tinggal 1. Hapus item ini dari keranjang?", 
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                tableModel.removeRow(selectedRow);
                hitungSubtotal();
            }
        }
    }
    
    private void hapusDariKeranjang() {
        int selectedRow = tableKeranjang.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Pilih item yang akan dihapus!", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        tableModel.removeRow(selectedRow);
        hitungSubtotal();
    }
    
    private void hitungSubtotal() {
        double total = 0;
        for (int i = 0; i < tableModel.getRowCount(); i++) {
            String subtotalStr = tableModel.getValueAt(i, 3).toString();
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
            txtTotal.setText("Rp 0");
        }
    }
    
    private void hitungKembalian() {
        try {
            String metode = (String) cmbMetodePembayaran.getSelectedItem();
            
            // Jika bukan TUNAI, kembalian = 0
            if (!"TUNAI".equals(metode)) {
                txtKembalian.setText("Rp 0");
                txtKembalian.setBackground(new Color(212, 237, 218));
                txtKembalian.setForeground(new Color(40, 167, 69));
                return;
            }
            
            String totalStr = txtTotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            double total = Double.parseDouble(totalStr);
            double bayar = Double.parseDouble(txtBayar.getText().isEmpty() ? "0" : txtBayar.getText());
            
            double kembalian = bayar - total;
            txtKembalian.setText(String.format("Rp %,.0f", kembalian));
            
            if (kembalian < 0) {
                txtKembalian.setBackground(new Color(248, 215, 218));
                txtKembalian.setForeground(new Color(220, 53, 69));
            } else {
                txtKembalian.setBackground(new Color(212, 237, 218));
                txtKembalian.setForeground(new Color(40, 167, 69));
            }
        } catch (NumberFormatException e) {
            txtKembalian.setText("Rp 0");
        }
    }
    
    private void prosesBayar() {
        if (tableModel.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Keranjang masih kosong!", 
                "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            String totalStr = txtTotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            String bayarStr = txtBayar.getText();
            String kembalianStr = txtKembalian.getText().replace("Rp ", "").replace(",", "").replace(".", "");
            String metodePembayaran = (String) cmbMetodePembayaran.getSelectedItem();
            
            double total = Double.parseDouble(totalStr);
            double bayar;
            double kembalian;
            
            // Validasi berbeda untuk metode pembayaran
            if ("TUNAI".equals(metodePembayaran)) {
                if (bayarStr.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Masukkan uang bayar!", 
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                    txtBayar.requestFocus();
                    return;
                }
                bayar = Double.parseDouble(bayarStr);
                kembalian = Double.parseDouble(kembalianStr);
                
                if (bayar < total) {
                    JOptionPane.showMessageDialog(this, "Uang bayar kurang dari total!", 
                        "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } else {
                // Untuk non-tunai, bayar = total, kembalian = 0
                bayar = total;
                kembalian = 0;
            }
            
            Connection conn = DatabaseConnection.getConnection();
            conn.setAutoCommit(false);
            
            try {
                String subtotalStr = txtSubtotal.getText().replace("Rp ", "").replace(",", "").replace(".", "");
                double subtotal = Double.parseDouble(subtotalStr);
                double diskon = Double.parseDouble(txtDiskon.getText().isEmpty() ? "0" : txtDiskon.getText());
                double pajak = Double.parseDouble(txtPajak.getText().isEmpty() ? "0" : txtPajak.getText());
                
                String sqlTrx = "INSERT INTO transaksi (nomor_transaksi, user_id, total_item, subtotal, " +
                    "diskon, pajak, total_bayar, uang_bayar, kembalian, metode_pembayaran) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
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
                psTrx.setString(10, metodePembayaran);
                psTrx.executeUpdate();
                
                ResultSet rsKey = psTrx.getGeneratedKeys();
                int transaksiId = 0;
                if (rsKey.next()) {
                    transaksiId = rsKey.getInt(1);
                }
                
                String sqlDetail = "INSERT INTO detail_transaksi (transaksi_id, obat_id, nama_obat, " +
                    "harga_satuan, jumlah, subtotal) VALUES (?, ?, ?, ?, ?, ?)";
                PreparedStatement psDetail = conn.prepareStatement(sqlDetail);
                
                String sqlUpdateStok = "UPDATE obat SET stok = stok - ? WHERE obat_id = ?";
                PreparedStatement psStok = conn.prepareStatement(sqlUpdateStok);
                
                for (int i = 0; i < tableModel.getRowCount(); i++) {
                    String namaObat = tableModel.getValueAt(i, 0).toString();
                    String hargaStr = tableModel.getValueAt(i, 1).toString().replace("Rp ", "").replace(",", "").replace(".", "");
                    int jumlah = (int) tableModel.getValueAt(i, 2);
                    String subtotalItemStr = tableModel.getValueAt(i, 3).toString().replace("Rp ", "").replace(",", "").replace(".", "");
                    int obatId = (int) tableModel.getValueAt(i, 4);
                    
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
                
                String currentNomorTransaksi = nomorTransaksi;
                
                resetFormSetelahTransaksi();
                
                showSuccessDialog(transaksiId, total, bayar, kembalian, currentNomorTransaksi, metodePembayaran);
                
            } catch (SQLException e) {
                conn.rollback();
                throw e;
            } finally {
                conn.setAutoCommit(true);
            }
            
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), 
                "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
    
    private void showSuccessDialog(int transaksiId, double total, double bayar, double kembalian, 
                                   String nomorTransaksiLama, String metodePembayaran) {
        JDialog successDialog = new JDialog(this, "Transaksi Berhasil", true);
        successDialog.setLayout(new BorderLayout());
        successDialog.setSize(420, 420);
        successDialog.setLocationRelativeTo(this);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBorder(new EmptyBorder(25, 25, 25, 25));
        contentPanel.setBackground(Color.WHITE);

        JLabel iconLabel = new JLabel("✓", SwingConstants.CENTER);
        iconLabel.setFont(new Font("Segoe UI", Font.BOLD, 60));
        iconLabel.setForeground(new Color(40, 167, 69));
        iconLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel messageLabel = new JLabel("TRANSAKSI BERHASIL");
        messageLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        messageLabel.setForeground(new Color(40, 167, 69));
        messageLabel.setAlignmentX(Component.CENTER_ALIGNMENT);

        JPanel detailPanel = new JPanel(new GridLayout(5, 1, 0, 8));
        detailPanel.setBackground(Color.WHITE);
        detailPanel.setBorder(new EmptyBorder(15, 0, 15, 0));

        JLabel noLabel = new JLabel("No. Transaksi: " + nomorTransaksiLama, SwingConstants.CENTER);
        JLabel totalLabel = new JLabel("Total: Rp " + String.format("%,.0f", total), SwingConstants.CENTER);
        JLabel bayarLabel = new JLabel("Bayar: Rp " + String.format("%,.0f", bayar), SwingConstants.CENTER);
        JLabel metodeLabel = new JLabel("Metode: " + metodePembayaran, SwingConstants.CENTER);
        JLabel kembalianLabel = new JLabel("Kembalian: Rp " + String.format("%,.0f", kembalian), SwingConstants.CENTER);

        noLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        totalLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bayarLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        metodeLabel.setFont(new Font("Segoe UI", Font.BOLD, 13));
        metodeLabel.setForeground(new Color(0, 123, 255));
        kembalianLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        kembalianLabel.setForeground(new Color(40, 167, 69));

        detailPanel.add(noLabel);
        detailPanel.add(totalLabel);
        detailPanel.add(bayarLabel);
        detailPanel.add(metodeLabel);
        detailPanel.add(kembalianLabel);

        JPanel buttonPanel = new JPanel(new GridLayout(1, 3, 10, 0));
        buttonPanel.setBackground(Color.WHITE);
        buttonPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton btnPrint = new JButton("🖨 Cetak");
        btnPrint.setBackground(new Color(0, 123, 255));
        btnPrint.setForeground(Color.WHITE);
        btnPrint.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnPrint.setFocusPainted(false);
        btnPrint.setBorderPainted(false);
        btnPrint.setPreferredSize(new Dimension(0, 40));
        btnPrint.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnPrint.addActionListener(e -> {
            printStruk(transaksiId);
            successDialog.dispose();
        });

        JButton btnNewTransaction = new JButton("➕ Baru");
        btnNewTransaction.setBackground(new Color(40, 167, 69));
        btnNewTransaction.setForeground(Color.WHITE);
        btnNewTransaction.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnNewTransaction.setFocusPainted(false);
        btnNewTransaction.setBorderPainted(false);
        btnNewTransaction.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnNewTransaction.addActionListener(e -> {
            successDialog.dispose();
        });

        JButton btnClose = new JButton("✖ Tutup");
        btnClose.setBackground(new Color(108, 117, 125));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> {
            successDialog.dispose();
        });

        buttonPanel.add(btnPrint);
        buttonPanel.add(btnNewTransaction);
        buttonPanel.add(btnClose);

        contentPanel.add(iconLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 12)));
        contentPanel.add(messageLabel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        contentPanel.add(detailPanel);
        contentPanel.add(Box.createRigidArea(new Dimension(0, 18)));
        contentPanel.add(buttonPanel);

        successDialog.add(contentPanel, BorderLayout.CENTER);
        successDialog.setVisible(true);
    }
    
    private void printStruk(int transaksiId) {
        try {
            StrukPrinter strukPrinter = new StrukPrinter(transaksiId);
            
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
        if (tableModel.getRowCount() > 0) {
            int confirm = JOptionPane.showConfirmDialog(this, 
                "Batalkan transaksi? Semua item di keranjang akan dihapus.", 
                "Konfirmasi", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
            }
        } else {
            dispose();
        }
    }
    
    private void resetFormSetelahTransaksi() {
        tableModel.setRowCount(0);
        txtSubtotal.setText("Rp 0");
        txtDiskon.setText("0");
        txtPajak.setText("0");
        txtTotal.setText("Rp 0");
        txtBayar.setText("");
        txtKembalian.setText("Rp 0");
        txtSearch.setText("");
        cmbMetodePembayaran.setSelectedIndex(0); // Reset ke TUNAI
        txtBayar.setEnabled(true);
        txtBayar.setBackground(Color.WHITE);
        
        generateNomorTransaksi();
        txtKodeTransaksi.setText(nomorTransaksi);
        
        lblHeaderInfo.setText(nomorTransaksi + " • " + SessionManager.getCurrentNamaLengkap());
        
        loadProduk(selectedKategoriId);
    }
}