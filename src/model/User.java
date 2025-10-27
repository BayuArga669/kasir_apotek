package model;

public class User {
    private int userId;
    private String username;
    private String namaLengkap;
    private String role;
    private String status;

    // Constructor
    public User() {
    }

    public User(int userId, String username, String namaLengkap, String role, String status) {
        this.userId = userId;
        this.username = username;
        this.namaLengkap = namaLengkap;
        this.role = role;
        this.status = status;
    }

    // Getters
    public int getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }

    // Setters
    public void setUserId(int userId) {
        this.userId = userId;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public void setNamaLengkap(String namaLengkap) {
        this.namaLengkap = namaLengkap;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    // Helper methods
    public boolean isAdmin() {
        return "admin".equalsIgnoreCase(this.role);
    }

    public boolean isKasir() {
        return "kasir".equalsIgnoreCase(this.role);
    }

    public boolean isAktif() {
        return "aktif".equalsIgnoreCase(this.status);
    }

    @Override
    public String toString() {
        return "User{" +
                "userId=" + userId +
                ", username='" + username + '\'' +
                ", namaLengkap='" + namaLengkap + '\'' +
                ", role='" + role + '\'' +
                ", status='" + status + '\'' +
                '}';
    }
}