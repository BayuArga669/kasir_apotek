package util;

import model.User;

public class SessionManager {
    private static User currentUser = null;
    
    public static void setCurrentUser(User user) {
        currentUser = user;
    }
    
    public static User getCurrentUser() {
        return currentUser;
    }
    
    public static boolean isLoggedIn() {
        return currentUser != null;
    }
    
    public static boolean isAdmin() {
        return currentUser != null && currentUser.isAdmin();
    }
    
    public static boolean isKasir() {
        return currentUser != null && currentUser.isKasir();
    }
    
    public static void logout() {
        currentUser = null;
    }
    
    public static String getCurrentUsername() {
        return currentUser != null ? currentUser.getUsername() : "";
    }
    
    public static String getCurrentNamaLengkap() {
        return currentUser != null ? currentUser.getNamaLengkap() : "";
    }
    
    public static int getCurrentUserId() {
        return currentUser != null ? currentUser.getUserId() : 0;
    }
}