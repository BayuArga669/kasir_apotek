package util;

import model.User;

public class SessionManager {
    private static int currentUserId;
    private static String currentUsername;
    private static String currentNamaLengkap;
    private static String currentRole;
    private static int currentSessionId = 0; // Untuk tracking session kasir
    
    // Method untuk kompatibilitas dengan FormLogin yang menggunakan class User
    public static void setCurrentUser(User user) {
        currentUserId = user.getUserId();
        currentUsername = user.getUsername();
        currentNamaLengkap = user.getNamaLengkap();
        currentRole = user.getRole();
        currentSessionId = 0; // Reset session saat login
    }
    
    public static void login(int userId, String username, String namaLengkap, String role) {
        currentUserId = userId;
        currentUsername = username;
        currentNamaLengkap = namaLengkap;
        currentRole = role;
        currentSessionId = 0; // Reset session saat login
    }
    
    public static void logout() {
        currentUserId = 0;
        currentUsername = null;
        currentNamaLengkap = null;
        currentRole = null;
        currentSessionId = 0;
    }
    
    public static boolean isLoggedIn() {
        return currentUserId > 0;
    }
    
    public static int getCurrentUserId() {
        return currentUserId;
    }
    
    public static String getCurrentUsername() {
        return currentUsername;
    }
    
    public static String getCurrentNamaLengkap() {
        return currentNamaLengkap;
    }
    
    public static String getCurrentRole() {
        return currentRole;
    }
    
    public static boolean isAdmin() {
        return "ADMIN".equals(currentRole);
    }
    
    public static boolean isKasir() {
        return "KASIR".equals(currentRole);
    }
    
    // Method untuk session kasir
    public static void setCurrentSessionId(int sessionId) {
        currentSessionId = sessionId;
    }
    
    public static int getCurrentSessionId() {
        return currentSessionId;
    }
    
    public static boolean hasActiveSession() {
        return currentSessionId > 0;
    }
    
    public static void clearSessionId() {
        currentSessionId = 0;
    }
}