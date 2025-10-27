package config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:8889/db_apotek";
    private static final String USER = "root";
    private static final String PASSWORD = "root"; // sesuaikan dengan password MySQL Anda
    
    private static Connection connection = null;
    
    public static Connection getConnection() {
        if (connection == null) {
            try {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Koneksi database berhasil!");
            } catch (ClassNotFoundException e) {
                System.err.println("Driver MySQL tidak ditemukan!");
                JOptionPane.showMessageDialog(null, "Driver MySQL tidak ditemukan!\n" + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            } catch (SQLException e) {
                System.err.println("Koneksi database gagal!");
                JOptionPane.showMessageDialog(null, "Koneksi database gagal!\n" + e.getMessage(), 
                    "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
        return connection;
    }
    
    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
                connection = null;
                System.out.println("Koneksi database ditutup");
            } catch (SQLException e) {
                System.err.println("Gagal menutup koneksi: " + e.getMessage());
            }
        }
    }
    
    public static boolean testConnection() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }
}