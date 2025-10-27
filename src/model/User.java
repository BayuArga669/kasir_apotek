package model;

public class User {
    private int userId;
    private String username;
    private String password;
    private String namaLengkap;
    private String role;
    private String status;
    
    // Constructor
    public User() {}
    
    public User(int userId, String username, String namaLengkap, String role, String status) {
        this.userId = userId;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.status = status;
    }
    
    // Getters and Setters
    public int getUserId() {
        return userId;
    }
    
    public void setUserId(int userId) {
        this.userId = userId;
    }
    
    public String getUsername() {
        return username;
    }
    
    public void setUsername(String username) {
        this.username = username;
    }
    
    public String getPassword() {
        return password;
    }
    
    public void setPassword(String password) {
        this.password = password;
    }
    
    public String getNamaLengkap() {
        return namaLengkap;
    }
    
    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }
    
    public String getRole() {
        return role;
    }
    
    public void setRole(String role) {
        this.role = role;
    }
    
    public String getStatus() {
        return status;
    }
    
    public void setStatus(String status) {
        this.status = status;
    }
    
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(this.role);
    }
    
    public boolean isKasir() {
        return "kasir".equalsIgnoreCase(this.role);
    }
}