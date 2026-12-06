package com.ams.dao;

import com.ams.config.SessionManager;

final class ThuPhiValidation {
    private ThuPhiValidation() {}

    static void requireAccountant() {
        if (!SessionManager.isKeToan()) throw new SecurityException("Chỉ kế toán được quản lý thu phí.");
    }

    static String text(String value, int max, String field) {
        if (value == null || value.isBlank() || value.strip().length() > max)
            throw new IllegalArgumentException(field + " phải có từ 1 đến " + max + " ký tự.");
        return value.strip();
    }

    static void money(long value) {
        if (value < 0 || value > 999_999_999_999_999L)
            throw new IllegalArgumentException("Số tiền phải từ 0 đến 999.999.999.999.999 VNĐ.");
    }
}
