package com.ams.dao;

import com.ams.config.DatabaseConfig;
import com.ams.model.KhoanThu;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class KhoanThuDAO {
    public List<KhoanThu> findAll() throws SQLException {
        List<KhoanThu> result = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT * FROM khoan_thu ORDER BY ma_khoan_thu");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                KhoanThu k = new KhoanThu();
                k.setMaKhoanThu(r.getString("ma_khoan_thu"));
                k.setTenKhoanThu(r.getString("ten_khoan_thu"));
                k.setLoai(r.getString("loai"));
                k.setDonGia(r.getLong("don_gia"));
                k.setDonVi(r.getString("don_vi"));
                result.add(k);
            }
        }
        return result;
    }

    public void save(KhoanThu k, boolean create) throws SQLException {
        ThuPhiValidation.requireAccountant();
        String id = ThuPhiValidation.text(k.getMaKhoanThu(), 20, "Mã khoản thu");
        String name = ThuPhiValidation.text(k.getTenKhoanThu(), 150, "Tên khoản thu");
        if (!"BAT_BUOC".equals(k.getLoai()) && !"DONG_GOP".equals(k.getLoai()))
            throw new IllegalArgumentException("Loại khoản thu không hợp lệ.");
        ThuPhiValidation.money(k.getDonGia());
        if (k.getDonVi() != null && k.getDonVi().length() > 50)
            throw new IllegalArgumentException("Đơn vị tối đa 50 ký tự.");
        String sql = create
                ? "INSERT INTO khoan_thu(ten_khoan_thu,loai,don_gia,don_vi,ma_khoan_thu) VALUES (?,?,?,?,?)"
                : "UPDATE khoan_thu SET ten_khoan_thu=?,loai=?,don_gia=?,don_vi=? WHERE ma_khoan_thu=?";
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                // Prevent changing accounting semantics after a fee has been used.
                if (!create) {
                    try (PreparedStatement p = c.prepareStatement("SELECT loai FROM khoan_thu WHERE ma_khoan_thu=? FOR UPDATE")) {
                        p.setString(1, id);
                        try (ResultSet r = p.executeQuery()) {
                            if (!r.next()) throw new IllegalArgumentException("Khoản thu không còn tồn tại.");
                            if (!k.getLoai().equals(r.getString(1))) {
                                try (PreparedStatement used = c.prepareStatement("SELECT 1 FROM chi_tiet_thu WHERE ma_khoan_thu=? LIMIT 1")) {
                                    used.setString(1, id);
                                    try (ResultSet rows = used.executeQuery()) {
                                        if (rows.next()) throw new IllegalArgumentException("Không đổi loại khoản thu đã phát sinh dữ liệu.");
                                    }
                                }
                            }
                        }
                    }
                }
                try (PreparedStatement p = c.prepareStatement(sql)) {
                    p.setString(1, name); p.setString(2, k.getLoai()); p.setLong(3, k.getDonGia());
                    p.setString(4, k.getDonVi()); p.setString(5, id);
                    p.executeUpdate();
                }
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
}
