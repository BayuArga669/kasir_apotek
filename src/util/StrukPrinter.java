package util;

import config.DatabaseConnection;
import java.awt.*;
import java.awt.print.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import javax.swing.JOptionPane;

public class StrukPrinter implements Printable {
    private int transaksiId;
    private String nomorTransaksi;
    private String kasir;
    private String tanggal;
    private String customer;
    private String[][] items;
    private double subtotal;
    private double diskon;
    private double pajak;
    private double total;
    private double bayar;
    private double kembalian;
    
    public StrukPrinter(int transaksiId) {
        this.transaksiId = transaksiId;
        loadData();
    }
    
    private void loadData() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            
            // Load data transaksi
            String sqlTrx = "SELECT t.*, u.nama_lengkap FROM transaksi t " +
                           "JOIN users u ON t.user_id = u.user_id WHERE t.transaksi_id = ?";
            PreparedStatement psTrx = conn.prepareStatement(sqlTrx);
            psTrx.setInt(1, transaksiId);
            ResultSet rsTrx = psTrx.executeQuery();
            
            if (rsTrx.next()) {
                nomorTransaksi = rsTrx.getString("nomor_transaksi");
                kasir = rsTrx.getString("nama_lengkap");
                SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm:ss");
                tanggal = sdf.format(rsTrx.getTimestamp("tanggal_transaksi"));
                customer = rsTrx.getString("nama_customer");
                if (customer == null || customer.isEmpty()) customer = "Umum";
                subtotal = rsTrx.getDouble("subtotal");
                diskon = rsTrx.getDouble("diskon");
                pajak = rsTrx.getDouble("pajak");
                total = rsTrx.getDouble("total_bayar");
                bayar = rsTrx.getDouble("uang_bayar");
                kembalian = rsTrx.getDouble("kembalian");
            }
            rsTrx.close();
            psTrx.close();
            
            // Load detail items
            String sqlDetail = "SELECT * FROM detail_transaksi WHERE transaksi_id = ?";
            PreparedStatement psDetail = conn.prepareStatement(sqlDetail, 
                ResultSet.TYPE_SCROLL_INSENSITIVE, ResultSet.CONCUR_READ_ONLY);
            psDetail.setInt(1, transaksiId);
            ResultSet rsDetail = psDetail.executeQuery();
            
            // Count rows
            rsDetail.last();
            int rowCount = rsDetail.getRow();
            rsDetail.beforeFirst();
            
            items = new String[rowCount][4];
            int i = 0;
            while (rsDetail.next()) {
                items[i][0] = rsDetail.getString("nama_obat");
                items[i][1] = String.valueOf(rsDetail.getInt("jumlah"));
                items[i][2] = String.format("%.0f", rsDetail.getDouble("harga_satuan"));
                items[i][3] = String.format("%.0f", rsDetail.getDouble("subtotal"));
                i++;
            }
            rsDetail.close();
            psDetail.close();
            
        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(null, "Error loading data: " + e.getMessage());
        }
    }
    
    @Override
    public int print(Graphics g, PageFormat pf, int page) throws PrinterException {
        if (page > 0) {
            return NO_SUCH_PAGE;
        }
        
        Graphics2D g2d = (Graphics2D) g;
        g2d.translate(pf.getImageableX(), pf.getImageableY());
        
        // Set font
        Font fontTitle = new Font("Monospaced", Font.BOLD, 12);
        Font fontNormal = new Font("Monospaced", Font.PLAIN, 9);
        Font fontBold = new Font("Monospaced", Font.BOLD, 9);
        Font fontSmall = new Font("Monospaced", Font.PLAIN, 8);
        
        int y = 20;
        int lineHeight = 12;
        int pageWidth = (int) pf.getImageableWidth();
        
        // Header
        g2d.setFont(fontTitle);
        centerString(g2d, "APOTEK SEHAT", pageWidth, y);
        y += lineHeight;
        
        g2d.setFont(fontSmall);
        centerString(g2d, "Jl. Kesehatan No. 123", pageWidth, y);
        y += lineHeight;
        centerString(g2d, "Telp: (021) 12345678", pageWidth, y);
        y += lineHeight;
        
        // Garis
        drawLine(g2d, pageWidth, y);
        y += lineHeight;
        
        // Info transaksi
        g2d.setFont(fontNormal);
        g2d.drawString("No. Transaksi: " + nomorTransaksi, 5, y);
        y += lineHeight;
        g2d.drawString("Tanggal: " + tanggal, 5, y);
        y += lineHeight;
        g2d.drawString("Kasir: " + kasir, 5, y);
        y += lineHeight;
        g2d.drawString("Customer: " + customer, 5, y);
        y += lineHeight;
        
        // Garis
        drawLine(g2d, pageWidth, y);
        y += lineHeight;
        
        // Header items
        g2d.setFont(fontBold);
        g2d.drawString("Item", 5, y);
        g2d.drawString("Qty", pageWidth - 80, y);
        g2d.drawString("Harga", pageWidth - 55, y);
        g2d.drawString("Total", pageWidth - 20, y);
        y += lineHeight;
        
        g2d.setFont(fontNormal);
        drawDashedLine(g2d, pageWidth, y);
        y += lineHeight;
        
        // Items
        for (String[] item : items) {
            // Nama obat (potong jika terlalu panjang)
            String namaObat = item[0];
            if (namaObat.length() > 25) {
                namaObat = namaObat.substring(0, 22) + "...";
            }
            
            // Split nama obat jika terlalu panjang
            if (namaObat.length() > 25) {
                String[] words = splitString(namaObat, 25);
                for (String word : words) {
                    g2d.drawString(word, 5, y);
                    y += lineHeight;
                }
            } else {
                g2d.drawString(namaObat, 5, y);
                y += lineHeight;
            }
            
            // Qty, Harga, Total
            g2d.drawString(item[1], pageWidth - 80, y - lineHeight);
            g2d.drawString(item[2], pageWidth - 55, y - lineHeight);
            g2d.drawString(item[3], pageWidth - 20, y - lineHeight);
        }
        
        // Garis
        drawLine(g2d, pageWidth, y);
        y += lineHeight;
        
        // Summary
        g2d.setFont(fontBold);
        g2d.drawString("Subtotal:", pageWidth - 80, y);
        g2d.drawString(String.format("%.0f", subtotal), pageWidth - 20, y);
        y += lineHeight;
        
        if (diskon > 0) {
            g2d.drawString("Diskon:", pageWidth - 80, y);
            g2d.drawString(String.format("%.0f", diskon), pageWidth - 20, y);
            y += lineHeight;
        }
        
        if (pajak > 0) {
            g2d.drawString("Pajak:", pageWidth - 80, y);
            g2d.drawString(String.format("%.0f", pajak), pageWidth - 20, y);
            y += lineHeight;
        }
        
        g2d.setFont(fontTitle);
        g2d.drawString("TOTAL:", pageWidth - 80, y);
        g2d.drawString(String.format("%.0f", total), pageWidth - 20, y);
        y += lineHeight + 5;
        
        g2d.setFont(fontBold);
        g2d.drawString("Bayar:", pageWidth - 80, y);
        g2d.drawString(String.format("%.0f", bayar), pageWidth - 20, y);
        y += lineHeight;
        
        g2d.drawString("Kembalian:", pageWidth - 80, y);
        g2d.drawString(String.format("%.0f", kembalian), pageWidth - 20, y);
        y += lineHeight + 5;
        
        // Garis
        g2d.setFont(fontNormal);
        drawLine(g2d, pageWidth, y);
        y += lineHeight + 5;
        
        // Footer
        g2d.setFont(fontSmall);
        centerString(g2d, "Terima kasih atas kunjungan Anda", pageWidth, y);
        y += lineHeight;
        centerString(g2d, "Semoga lekas sembuh!", pageWidth, y);
        y += lineHeight;
        centerString(g2d, "** Barang yang sudah dibeli tidak dapat ditukar **", pageWidth, y);
        
        return PAGE_EXISTS;
    }
    
    // Helper methods untuk printing
    private void centerString(Graphics2D g2d, String text, int width, int y) {
        FontMetrics fm = g2d.getFontMetrics();
        int x = (width - fm.stringWidth(text)) / 2;
        g2d.drawString(text, x, y);
    }
    
    private void drawLine(Graphics2D g2d, int width, int y) {
        g2d.drawLine(5, y, width - 5, y);
    }
    
    private void drawDashedLine(Graphics2D g2d, int width, int y) {
        Stroke dashed = new BasicStroke(1, BasicStroke.CAP_BUTT, BasicStroke.JOIN_BEVEL, 
            0, new float[]{3}, 0);
        g2d.setStroke(dashed);
        g2d.drawLine(5, y, width - 5, y);
        g2d.setStroke(new BasicStroke()); // Reset to solid line
    }
    
    private String[] splitString(String text, int maxLength) {
        if (text.length() <= maxLength) {
            return new String[]{text};
        }
        
        String[] words = text.split(" ");
        java.util.List<String> lines = new java.util.ArrayList<>();
        StringBuilder currentLine = new StringBuilder();
        
        for (String word : words) {
            if (currentLine.length() + word.length() + 1 <= maxLength) {
                if (currentLine.length() > 0) {
                    currentLine.append(" ");
                }
                currentLine.append(word);
            } else {
                if (currentLine.length() > 0) {
                    lines.add(currentLine.toString());
                    currentLine = new StringBuilder(word);
                } else {
                    // Word is longer than maxLength, split the word
                    lines.add(word.substring(0, maxLength));
                    currentLine = new StringBuilder(word.substring(maxLength));
                }
            }
        }
        
        if (currentLine.length() > 0) {
            lines.add(currentLine.toString());
        }
        
        return lines.toArray(new String[0]);
    }
    
    // Method untuk preview di terminal
    public void previewStrukTerminal() {
        System.out.println("\n" + "=".repeat(50));
        System.out.println("           PREVIEW STRUK TRANSAKSI");
        System.out.println("=".repeat(50));
        
        // Header
        System.out.println("           APOTEK SEHAT");
        System.out.println("       Jl. Kesehatan No. 123");
        System.out.println("        Telp: (021) 12345678");
        System.out.println("-".repeat(50));
        
        // Info transaksi
        System.out.println("No. Transaksi : " + nomorTransaksi);
        System.out.println("Tanggal       : " + tanggal);
        System.out.println("Kasir         : " + kasir);
        System.out.println("Customer      : " + customer);
        System.out.println("-".repeat(50));
        
        // Header items
        System.out.printf("%-25s %3s %8s %8s%n", "ITEM", "QTY", "HARGA", "TOTAL");
        System.out.println("-".repeat(50));
        
        // Items
        for (String[] item : items) {
            String namaObat = item[0];
            if (namaObat.length() > 23) {
                namaObat = namaObat.substring(0, 20) + "...";
            }
            
            System.out.printf("%-25s %3s %8s %8s%n", 
                namaObat, 
                item[1], 
                formatCurrency(Double.parseDouble(item[2])), 
                formatCurrency(Double.parseDouble(item[3])));
        }
        
        System.out.println("-".repeat(50));
        
        // Summary
        System.out.printf("%-33s %12s%n", "Subtotal:", formatCurrency(subtotal));
        if (diskon > 0) {
            System.out.printf("%-33s %12s%n", "Diskon:", formatCurrency(diskon));
        }
        if (pajak > 0) {
            System.out.printf("%-33s %12s%n", "Pajak:", formatCurrency(pajak));
        }
        System.out.printf("%-33s %12s%n", "TOTAL:", formatCurrency(total));
        System.out.printf("%-33s %12s%n", "BAYAR:", formatCurrency(bayar));
        System.out.printf("%-33s %12s%n", "KEMBALIAN:", formatCurrency(kembalian));
        
        System.out.println("=".repeat(50));
        System.out.println("     Terima kasih atas kunjungan Anda");
        System.out.println("          Semoga lekas sembuh!");
        System.out.println("=".repeat(50));
        
        // Tampilkan juga di JOptionPane untuk konfirmasi
        JOptionPane.showMessageDialog(null, 
            "Preview struk telah ditampilkan di terminal/console!\n" +
            "Lihat output di window terminal/console Anda.",
            "Preview Struk", 
            JOptionPane.INFORMATION_MESSAGE);
    }
    
    // Helper method untuk format currency di terminal
    private String formatCurrency(double amount) {
        return String.format("Rp %,.0f", amount);
    }
    
    public void printStruk() {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        Paper paper = new Paper();
        
        // Set ukuran kertas struk (58mm width - standard thermal printer)
        double width = 58 * 72.0 / 25.4; // 58mm to points (72 points = 1 inch)
        double height = 297 * 72.0 / 25.4; // A4 height in points
        paper.setSize(width, height);
        paper.setImageableArea(5, 5, width - 10, height - 10);
        
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);
        
        job.setPrintable(this, pf);
        
        try {
            if (job.printDialog()) {
                job.print();
                JOptionPane.showMessageDialog(null, "Struk berhasil dicetak!");
            }
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(null, "Error printing: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    // Method untuk print langsung tanpa dialog
    public void printStrukDirect() {
        PrinterJob job = PrinterJob.getPrinterJob();
        PageFormat pf = job.defaultPage();
        Paper paper = new Paper();
        
        // Set ukuran kertas struk
        double width = 58 * 72.0 / 25.4;
        double height = 297 * 72.0 / 25.4;
        paper.setSize(width, height);
        paper.setImageableArea(5, 5, width - 10, height - 10);
        
        pf.setPaper(paper);
        pf.setOrientation(PageFormat.PORTRAIT);
        
        job.setPrintable(this, pf);
        
        try {
            job.print();
        } catch (PrinterException e) {
            JOptionPane.showMessageDialog(null, "Error printing: " + e.getMessage());
            e.printStackTrace();
        }
    }
}