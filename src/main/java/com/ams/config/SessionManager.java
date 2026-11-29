package com.ams.config;

import com.ams.model.TaiKhoan;

public class SessionManager {
    private static TaiKhoan currentUser;

    public static void setCurrentUser(TaiKhoan user) {
        currentUser = user;
    }

    public static TaiKhoan getCurrentUser() {
        return currentUser;
    }

    public static void clear() {
        currentUser = null;
    }

    public static boolean isToTruongOrPho() {
        if (currentUser == null) return false;
        String role = currentUser.getVaiTro();
        return "TO_TRUONG".equals(role) || "TO_PHO".equals(role);
    }

    public static boolean isKeToan() {
        return currentUser != null && "KE_TOAN".equals(currentUser.getVaiTro());
    }
}