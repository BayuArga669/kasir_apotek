package view;

import config.DatabaseConnection;
import util.SessionManager;
import java.awt.*;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.TableRowSorter;

public class FormMasterObatKasir extends JFrame {
    
    private JTable tableObat;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JComboBox<String> cmbFilterKategori;
    private JComboBox<String> cmbFilterJenis;
    private JComboBox<String> cmbFilterMerk;
    private JComboBox<String> cmbFilterBentuk;
    private JLabel lblTotalObat, lblTotalStok, lblTotalNilai;
    private TableRowSorter<DefaultTableModel> sorter;
    
    public FormMasterObatKasir () {
        initComponents();
        loadKategoriFilter();
        loadData();
        setLocationRelativeTo(null);
    }
    
    private void initComponents() {
        setTitle("Master Data Obat");
        setSize(1400, 800);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        
        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout(0, 0));
        mainPanel.setBackground(Color.WHITE);
        
        // Header
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(52, 152, 219));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 20, 15, 20));
        
        JLabel lblTitle = new JLabel("📦 MASTER DATA OBAT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(Color.WHITE);
        
        JLabel lblUser = new JLabel("User: " + SessionManager.getCurrentNamaLengkap());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblUser.setForeground(Color.WHITE);
        
        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(lblUser, BorderLayout.EAST);
        
        // Filter Panel
        JPanel filterPanel = new JPanel();
        filterPanel.setLayout(new BoxLayout(filterPanel, BoxLayout.Y_AXIS));
        filterPanel.setBackground(new Color(236, 240, 241));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Baris 1: Search
        JPanel searchRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        searchRow.setBackground(new Color(236, 240, 241));
        
        JLabel lblSearch = new JLabel("🔍 Cari:");
        lblSearch.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        txtSearch = new JTextField(30);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtSearch.setPreferredSize(new Dimension(300, 32));
        txtSearch.addKeyListener(new java.awt.event.KeyAdapter() {
            public void keyReleased(java.awt.event.KeyEvent evt) {
                searchData();
            }
        });
        
        searchRow.add(lblSearch);
        searchRow.add(txtSearch);
        
        // Baris 2: Filter
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        filterRow.setBackground(new Color(236, 240, 241));
        
        JLabel lblKategori = new JLabel("Kategori:");
        lblKategori.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbFilterKategori = new JComboBox<>();
        cmbFilterKategori.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilterKategori.setPreferredSize(new Dimension(180, 32));
        cmbFilterKategori.addActionListener(e -> {
            loadJenisFilter();
            filterData();
        });
        
        JLabel lblJenis = new JLabel("Jenis:");
        lblJenis.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbFilterJenis = new JComboBox<>();
        cmbFilterJenis.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilterJenis.setPreferredSize(new Dimension(150, 32));
        cmbFilterJenis.addActionListener(e -> {
            loadMerkFilter();
            filterData();
        });
        
        JLabel lblMerk = new JLabel("Merk:");
        lblMerk.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbFilterMerk = new JComboBox<>();
        cmbFilterMerk.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilterMerk.setPreferredSize(new Dimension(150, 32));
        cmbFilterMerk.addActionListener(e -> {
            loadBentukFilter();
            filterData();
        });
        
        JLabel lblBentuk = new JLabel("Bentuk:");
        lblBentuk.setFont(new Font("Segoe UI", Font.BOLD, 12));
        
        cmbFilterBentuk = new JComboBox<>();
        cmbFilterBentuk.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbFilterBentuk.setPreferredSize(new Dimension(120, 32));
        cmbFilterBentuk.addActionListener(e -> filterData());
        
        JButton btnRefresh = new JButton("🔄 Refresh");
        btnRefresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnRefresh.setBackground(new Color(52, 152, 219));
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorderPainted(false);
        btnRefresh.setPreferredSize(new Dimension(120, 32));
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cmbFilterKategori.setSelectedIndex(0);
            loadData();
        });
        
        JButton btnExport = new JButton("📥 Export");
        btnExport.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnExport.setBackground(new Color(46, 204, 113));
        btnExport.setForeground(Color.WHITE);
        btnExport.setFocusPainted(false);
        btnExport.setBorderPainted(false);
        btnExport.setPreferredSize(new Dimension(120, 32));
        btnExport.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnExport.addActionListener(e -> exportToExcel());
        
        filterRow.add(lblKategori);
        filterRow.add(cmbFilterKategori);
        filterRow.add(lblJenis);
        filterRow.add(cmbFilterJenis);
        filterRow.add(lblMerk);
        filterRow.add(cmbFilterMerk);
        filterRow.add(lblBentuk);
        filterRow.add(cmbFilterBentuk);
        filterRow.add(btnRefresh);
        filterRow.add(btnExport);
        
        filterPanel.add(searchRow);
        filterPanel.add(filterRow);
        
        // Table
        String[] columns = {
            "ID", "Kode Obat", "Kategori", "Jenis", "Merk", 
            "Bentuk", "Ukuran", "Nama Lengkap", "Stok", 
            "Harga Modal", "Harga Jual", "Margin", "Nilai Stok"
        };
        
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
            
            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 8) return Integer.class;
                if (columnIndex == 9 || columnIndex == 10 || columnIndex == 12) 
                    return Double.class;
                return String.class;
            }
        };
        
        tableObat = new JTable(tableModel);
        tableObat.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        tableObat.setRowHeight(28);
        tableObat.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 11));
        tableObat.getTableHeader().setBackground(new Color(52, 152, 219));
        tableObat.getTableHeader().setForeground(Color.WHITE);
        tableObat.setSelectionBackground(new Color(224, 247, 250));
        tableObat.setSelectionForeground(Color.BLACK);
        tableObat.setGridColor(new Color(189, 195, 199));
        
        // Set column widths
        tableObat.getColumnModel().getColumn(0).setPreferredWidth(50);
        tableObat.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(2).setPreferredWidth(120);
        tableObat.getColumnModel().getColumn(3).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(4).setPreferredWidth(120);
        tableObat.getColumnModel().getColumn(5).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(6).setPreferredWidth(80);
        tableObat.getColumnModel().getColumn(7).setPreferredWidth(250);
        tableObat.getColumnModel().getColumn(8).setPreferredWidth(60);
        tableObat.getColumnModel().getColumn(9).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(10).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(11).setPreferredWidth(80);
        tableObat.getColumnModel().getColumn(12).setPreferredWidth(120);
        
        // Sorting
        sorter = new TableRowSorter<>(tableModel);
        tableObat.setRowSorter(sorter);
        
        JScrollPane scrollPane = new JScrollPane(tableObat);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(189, 195, 199)));
        
        // Summary Panel
        JPanel summaryPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 30, 15));
        summaryPanel.setBackground(new Color(248, 249, 250));
        summaryPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(220, 224, 228)),
            BorderFactory.createEmptyBorder(10, 20, 10, 20)
        ));
        
        lblTotalObat = createSummaryLabel("Total Jenis Obat: 0", new Color(52, 152, 219));
        lblTotalStok = createSummaryLabel("Total Stok: 0", new Color(46, 204, 113));
        lblTotalNilai = createSummaryLabel("Total Nilai Stok: Rp 0", new Color(241, 196, 15));
        
        summaryPanel.add(lblTotalObat);
        summaryPanel.add(createSeparator());
        summaryPanel.add(lblTotalStok);
        summaryPanel.add(createSeparator());
        summaryPanel.add(lblTotalNilai);
        
        // Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 15));
        buttonPanel.setBackground(Color.WHITE);
        
        JButton btnDetail = new JButton("ℹ Detail Obat");
        btnDetail.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnDetail.setBackground(new Color(52, 152, 219));
        btnDetail.setForeground(Color.WHITE);
        btnDetail.setFocusPainted(false);
        btnDetail.setBorderPainted(false);
        btnDetail.setPreferredSize(new Dimension(130, 36));
        btnDetail.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnDetail.addActionListener(e -> showDetail());
        
        JButton btnClose = new JButton("✖ Tutup");
        btnClose.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnClose.setBackground(new Color(149, 165, 166));
        btnClose.setForeground(Color.WHITE);
        btnClose.setFocusPainted(false);
        btnClose.setBorderPainted(false);
        btnClose.setPreferredSize(new Dimension(100, 36));
        btnClose.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnClose.addActionListener(e -> dispose());
        
        buttonPanel.add(btnDetail);
        buttonPanel.add(btnClose);
        
        // Center Panel (Table + Summary)
        JPanel centerPanel = new JPanel(new BorderLayout());
        centerPanel.setBackground(Color.WHITE);
        centerPanel.add(scrollPane, BorderLayout.CENTER);
        centerPanel.add(summaryPanel, BorderLayout.SOUTH);
        
        // Bottom Panel (Button)
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);
        bottomPanel.add(buttonPanel, BorderLayout.CENTER);
        
        // Assembly
        mainPanel.add(headerPanel, BorderLayout.NORTH);
        
        JPanel contentWrapper = new JPanel(new BorderLayout());
        contentWrapper.add(filterPanel, BorderLayout.NORTH);
        contentWrapper.add(centerPanel, BorderLayout.CENTER);
        contentWrapper.add(bottomPanel, BorderLayout.SOUTH);
        
        mainPanel.add(contentWrapper, BorderLayout.CENTER);
        
        add(mainPanel);
    }
    
    private JLabel createSeparator() {
        JLabel sep = new JLabel("|");
        sep.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        sep.setForeground(new Color(189, 195, 199));
        return sep;
    }
    
    private JLabel createSummaryLabel(String text, Color color) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 13));
        label.setForeground(color);
        return label;
    }
    
    private void loadKategoriFilter() {
        cmbFilterKategori.removeAllItems();
        cmbFilterKategori.addItem("-- Semua Kategori --");
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM kategori_penyakit ORDER BY nama_kategori";
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            while (rs.next()) {
                cmbFilterKategori.addItem(rs.getInt("kategori_id") + " - " + 
                    rs.getString("nama_kategori"));
            }
            
            rs.close();
            st.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadJenisFilter() {
        cmbFilterJenis.removeAllItems();
        cmbFilterMerk.removeAllItems();
        cmbFilterBentuk.removeAllItems();
        
        cmbFilterJenis.addItem("-- Semua Jenis --");
        cmbFilterMerk.addItem("-- Semua Merk --");
        cmbFilterBentuk.addItem("-- Semua Bentuk --");
        
        if (cmbFilterKategori.getSelectedIndex() == 0) return;
        
        try {
            String selected = cmbFilterKategori.getSelectedItem().toString();
            int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM jenis_obat WHERE kategori_id = ? ORDER BY nama_jenis";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, kategoriId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                cmbFilterJenis.addItem(rs.getInt("jenis_id") + " - " + 
                    rs.getString("nama_jenis"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadMerkFilter() {
        cmbFilterMerk.removeAllItems();
        cmbFilterBentuk.removeAllItems();
        
        cmbFilterMerk.addItem("-- Semua Merk --");
        cmbFilterBentuk.addItem("-- Semua Bentuk --");
        
        if (cmbFilterJenis.getSelectedIndex() == 0) return;
        
        try {
            String selected = cmbFilterJenis.getSelectedItem().toString();
            int jenisId = Integer.parseInt(selected.split(" - ")[0]);
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM merk_obat WHERE jenis_id = ? ORDER BY nama_merk";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, jenisId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                cmbFilterMerk.addItem(rs.getInt("merk_id") + " - " + 
                    rs.getString("nama_merk"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadBentukFilter() {
        cmbFilterBentuk.removeAllItems();
        cmbFilterBentuk.addItem("-- Semua Bentuk --");
        
        if (cmbFilterMerk.getSelectedIndex() == 0) return;
        
        try {
            String selected = cmbFilterMerk.getSelectedItem().toString();
            int merkId = Integer.parseInt(selected.split(" - ")[0]);
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM bentuk_obat WHERE merk_id = ? ORDER BY nama_bentuk";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, merkId);
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                cmbFilterBentuk.addItem(rs.getInt("bentuk_id") + " - " + 
                    rs.getString("nama_bentuk"));
            }
            
            rs.close();
            ps.close();
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void loadData() {
        tableModel.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT " +
                "o.obat_id, o.kode_obat, " +
                "kp.nama_kategori, " +
                "jo.nama_jenis, " +
                "mo.nama_merk, " +
                "bo.nama_bentuk, " +
                "o.ukuran, " +
                "v.nama_lengkap, " +
                "o.stok, " +
                "o.harga_beli, " +
                "o.harga_jual, " +
                "((o.harga_jual - o.harga_beli) / o.harga_beli * 100) as margin, " +
                "(o.stok * o.harga_beli) as nilai_stok " +
                "FROM obat o " +
                "JOIN bentuk_obat bo ON o.bentuk_id = bo.bentuk_id " +
                "JOIN merk_obat mo ON bo.merk_id = mo.merk_id " +
                "JOIN jenis_obat jo ON mo.jenis_id = jo.jenis_id " +
                "JOIN kategori_penyakit kp ON jo.kategori_id = kp.kategori_id " +
                "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id " +
                "ORDER BY o.kode_obat";
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql);
            
            int totalObat = 0;
            int totalStok = 0;
            double totalNilai = 0;
            
            while (rs.next()) {
                int stok = rs.getInt("stok");
                double hargaBeli = rs.getDouble("harga_beli");
                double hargaJual = rs.getDouble("harga_jual");
                double margin = rs.getDouble("margin");
                double nilaiStok = rs.getDouble("nilai_stok");
                
                Object[] row = {
                    rs.getInt("obat_id"),
                    rs.getString("kode_obat"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_jenis"),
                    rs.getString("nama_merk"),
                    rs.getString("nama_bentuk"),
                    rs.getString("ukuran"),
                    rs.getString("nama_lengkap"),
                    stok,
                    hargaBeli,
                    hargaJual,
                    String.format("%.1f%%", margin),
                    nilaiStok
                };
                
                tableModel.addRow(row);
                
                totalObat++;
                totalStok += stok;
                totalNilai += nilaiStok;
            }
            
            lblTotalObat.setText("Total Jenis Obat: " + totalObat);
            lblTotalStok.setText("Total Stok: " + String.format("%,d", totalStok));
            lblTotalNilai.setText("Total Nilai Stok: Rp " + String.format("%,.0f", totalNilai));
            
            rs.close();
            st.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, 
                "Error memuat data: " + e.getMessage(), 
                "Error", 
                JOptionPane.ERROR_MESSAGE);
        }
    }
    
    private void searchData() {
        String keyword = txtSearch.getText().toLowerCase();
        
        if (keyword.isEmpty()) {
            sorter.setRowFilter(null);
        } else {
            sorter.setRowFilter(RowFilter.regexFilter("(?i)" + keyword));
        }
        
        updateSummary();
    }
    
    private void filterData() {
        tableModel.setRowCount(0);
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            StringBuilder sql = new StringBuilder();
            
            sql.append("SELECT " +
                "o.obat_id, o.kode_obat, " +
                "kp.nama_kategori, " +
                "jo.nama_jenis, " +
                "mo.nama_merk, " +
                "bo.nama_bentuk, " +
                "o.ukuran, " +
                "v.nama_lengkap, " +
                "o.stok, " +
                "o.harga_beli, " +
                "o.harga_jual, " +
                "((o.harga_jual - o.harga_beli) / o.harga_beli * 100) as margin, " +
                "(o.stok * o.harga_beli) as nilai_stok " +
                "FROM obat o " +
                "JOIN bentuk_obat bo ON o.bentuk_id = bo.bentuk_id " +
                "JOIN merk_obat mo ON bo.merk_id = mo.merk_id " +
                "JOIN jenis_obat jo ON mo.jenis_id = jo.jenis_id " +
                "JOIN kategori_penyakit kp ON jo.kategori_id = kp.kategori_id " +
                "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id WHERE 1=1 ");
            
            boolean hasKategori = cmbFilterKategori.getSelectedIndex() > 0;
            boolean hasJenis = cmbFilterJenis.getSelectedIndex() > 0;
            boolean hasMerk = cmbFilterMerk.getSelectedIndex() > 0;
            boolean hasBentuk = cmbFilterBentuk.getSelectedIndex() > 0;
            
            if (hasKategori) {
                String selected = cmbFilterKategori.getSelectedItem().toString();
                int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
                sql.append("AND kp.kategori_id = ").append(kategoriId).append(" ");
            }
            
            if (hasJenis) {
                String selected = cmbFilterJenis.getSelectedItem().toString();
                int jenisId = Integer.parseInt(selected.split(" - ")[0]);
                sql.append("AND jo.jenis_id = ").append(jenisId).append(" ");
            }
            
            if (hasMerk) {
                String selected = cmbFilterMerk.getSelectedItem().toString();
                int merkId = Integer.parseInt(selected.split(" - ")[0]);
                sql.append("AND mo.merk_id = ").append(merkId).append(" ");
            }
            
            if (hasBentuk) {
                String selected = cmbFilterBentuk.getSelectedItem().toString();
                int bentukId = Integer.parseInt(selected.split(" - ")[0]);
                sql.append("AND bo.bentuk_id = ").append(bentukId).append(" ");
            }
            
            sql.append("ORDER BY o.kode_obat");
            
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery(sql.toString());
            
            int totalObat = 0;
            int totalStok = 0;
            double totalNilai = 0;
            
            while (rs.next()) {
                int stok = rs.getInt("stok");
                double hargaBeli = rs.getDouble("harga_beli");
                double hargaJual = rs.getDouble("harga_jual");
                double margin = rs.getDouble("margin");
                double nilaiStok = rs.getDouble("nilai_stok");
                
                Object[] row = {
                    rs.getInt("obat_id"),
                    rs.getString("kode_obat"),
                    rs.getString("nama_kategori"),
                    rs.getString("nama_jenis"),
                    rs.getString("nama_merk"),
                    rs.getString("nama_bentuk"),
                    rs.getString("ukuran"),
                    rs.getString("nama_lengkap"),
                    stok,
                    hargaBeli,
                    hargaJual,
                    String.format("%.1f%%", margin),
                    nilaiStok
                };
                
                tableModel.addRow(row);
                
                totalObat++;
                totalStok += stok;
                totalNilai += nilaiStok;
            }
            
            lblTotalObat.setText("Total Jenis Obat: " + totalObat);
            lblTotalStok.setText("Total Stok: " + String.format("%,d", totalStok));
            lblTotalNilai.setText("Total Nilai Stok: Rp " + String.format("%,.0f", totalNilai));
            
            rs.close();
            st.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void updateSummary() {
        int totalObat = tableObat.getRowCount();
        int totalStok = 0;
        double totalNilai = 0;
        
        for (int i = 0; i < tableObat.getRowCount(); i++) {
            totalStok += (int) tableObat.getValueAt(i, 8);
            totalNilai += (double) tableObat.getValueAt(i, 12);
        }
        
        lblTotalObat.setText("Total Jenis Obat: " + totalObat);
        lblTotalStok.setText("Total Stok: " + String.format("%,d", totalStok));
        lblTotalNilai.setText("Total Nilai Stok: Rp " + String.format("%,.0f", totalNilai));
    }
    
    private void showDetail() {
        int selectedRow = tableObat.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, 
                "Pilih obat yang akan dilihat detailnya!", 
                "Peringatan", 
                JOptionPane.WARNING_MESSAGE);
            return;
        }
        
        int modelRow = tableObat.convertRowIndexToModel(selectedRow);
        int obatId = (int) tableModel.getValueAt(modelRow, 0);
        
        showDetailDialog(obatId);
    }
    
    private void showDetailDialog(int obatId) {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT o.*, v.nama_lengkap, " +
                "kp.nama_kategori, jo.nama_jenis, mo.nama_merk, bo.nama_bentuk " +
                "FROM obat o " +
                "JOIN bentuk_obat bo ON o.bentuk_id = bo.bentuk_id " +
                "JOIN merk_obat mo ON bo.merk_id = mo.merk_id " +
                "JOIN jenis_obat jo ON mo.jenis_id = jo.jenis_id " +
                "JOIN kategori_penyakit kp ON jo.kategori_id = kp.kategori_id " +
                "JOIN view_obat_lengkap v ON o.obat_id = v.obat_id " +
                "WHERE o.obat_id = ?";
            
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setInt(1, obatId);
            ResultSet rs = ps.executeQuery();
            
            if (rs.next()) {
                JDialog dialog = new JDialog(this, "Detail Obat", true);
                dialog.setSize(500, 550);
                dialog.setLocationRelativeTo(this);
                
                JPanel panel = new JPanel(new GridBagLayout());
                panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
                panel.setBackground(Color.WHITE);
                
                GridBagConstraints gbc = new GridBagConstraints();
                gbc.fill = GridBagConstraints.HORIZONTAL;
                gbc.insets = new Insets(8, 8, 8, 8);
                gbc.gridx = 0;
                gbc.gridy = 0;
                
                addDetailRow(panel, gbc, "Kode Obat:", rs.getString("kode_obat"));
                addDetailRow(panel, gbc, "Nama Lengkap:", rs.getString("nama_lengkap"));
                addDetailRow(panel, gbc, "Kategori:", rs.getString("nama_kategori"));
                addDetailRow(panel, gbc, "Jenis:", rs.getString("nama_jenis"));
                addDetailRow(panel, gbc, "Merk:", rs.getString("nama_merk"));
                addDetailRow(panel, gbc, "Bentuk:", rs.getString("nama_bentuk"));
                addDetailRow(panel, gbc, "Ukuran:", rs.getString("ukuran"));
                addDetailRow(panel, gbc, "Stok:", String.valueOf(rs.getInt("stok")));
                addDetailRow(panel, gbc, "Harga Modal:", String.format("Rp %,.0f", rs.getDouble("harga_modal")));
                addDetailRow(panel, gbc, "Harga Jual:", String.format("Rp %,.0f", rs.getDouble("harga_jual")));
                
                double margin = ((rs.getDouble("harga_jual") - rs.getDouble("harga_modal")) / 
                    rs.getDouble("harga_modal")) * 100;
                addDetailRow(panel, gbc, "Margin:", String.format("%.1f%%", margin));
                
                double nilaiStok = rs.getInt("stok") * rs.getDouble("harga_modal");
                addDetailRow(panel, gbc, "Nilai Stok:", String.format("Rp %,.0f", nilaiStok));
                
                JButton btnClose = new JButton("Tutup");
                btnClose.setBackground(new Color(52, 152, 219));
                btnClose.setForeground(Color.WHITE);
                btnClose.setFocusPainted(false);
                btnClose.addActionListener(e -> dialog.dispose());
                
                gbc.gridy++;
                gbc.gridwidth = 2;
                gbc.insets = new Insets(20, 8, 8, 8);
                panel.add(btnClose, gbc);
                
                dialog.add(new JScrollPane(panel));
                dialog.setVisible(true);
            }
            
            rs.close();
            ps.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
    
    private void addDetailRow(JPanel panel, GridBagConstraints gbc, String label, String value) {
        JLabel lblLabel = new JLabel(label);
        lblLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gbc.gridx = 0;
        gbc.weightx = 0.3;
        panel.add(lblLabel, gbc);
        
        JLabel lblValue = new JLabel(value);
        lblValue.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        gbc.gridx = 1;
        gbc.weightx = 0.7;
        panel.add(lblValue, gbc);
        
        gbc.gridy++;
    }
    
    private void exportToExcel() {
        JOptionPane.showMessageDialog(this, 
            "Fitur export ke Excel akan segera hadir!", 
            "Info", 
            JOptionPane.INFORMATION_MESSAGE);
    }
}