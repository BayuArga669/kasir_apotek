package view;

import config.DatabaseConnection;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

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
        setTitle("Kelola Data Master Obat - Apotek Sehat");
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Main Panel dengan background
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));
        
        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(155, 89, 182), 
                                                     getWidth(), 0, new Color(142, 68, 173));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(1200, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));
        
        JLabel lblTitle = new JLabel("📋 KELOLA DATA MASTER OBAT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);
        headerPanel.add(lblTitle, BorderLayout.WEST);
        
        // Custom TabbedPane
        tabbedPane = new JTabbedPane() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            }
        };
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.setBackground(new Color(245, 247, 250));
        tabbedPane.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Tab Kategori Penyakit
        tabbedPane.addTab("  Kategori Penyakit  ", createKategoriPanel());
        
        // Tab Jenis Obat
        tabbedPane.addTab("  Jenis Obat  ", createJenisPanel());
        
        // Tab Merk Obat
        tabbedPane.addTab("  Merk Obat  ", createMerkPanel());
        
        // Tab Bentuk Obat
        tabbedPane.addTab("  Bentuk Obat  ", createBentukPanel());
        
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    // ==================== PANEL KATEGORI ====================
    private JPanel createKategoriPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Panel Form dengan card style
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        JLabel titleForm = new JLabel("Form Input Kategori Penyakit");
        titleForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleForm.setForeground(new Color(155, 89, 182));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleForm, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lblKat = new JLabel("Nama Kategori:");
        lblKat.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lblKat, gbc);
        
        gbc.gridx = 1;
        txtKategori = createStyledTextField(35);
        formPanel.add(txtKategori, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lblDesk = new JLabel("Deskripsi:");
        lblDesk.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lblDesk, gbc);
        
        gbc.gridx = 1;
        txtDeskKategori = createStyledTextField(35);
        formPanel.add(txtDeskKategori, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setOpaque(false);
        
        JButton btnTambahKat = createStyledButton("➕ Tambah", new Color(46, 204, 113));
        JButton btnUpdateKat = createStyledButton("✏️ Update", new Color(52, 152, 219));
        JButton btnHapusKat = createStyledButton("🗑️ Hapus", new Color(231, 76, 60));
        JButton btnResetKat = createStyledButton("🔄 Reset", new Color(149, 165, 166));
        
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
        JPanel tablePanel = new JPanel(new BorderLayout(10, 10));
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        // Search Panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        searchPanel.setOpaque(false);
        
        JLabel lblSearch = new JLabel("🔍 Cari:");
        lblSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearchKategori = createStyledTextField(20);
        JButton btnSearchKat = createStyledButton("Cari", new Color(52, 152, 219));
        btnSearchKat.addActionListener(e -> loadKategori(txtSearchKategori.getText()));
        
        searchPanel.add(lblSearch);
        searchPanel.add(txtSearchKategori);
        searchPanel.add(btnSearchKat);
        
        String[] colKategori = {"ID", "Nama Kategori", "Deskripsi"};
        modelKategori = new DefaultTableModel(colKategori, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblKategori = createStyledTable(modelKategori);
        tblKategori.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) selectKategori();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblKategori);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        
        tablePanel.add(searchPanel, BorderLayout.NORTH);
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== PANEL JENIS OBAT ====================
    private JPanel createJenisPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleForm = new JLabel("Form Input Jenis Obat");
        titleForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleForm.setForeground(new Color(155, 89, 182));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleForm, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lbl1 = new JLabel("Kategori Penyakit:");
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl1, gbc);
        
        gbc.gridx = 1;
        cmbKategoriJenis = createStyledComboBox();
        formPanel.add(cmbKategoriJenis, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lbl2 = new JLabel("Jenis Obat:");
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl2, gbc);
        
        gbc.gridx = 1;
        cmbJenisObat = new JComboBox<>(new String[]{"-- Pilih Jenis Obat --", "generik", "paten"});
        styleComboBox(cmbJenisObat);
        cmbJenisObat.setSelectedIndex(0);
        formPanel.add(cmbJenisObat, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setOpaque(false);
        
        JButton btnTambahJenis = createStyledButton("➕ Tambah", new Color(46, 204, 113));
        JButton btnHapusJenis = createStyledButton("🗑️ Hapus", new Color(231, 76, 60));
        JButton btnResetJenis = createStyledButton("🔄 Reset", new Color(149, 165, 166));
        
        btnTambahJenis.addActionListener(e -> tambahJenis());
        btnHapusJenis.addActionListener(e -> hapusJenis());
        btnResetJenis.addActionListener(e -> resetFormJenis());
        
        btnPanel.add(btnTambahJenis);
        btnPanel.add(btnHapusJenis);
        btnPanel.add(btnResetJenis);
        formPanel.add(btnPanel, gbc);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        String[] colJenis = {"ID", "Kategori Penyakit", "Jenis Obat"};
        modelJenis = new DefaultTableModel(colJenis, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblJenis = createStyledTable(modelJenis);
        
        JScrollPane scrollPane = new JScrollPane(tblJenis);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== PANEL MERK OBAT ====================
    private JPanel createMerkPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleForm = new JLabel("Form Input Merk Obat");
        titleForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleForm.setForeground(new Color(155, 89, 182));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleForm, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lbl1 = new JLabel("Kategori Penyakit:");
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl1, gbc);
        
        gbc.gridx = 1;
        cmbKategoriMerk = createStyledComboBox();
        cmbKategoriMerk.addActionListener(e -> loadJenisForMerk());
        formPanel.add(cmbKategoriMerk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lbl2 = new JLabel("Jenis Obat:");
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl2, gbc);
        
        gbc.gridx = 1;
        cmbJenisMerk = createStyledComboBox();
        formPanel.add(cmbJenisMerk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lbl3 = new JLabel("Nama Merk:");
        lbl3.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl3, gbc);
        
        gbc.gridx = 1;
        txtMerk = createStyledTextField(35);
        formPanel.add(txtMerk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lbl4 = new JLabel("Pabrik:");
        lbl4.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl4, gbc);
        
        gbc.gridx = 1;
        txtPabrik = createStyledTextField(35);
        formPanel.add(txtPabrik, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setOpaque(false);
        
        JButton btnTambahMerk = createStyledButton("➕ Tambah", new Color(46, 204, 113));
        JButton btnUpdateMerk = createStyledButton("✏️ Update", new Color(52, 152, 219));
        JButton btnHapusMerk = createStyledButton("🗑️ Hapus", new Color(231, 76, 60));
        JButton btnResetMerk = createStyledButton("🔄 Reset", new Color(149, 165, 166));
        
        btnTambahMerk.addActionListener(e -> tambahMerk());
        btnUpdateMerk.addActionListener(e -> updateMerk());
        btnHapusMerk.addActionListener(e -> hapusMerk());
        btnResetMerk.addActionListener(e -> resetFormMerk());
        
        btnPanel.add(btnTambahMerk);
        btnPanel.add(btnUpdateMerk);
        btnPanel.add(btnHapusMerk);
        btnPanel.add(btnResetMerk);
        formPanel.add(btnPanel, gbc);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        String[] colMerk = {"ID", "Jenis ID", "Kategori", "Jenis", "Nama Merk", "Pabrik"};
        modelMerk = new DefaultTableModel(colMerk, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblMerk = createStyledTable(modelMerk);
        tblMerk.getColumnModel().getColumn(1).setMinWidth(0);
        tblMerk.getColumnModel().getColumn(1).setMaxWidth(0);
        tblMerk.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseClicked(java.awt.event.MouseEvent evt) {
                if (evt.getClickCount() == 1) selectMerk();
            }
        });
        
        JScrollPane scrollPane = new JScrollPane(tblMerk);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== PANEL BENTUK OBAT ====================
    private JPanel createBentukPanel() {
        JPanel panel = new JPanel(new BorderLayout(15, 15));
        panel.setBackground(new Color(245, 247, 250));
        panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(20, 25, 20, 25)
        ));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.anchor = GridBagConstraints.WEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        JLabel titleForm = new JLabel("Form Input Bentuk Obat");
        titleForm.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleForm.setForeground(new Color(155, 89, 182));
        gbc.gridx = 0; gbc.gridy = 0; gbc.gridwidth = 2;
        formPanel.add(titleForm, gbc);
        
        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1;
        JLabel lbl1 = new JLabel("Kategori Penyakit:");
        lbl1.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl1, gbc);
        
        gbc.gridx = 1;
        cmbKategoriBentuk = createStyledComboBox();
        cmbKategoriBentuk.addActionListener(e -> loadJenisForBentuk());
        formPanel.add(cmbKategoriBentuk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2;
        JLabel lbl2 = new JLabel("Jenis Obat:");
        lbl2.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl2, gbc);
        
        gbc.gridx = 1;
        cmbJenisBentuk = createStyledComboBox();
        cmbJenisBentuk.addActionListener(e -> loadMerkForBentuk());
        formPanel.add(cmbJenisBentuk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3;
        JLabel lbl3 = new JLabel("Merk Obat:");
        lbl3.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl3, gbc);
        
        gbc.gridx = 1;
        cmbMerkBentuk = createStyledComboBox();
        formPanel.add(cmbMerkBentuk, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4;
        JLabel lbl4 = new JLabel("Bentuk Obat:");
        lbl4.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        formPanel.add(lbl4, gbc);
        
        gbc.gridx = 1;
        cmbBentukObat = new JComboBox<>(new String[]{"-- Pilih Bentuk Obat --", "tablet", "kapsul", "cair", "salep", "sirup"});
        styleComboBox(cmbBentukObat);
        cmbBentukObat.setSelectedIndex(0);
        formPanel.add(cmbBentukObat, gbc);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        btnPanel.setOpaque(false);
        
        JButton btnTambahBentuk = createStyledButton("➕ Tambah", new Color(46, 204, 113));
        JButton btnHapusBentuk = createStyledButton("🗑️ Hapus", new Color(231, 76, 60));
        JButton btnResetBentuk = createStyledButton("🔄 Reset", new Color(149, 165, 166));
        
        btnTambahBentuk.addActionListener(e -> tambahBentuk());
        btnHapusBentuk.addActionListener(e -> hapusBentuk());
        btnResetBentuk.addActionListener(e -> resetFormBentuk());
        
        btnPanel.add(btnTambahBentuk);
        btnPanel.add(btnHapusBentuk);
        btnPanel.add(btnResetBentuk);
        formPanel.add(btnPanel, gbc);
        
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        
        String[] colBentuk = {"ID", "Merk ID", "Kategori", "Jenis", "Merk", "Bentuk"};
        modelBentuk = new DefaultTableModel(colBentuk, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        tblBentuk = createStyledTable(modelBentuk);
        tblBentuk.getColumnModel().getColumn(1).setMinWidth(0);
        tblBentuk.getColumnModel().getColumn(1).setMaxWidth(0);
        
        JScrollPane scrollPane = new JScrollPane(tblBentuk);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);
        
        panel.add(formPanel, BorderLayout.NORTH);
        panel.add(tablePanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // ==================== STYLING METHODS ====================
    private JTextField createStyledTextField(int columns) {
        JTextField textField = new JTextField(columns);
        textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        textField.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));
        return textField;
    }
    
    private JComboBox<String> createStyledComboBox() {
        JComboBox<String> comboBox = new JComboBox<>();
        styleComboBox(comboBox);
        return comboBox;
    }
    
    private void styleComboBox(JComboBox<String> comboBox) {
        comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        comboBox.setPreferredSize(new Dimension(350, 32));
        comboBox.setBackground(Color.WHITE);
    }
    
    private JButton createStyledButton(String text, Color color) {
        JButton button = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (getModel().isPressed()) {
                    g2.setColor(color.darker());
                } else if (getModel().isRollover()) {
                    g2.setColor(color.brighter());
                } else {
                    g2.setColor(color);
                }
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setForeground(Color.WHITE);
        button.setContentAreaFilled(false);
        button.setFocusPainted(false);
        button.setBorderPainted(false);
        button.setPreferredSize(new Dimension(110, 35));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
    }
    
    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        table.setRowHeight(28);
        table.setGridColor(new Color(230, 230, 230));
        table.setSelectionBackground(new Color(155, 89, 182, 50));
        table.setSelectionForeground(Color.BLACK);
        table.setShowVerticalLines(true);
        table.setShowHorizontalLines(true);
        
        // Header styling
        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(155, 89, 182));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));
        
        // Center align for ID column
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(0).setPreferredWidth(50);
        
        return table;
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
            JOptionPane.showMessageDialog(this, "Nama kategori harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            
            JOptionPane.showMessageDialog(this, "Kategori berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormKategori();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateKategori() {
        int row = tblKategori.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diupdate!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) modelKategori.getValueAt(row, 0);
        String nama = txtKategori.getText().trim();
        String desk = txtDeskKategori.getText().trim();
        
        if (nama.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama kategori harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            
            JOptionPane.showMessageDialog(this, "Kategori berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormKategori();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void hapusKategori() {
        int row = tblKategori.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                
                JOptionPane.showMessageDialog(this, "Kategori berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetFormKategori();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
    
    // Method untuk cek apakah jenis obat sudah ada untuk kategori tertentu
    private boolean isJenisExist(int kategoriId, String namaJenis) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT COUNT(*) FROM jenis_obat WHERE kategori_id = ? AND nama_jenis = ?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ps.setString(2, namaJenis);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                int count = rs.getInt(1);
                rs.close();
                ps.close();
                return count > 0;
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return false;
    }
    
    private void tambahJenis() {
        if (cmbKategoriJenis.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (cmbJenisObat.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Pilih jenis obat terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String selected = cmbKategoriJenis.getSelectedItem().toString();
        int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
        String jenis = cmbJenisObat.getSelectedItem().toString();
        
        // Cek apakah jenis obat sudah ada untuk kategori ini
        if (isJenisExist(kategoriId, jenis)) {
            JOptionPane.showMessageDialog(this, 
                "Jenis obat '" + jenis + "' sudah ada untuk kategori ini!\nTidak dapat menambahkan duplikat.", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "INSERT INTO jenis_obat (kategori_id, nama_jenis) VALUES (?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ps.setString(2, jenis);
            ps.executeUpdate();
            ps.close();
            
            JOptionPane.showMessageDialog(this, "Jenis obat berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormJenis();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void hapusJenis() {
        int row = tblJenis.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                
                JOptionPane.showMessageDialog(this, "Jenis obat berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetFormJenis();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void resetFormJenis() {
        cmbKategoriJenis.setSelectedIndex(-1);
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
        if (cmbKategoriMerk.getSelectedIndex() == -1) return;
        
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
            
            // Set agar tidak ada yang terpilih
            if (cmbJenisMerk.getItemCount() > 0) {
                cmbJenisMerk.setSelectedIndex(-1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void tambahMerk() {
        if (cmbJenisMerk.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dan jenis terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        String selected = cmbJenisMerk.getSelectedItem().toString();
        int jenisId = Integer.parseInt(selected.split(" - ")[0]);
        String merk = txtMerk.getText().trim();
        String pabrik = txtPabrik.getText().trim();
        
        if (merk.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama merk harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            
            JOptionPane.showMessageDialog(this, "Merk obat berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormMerk();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void updateMerk() {
        int row = tblMerk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan diupdate!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (cmbJenisMerk.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori dan jenis terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int id = (int) modelMerk.getValueAt(row, 0);
        String selected = cmbJenisMerk.getSelectedItem().toString();
        int jenisId = Integer.parseInt(selected.split(" - ")[0]);
        String merk = txtMerk.getText().trim();
        String pabrik = txtPabrik.getText().trim();
        
        if (merk.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama merk harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            
            JOptionPane.showMessageDialog(this, "Merk obat berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormMerk();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void hapusMerk() {
        int row = tblMerk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                
                JOptionPane.showMessageDialog(this, "Merk obat berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetFormMerk();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void selectMerk() {
        int row = tblMerk.getSelectedRow();
        if (row != -1) {
            String kategori = modelMerk.getValueAt(row, 2).toString();
            for (int i = 0; i < cmbKategoriMerk.getItemCount(); i++) {
                if (cmbKategoriMerk.getItemAt(i).contains(kategori)) {
                    cmbKategoriMerk.setSelectedIndex(i);
                    break;
                }
            }
            
            int jenisId = (int) modelMerk.getValueAt(row, 1);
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
        cmbKategoriMerk.setSelectedIndex(-1);
        cmbJenisMerk.removeAllItems();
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
        if (cmbKategoriBentuk.getSelectedIndex() == -1) return;
        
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
            
            // Set agar tidak ada yang terpilih
            if (cmbJenisBentuk.getItemCount() > 0) {
                cmbJenisBentuk.setSelectedIndex(-1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadMerkForBentuk() {
        cmbMerkBentuk.removeAllItems();
        if (cmbJenisBentuk.getSelectedIndex() == -1) return;
        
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
            
            // Set agar tidak ada yang terpilih
            if (cmbMerkBentuk.getItemCount() > 0) {
                cmbMerkBentuk.setSelectedIndex(-1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void tambahBentuk() {
        if (cmbMerkBentuk.getSelectedIndex() == -1) {
            JOptionPane.showMessageDialog(this, "Pilih kategori, jenis, dan merk terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        if (cmbBentukObat.getSelectedIndex() == 0) {
            JOptionPane.showMessageDialog(this, "Pilih bentuk obat terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            
            JOptionPane.showMessageDialog(this, "Bentuk obat berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            resetFormBentuk();
            loadAllData();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void hapusBentuk() {
        int row = tblBentuk.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Pilih data yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                
                JOptionPane.showMessageDialog(this, "Bentuk obat berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                resetFormBentuk();
                loadAllData();
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    private void resetFormBentuk() {
        cmbKategoriBentuk.setSelectedIndex(-1);
        cmbJenisBentuk.removeAllItems();
        cmbMerkBentuk.removeAllItems();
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
            
            // Set agar tidak ada yang terpilih saat pertama kali load
            if (cmbKategoriJenis.getItemCount() > 0) {
                cmbKategoriJenis.setSelectedIndex(-1);
            }
            if (cmbKategoriMerk.getItemCount() > 0) {
                cmbKategoriMerk.setSelectedIndex(-1);
            }
            if (cmbKategoriBentuk.getItemCount() > 0) {
                cmbKategoriBentuk.setSelectedIndex(-1);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}