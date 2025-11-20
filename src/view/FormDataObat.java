// FormDataObat.java
package view;

import config.DatabaseConnection;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.sql.*;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import com.toedter.calendar.JDateChooser;

public class FormDataObat extends JFrame {
    private JTable tableObat;
    private DefaultTableModel tableModel;
    private JTextField txtSearch;
    private JButton btnSearch, btnTambah, btnEdit, btnHapus, btnRefresh;
    private javax.swing.Timer searchTimer; // ✅ Added for live search debounce

    public FormDataObat() {
        initComponents();
        loadData("");
        setLocationRelativeTo(null);
    }

    private void initComponents() {
        setTitle("Kelola Data Obat - Apotek Sehat");
        setSize(1300, 750);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);

        // Main Panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(245, 247, 250));

        // Header Panel dengan gradient
        JPanel headerPanel = new JPanel(new BorderLayout()) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                GradientPaint gp = new GradientPaint(0, 0, new Color(46, 204, 113), 
                                                     getWidth(), 0, new Color(39, 174, 96));
                g2d.setPaint(gp);
                g2d.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        headerPanel.setPreferredSize(new Dimension(1300, 70));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(15, 25, 15, 25));

        JLabel lblTitle = new JLabel("💊 KELOLA DATA OBAT");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 24));
        lblTitle.setForeground(Color.WHITE);

        // Panel pencarian
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        searchPanel.setOpaque(false);

        JLabel lblSearch = new JLabel("🔍");
        lblSearch.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 18));
        lblSearch.setForeground(Color.WHITE);

        txtSearch = new JTextField(25);
        txtSearch.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtSearch.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 10, 5, 10)
        ));

        // ✅ Setup live search dengan debounce timer
        searchTimer = new javax.swing.Timer(300, e -> {
            loadData(txtSearch.getText());
        });
        searchTimer.setRepeats(false); // hanya jalan sekali per trigger

        txtSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            @Override
            public void insertUpdate(javax.swing.event.DocumentEvent e) {
                searchTimer.restart();
            }
            @Override
            public void removeUpdate(javax.swing.event.DocumentEvent e) {
                searchTimer.restart();
            }
            @Override
            public void changedUpdate(javax.swing.event.DocumentEvent e) {
                searchTimer.restart();
            }
        });

        btnSearch = createHeaderButton("Cari", new Color(52, 152, 219));
        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));

        searchPanel.add(lblSearch);
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(searchPanel, BorderLayout.EAST);

        // Content Panel
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(new Color(245, 247, 250));
        contentPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        // Table Panel
        JPanel tablePanel = new JPanel(new BorderLayout());
        tablePanel.setBackground(Color.WHITE);
        tablePanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));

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
        tableObat.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tableObat.setRowHeight(30);
        tableObat.setGridColor(new Color(230, 230, 230));
        tableObat.setSelectionBackground(new Color(46, 204, 113, 50));
        tableObat.setSelectionForeground(Color.BLACK);
        tableObat.setShowVerticalLines(true);
        tableObat.setShowHorizontalLines(true);

        // Header styling
        JTableHeader header = tableObat.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(new Color(46, 204, 113));
        header.setForeground(Color.WHITE);
        header.setPreferredSize(new Dimension(header.getWidth(), 35));

        // Column widths
        tableObat.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableObat.getColumnModel().getColumn(1).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(2).setPreferredWidth(200);
        tableObat.getColumnModel().getColumn(3).setPreferredWidth(120);
        tableObat.getColumnModel().getColumn(4).setPreferredWidth(80);
        tableObat.getColumnModel().getColumn(5).setPreferredWidth(120);
        tableObat.getColumnModel().getColumn(6).setPreferredWidth(80);
        tableObat.getColumnModel().getColumn(7).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(8).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(9).setPreferredWidth(100);
        tableObat.getColumnModel().getColumn(10).setPreferredWidth(60);
        tableObat.getColumnModel().getColumn(11).setPreferredWidth(100);

        // Center align
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tableObat.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tableObat.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);
        tableObat.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        tableObat.getColumnModel().getColumn(10).setCellRenderer(centerRenderer);

        // Right align
        DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
        rightRenderer.setHorizontalAlignment(JLabel.RIGHT);
        tableObat.getColumnModel().getColumn(8).setCellRenderer(rightRenderer);
        tableObat.getColumnModel().getColumn(9).setCellRenderer(rightRenderer);

        // Status Stok renderer
        tableObat.getColumnModel().getColumn(11).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                setHorizontalAlignment(JLabel.CENTER);
                if (!isSelected) {
                    String status = value == null ? "" : value.toString();
                    if (status.equals("Stok Habis")) {
                        c.setBackground(new Color(231, 76, 60, 30));
                        setForeground(new Color(192, 57, 43));
                    } else if (status.equals("Stok Menipis")) {
                        c.setBackground(new Color(241, 196, 15, 30));
                        setForeground(new Color(243, 156, 18));
                    } else if (status.equals("Stok Cukup")) {
                        c.setBackground(new Color(46, 204, 113, 30));
                        setForeground(new Color(39, 174, 96));
                    } else {
                        c.setBackground(Color.WHITE);
                        setForeground(Color.BLACK);
                    }
                }
                return c;
            }
        });

        JScrollPane scrollPane = new JScrollPane(tableObat);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        tablePanel.add(scrollPane, BorderLayout.CENTER);

        // Panel tombol
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        buttonPanel.setOpaque(false);

        btnTambah = createStyledButton("➕ Tambah", new Color(46, 204, 113));
        btnEdit = createStyledButton("✏️ Edit", new Color(52, 152, 219));
        btnHapus = createStyledButton("🗑️ Hapus", new Color(231, 76, 60));
        btnRefresh = createStyledButton("🔄 Refresh", new Color(149, 165, 166));

        btnTambah.addActionListener(e -> tambahObat());
        btnEdit.addActionListener(e -> editObat());
        btnHapus.addActionListener(e -> hapusObat());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadData("");
        });

        buttonPanel.add(btnTambah);
        buttonPanel.add(btnEdit);
        buttonPanel.add(btnHapus);
        buttonPanel.add(btnRefresh);

        contentPanel.add(tablePanel, BorderLayout.CENTER);
        contentPanel.add(buttonPanel, BorderLayout.SOUTH);

        mainPanel.add(headerPanel, BorderLayout.NORTH);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        add(mainPanel);

        // Optional: tetap dukung Enter → tidak wajib karena live search sudah jalan
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));
    }

    private JButton createHeaderButton(String text, Color color) {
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
        button.setPreferredSize(new Dimension(80, 32));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return button;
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
        button.setPreferredSize(new Dimension(120, 38));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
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
                    String.format("Rp %,d", (int)rs.getDouble("harga_beli")),
                    String.format("Rp %,d", (int)rs.getDouble("harga_jual")),
                    rs.getInt("stok"),
                    rs.getString("status_stok")
                };
                tableModel.addRow(row);
            }
            rs.close();
            ps.close();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Pilih obat yang akan diedit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
            JOptionPane.showMessageDialog(this, "Pilih obat yang akan dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Obat berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadData("");
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }

    // =============== DIALOG TAMBAH OBAT ===============
    private static class DialogTambahObat extends JDialog {
        private JComboBox<String> cmbKategori, cmbJenis, cmbMerk, cmbBentuk;
        private JTextField txtUkuran, txtKodeObat, txtHargaBeli, txtHargaJual, txtStok, txtStokMin;
        private JDateChooser dateKadaluarsa;
        private JTextArea txtDeskripsi;
        private JButton btnSimpan, btnBatal, btnGenerateKode;

        public DialogTambahObat(JFrame parent) {
            super(parent, "Tambah Obat Baru", true);
            initComponents();
            loadKategori();
            setLocationRelativeTo(parent);
        }

        private void initComponents() {
            setSize(650, 750);
            setLayout(new BorderLayout());

            JPanel headerPanel = new JPanel() {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2d = (Graphics2D) g;
                    g2d.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
                    GradientPaint gp = new GradientPaint(0, 0, new Color(46, 204, 113), 
                                                         getWidth(), 0, new Color(39, 174, 96));
                    g2d.setPaint(gp);
                    g2d.fillRect(0, 0, getWidth(), getHeight());
                }
            };
            headerPanel.setPreferredSize(new Dimension(650, 60));
            headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 15));
            JLabel lblHeader = new JLabel("➕ Tambah Obat Baru");
            lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblHeader.setForeground(Color.WHITE);
            headerPanel.add(lblHeader);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.gridx = 0; gbc.gridy = 0;

            addFormField(formPanel, gbc, "Kategori Penyakit:");
            cmbKategori = createStyledComboBox();
            cmbKategori.addActionListener(e -> {
                if (cmbKategori.getSelectedIndex() > 0) {
                    loadJenis();
                } else {
                    resetCombosAfterKategori();
                }
            });
            gbc.gridx = 1; formPanel.add(cmbKategori, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Jenis Obat:");
            cmbJenis = createStyledComboBox();
            cmbJenis.addItem("-- Pilih Jenis --");
            cmbJenis.addActionListener(e -> {
                if (cmbJenis.getSelectedIndex() > 0) {
                    loadMerk();
                } else {
                    resetCombosAfterJenis();
                }
            });
            gbc.gridx = 1; formPanel.add(cmbJenis, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Merk Obat:");
            cmbMerk = createStyledComboBox();
            cmbMerk.addItem("-- Pilih Merk --");
            cmbMerk.addActionListener(e -> {
                if (cmbMerk.getSelectedIndex() > 0) {
                    loadBentuk();
                } else {
                    cmbBentuk.removeAllItems();
                    cmbBentuk.addItem("-- Pilih Bentuk --");
                }
            });
            gbc.gridx = 1; formPanel.add(cmbMerk, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Bentuk Obat:");
            cmbBentuk = createStyledComboBox();
            cmbBentuk.addItem("-- Pilih Bentuk --");
            gbc.gridx = 1; formPanel.add(cmbBentuk, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Ukuran:");
            JPanel ukuranPanel = new JPanel(new BorderLayout(5, 0));
            ukuranPanel.setBackground(Color.WHITE);
            txtUkuran = createStyledTextField();
            btnGenerateKode = new JButton("🔄 Generate Kode");
            btnGenerateKode.setFont(new Font("Segoe UI", Font.BOLD, 11));
            btnGenerateKode.setBackground(new Color(52, 152, 219));
            btnGenerateKode.setForeground(Color.WHITE);
            btnGenerateKode.setFocusPainted(false);
            btnGenerateKode.setBorderPainted(false);
            btnGenerateKode.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnGenerateKode.setPreferredSize(new Dimension(140, 32));
            btnGenerateKode.addActionListener(e -> generateKodeObat());
            ukuranPanel.add(txtUkuran, BorderLayout.CENTER);
            ukuranPanel.add(btnGenerateKode, BorderLayout.EAST);
            gbc.gridx = 1; formPanel.add(ukuranPanel, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Kode Obat:");
            txtKodeObat = createStyledTextField();
            txtKodeObat.setEditable(false);
            txtKodeObat.setBackground(new Color(245, 245, 245));
            gbc.gridx = 1; formPanel.add(txtKodeObat, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Harga Beli:");
            txtHargaBeli = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtHargaBeli, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Harga Jual:");
            txtHargaJual = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtHargaJual, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Stok:");
            txtStok = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtStok, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Stok Minimum:");
            txtStokMin = createStyledTextField();
            txtStokMin.setText("10");
            gbc.gridx = 1; formPanel.add(txtStokMin, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Tanggal Kadaluarsa:");
            dateKadaluarsa = new JDateChooser();
            dateKadaluarsa.setDateFormatString("yyyy-MM-dd");
            dateKadaluarsa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            dateKadaluarsa.setPreferredSize(new Dimension(300, 32));
            gbc.gridx = 1; formPanel.add(dateKadaluarsa, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Deskripsi:");
            txtDeskripsi = new JTextArea(3, 20);
            txtDeskripsi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            txtDeskripsi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            gbc.gridx = 1;
            formPanel.add(new JScrollPane(txtDeskripsi), gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
            buttonPanel.setBackground(Color.WHITE);
            btnSimpan = createDialogButton("💾 Simpan", new Color(46, 204, 113));
            btnSimpan.addActionListener(e -> simpan());
            btnBatal = createDialogButton("✖️ Batal", new Color(149, 165, 166));
            btnBatal.addActionListener(e -> dispose());
            buttonPanel.add(btnSimpan);
            buttonPanel.add(btnBatal);

            add(headerPanel, BorderLayout.NORTH);
            add(new JScrollPane(formPanel), BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void resetCombosAfterKategori() {
            cmbJenis.removeAllItems();
            cmbJenis.addItem("-- Pilih Jenis --");
            resetCombosAfterJenis();
        }

        private void resetCombosAfterJenis() {
            cmbMerk.removeAllItems();
            cmbMerk.addItem("-- Pilih Merk --");
            cmbBentuk.removeAllItems();
            cmbBentuk.addItem("-- Pilih Bentuk --");
        }

        private JTextField createStyledTextField() {
            JTextField textField = new JTextField();
            textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            textField.setPreferredSize(new Dimension(300, 32));
            textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            return textField;
        }

        private JComboBox<String> createStyledComboBox() {
            JComboBox<String> comboBox = new JComboBox<>();
            comboBox.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            comboBox.setPreferredSize(new Dimension(300, 32));
            comboBox.setBackground(Color.WHITE);
            return comboBox;
        }

        private JButton createDialogButton(String text, Color color) {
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
            button.setFont(new Font("Segoe UI", Font.BOLD, 13));
            button.setForeground(Color.WHITE);
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(130, 40));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }

        private void addFormField(JPanel panel, GridBagConstraints gbc, String label) {
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
            panel.add(lbl, gbc);
        }

        private void loadKategori() {
            cmbKategori.removeAllItems();
            cmbKategori.addItem("-- Pilih Kategori --");
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "SELECT * FROM kategori_penyakit ORDER BY nama_kategori";
                Statement st = conn.createStatement();
                ResultSet rs = st.executeQuery(sql);
                while (rs.next()) {
                    cmbKategori.addItem(rs.getInt("kategori_id") + " - " + rs.getString("nama_kategori"));
                }
                rs.close(); st.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }

        private void loadJenis() {
            resetCombosAfterJenis();
            if (cmbKategori.getSelectedIndex() == 0) return;
            String selected = cmbKategori.getSelectedItem().toString();
            int kategoriId = Integer.parseInt(selected.split(" - ")[0]);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "SELECT * FROM jenis_obat WHERE kategori_id = ? ORDER BY nama_jenis";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, kategoriId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    cmbJenis.addItem(rs.getInt("jenis_id") + " - " + rs.getString("nama_jenis"));
                }
                rs.close(); ps.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }

        private void loadMerk() {
            cmbMerk.removeAllItems();
            cmbMerk.addItem("-- Pilih Merk --");
            cmbBentuk.removeAllItems();
            cmbBentuk.addItem("-- Pilih Bentuk --");
            if (cmbJenis.getSelectedIndex() == 0) return;
            String selected = cmbJenis.getSelectedItem().toString();
            int jenisId = Integer.parseInt(selected.split(" - ")[0]);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "SELECT * FROM merk_obat WHERE jenis_id = ? ORDER BY nama_merk";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, jenisId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    cmbMerk.addItem(rs.getInt("merk_id") + " - " + rs.getString("nama_merk"));
                }
                rs.close(); ps.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }

        private void loadBentuk() {
            cmbBentuk.removeAllItems();
            cmbBentuk.addItem("-- Pilih Bentuk --");
            if (cmbMerk.getSelectedIndex() == 0) return;
            String selected = cmbMerk.getSelectedItem().toString();
            int merkId = Integer.parseInt(selected.split(" - ")[0]);
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "SELECT * FROM bentuk_obat WHERE merk_id = ? ORDER BY nama_bentuk";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setInt(1, merkId);
                ResultSet rs = ps.executeQuery();
                while (rs.next()) {
                    cmbBentuk.addItem(rs.getInt("bentuk_id") + " - " + rs.getString("nama_bentuk"));
                }
                rs.close(); ps.close();
            } catch (SQLException e) { e.printStackTrace(); }
        }

        private void generateKodeObat() {
            if (cmbMerk.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Pilih merk obat terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            if (cmbBentuk.getSelectedIndex() == 0) {
                JOptionPane.showMessageDialog(this, "Pilih bentuk obat terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                return;
            }
            String ukuran = txtUkuran.getText().trim();
            if (ukuran.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Masukkan ukuran obat terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                txtUkuran.requestFocus();
                return;
            }
            try {
                String selectedMerk = cmbMerk.getSelectedItem().toString();
                String merkNama = selectedMerk.split(" - ")[1];
                String selectedBentuk = cmbBentuk.getSelectedItem().toString();
                String bentukNama = selectedBentuk.split(" - ")[1];

                String merkCode = merkNama.substring(0, Math.min(3, merkNama.length())).toUpperCase();
                String bentukCode = bentukNama.substring(0, Math.min(3, bentukNama.length())).toUpperCase();
                String ukuranCode = ukuran.replaceAll("[^a-zA-Z0-9]", "").toUpperCase();
                if (ukuranCode.length() > 10) ukuranCode = ukuranCode.substring(0, 10);

                String kodeObat = merkCode + "-" + bentukCode + "-" + ukuranCode;

                Connection conn = DatabaseConnection.getConnection();
                String sqlCheck = "SELECT COUNT(*) as count FROM obat WHERE kode_obat = ?";
                PreparedStatement psCheck = conn.prepareStatement(sqlCheck);
                psCheck.setString(1, kodeObat);
                ResultSet rs = psCheck.executeQuery();
                if (rs.next() && rs.getInt("count") > 0) {
                    int counter = 1;
                    String newKode = kodeObat;
                    do {
                        newKode = kodeObat + counter;
                        psCheck.setString(1, newKode);
                        rs = psCheck.executeQuery();
                        rs.next();
                        counter++;
                    } while (rs.getInt("count") > 0);
                    kodeObat = newKode;
                }
                rs.close(); psCheck.close();
                txtKodeObat.setText(kodeObat);
                JOptionPane.showMessageDialog(this, "Kode obat berhasil di-generate: " + kodeObat, "Sukses", JOptionPane.INFORMATION_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }

        private void simpan() {
            try {
                if (cmbKategori.getSelectedIndex() == 0) {
                    JOptionPane.showMessageDialog(this, "Pilih kategori penyakit!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (cmbJenis.getSelectedIndex() == 0) {
                    JOptionPane.showMessageDialog(this, "Pilih jenis obat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (cmbMerk.getSelectedIndex() == 0) {
                    JOptionPane.showMessageDialog(this, "Pilih merk obat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (cmbBentuk.getSelectedIndex() == 0) {
                    JOptionPane.showMessageDialog(this, "Pilih bentuk obat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                String selectedBentuk = cmbBentuk.getSelectedItem().toString();
                int bentukId = Integer.parseInt(selectedBentuk.split(" - ")[0]);
                String ukuran = txtUkuran.getText().trim();
                String kodeObat = txtKodeObat.getText().trim();
                if (ukuran.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Masukkan ukuran obat!", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (kodeObat.isEmpty()) {
                    JOptionPane.showMessageDialog(this, "Kode obat belum di-generate! Klik tombol 'Generate Kode'", "Peringatan", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                double hargaBeli = Double.parseDouble(txtHargaBeli.getText());
                double hargaJual = Double.parseDouble(txtHargaJual.getText());
                int stok = Integer.parseInt(txtStok.getText());
                int stokMin = Integer.parseInt(txtStokMin.getText());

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
                JOptionPane.showMessageDialog(this, "Obat berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Format angka tidak valid!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                if (e.getMessage().contains("Duplicate entry")) {
                    JOptionPane.showMessageDialog(this, "Kode obat sudah digunakan! Silakan generate ulang.", "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                }
                e.printStackTrace();
            }
        }
    }

    // =============== DIALOG EDIT OBAT ===============
    private static class DialogEditObat extends JDialog {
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
            setSize(600, 650);
            setLayout(new BorderLayout());

            JPanel headerPanel = new JPanel() {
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
            headerPanel.setPreferredSize(new Dimension(600, 60));
            headerPanel.setLayout(new FlowLayout(FlowLayout.LEFT, 20, 15));
            JLabel lblHeader = new JLabel("✏️ Edit Data Obat");
            lblHeader.setFont(new Font("Segoe UI", Font.BOLD, 20));
            lblHeader.setForeground(Color.WHITE);
            headerPanel.add(lblHeader);

            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBackground(Color.WHITE);
            formPanel.setBorder(BorderFactory.createEmptyBorder(25, 30, 25, 30));
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.gridx = 0; gbc.gridy = 0;

            addFormField(formPanel, gbc, "Nama Obat:");
            lblNamaObat = new JLabel();
            lblNamaObat.setFont(new Font("Segoe UI", Font.BOLD, 13));
            lblNamaObat.setForeground(new Color(52, 152, 219));
            gbc.gridx = 1; formPanel.add(lblNamaObat, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Ukuran:");
            txtUkuran = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtUkuran, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Kode Obat:");
            txtKodeObat = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtKodeObat, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Harga Beli:");
            txtHargaBeli = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtHargaBeli, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Harga Jual:");
            txtHargaJual = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtHargaJual, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Stok:");
            txtStok = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtStok, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Stok Minimum:");
            txtStokMin = createStyledTextField();
            gbc.gridx = 1; formPanel.add(txtStokMin, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Tanggal Kadaluarsa:");
            dateKadaluarsa = new JDateChooser();
            dateKadaluarsa.setDateFormatString("yyyy-MM-dd");
            dateKadaluarsa.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            dateKadaluarsa.setPreferredSize(new Dimension(300, 32));
            gbc.gridx = 1; formPanel.add(dateKadaluarsa, gbc);
            gbc.gridx = 0; gbc.gridy++;

            addFormField(formPanel, gbc, "Deskripsi:");
            txtDeskripsi = new JTextArea(3, 20);
            txtDeskripsi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            txtDeskripsi.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            gbc.gridx = 1;
            formPanel.add(new JScrollPane(txtDeskripsi), gbc);

            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
            buttonPanel.setBackground(Color.WHITE);
            btnSimpan = createDialogButton("💾 Simpan", new Color(52, 152, 219));
            btnSimpan.addActionListener(e -> simpan());
            btnBatal = createDialogButton("✖️ Batal", new Color(149, 165, 166));
            btnBatal.addActionListener(e -> dispose());
            buttonPanel.add(btnSimpan);
            buttonPanel.add(btnBatal);

            add(headerPanel, BorderLayout.NORTH);
            add(formPanel, BorderLayout.CENTER);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private JTextField createStyledTextField() {
            JTextField textField = new JTextField();
            textField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
            textField.setPreferredSize(new Dimension(300, 32));
            textField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(5, 10, 5, 10)
            ));
            return textField;
        }

        private JButton createDialogButton(String text, Color color) {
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
            button.setFont(new Font("Segoe UI", Font.BOLD, 13));
            button.setForeground(Color.WHITE);
            button.setContentAreaFilled(false);
            button.setFocusPainted(false);
            button.setBorderPainted(false);
            button.setPreferredSize(new Dimension(130, 40));
            button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            return button;
        }

        private void addFormField(JPanel panel, GridBagConstraints gbc, String label) {
            JLabel lbl = new JLabel(label);
            lbl.setFont(new Font("Segoe UI", Font.BOLD, 13));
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
                rs.close(); ps.close();
            } catch (SQLException e) { e.printStackTrace(); }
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
                    JOptionPane.showMessageDialog(this, "Ukuran dan Kode Obat harus diisi!", "Peringatan", JOptionPane.WARNING_MESSAGE);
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
                JOptionPane.showMessageDialog(this, "Obat berhasil diupdate!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                dispose();
            } catch (NumberFormatException e) {
                JOptionPane.showMessageDialog(this, "Format angka tidak valid!", "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                e.printStackTrace();
            }
        }
    }
}