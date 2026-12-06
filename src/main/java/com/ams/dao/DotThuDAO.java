package com.ams.dao;

import com.ams.config.DatabaseConfig;
import com.ams.model.DotThu;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DotThuDAO {
    public List<DotThu> findAll() throws SQLException {
        List<DotThu> result = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement p = c.prepareStatement("SELECT * FROM dot_thu ORDER BY nam_thu DESC, ma_dot_thu");
             ResultSet r = p.executeQuery()) {
            while (r.next()) {
                DotThu d = new DotThu();
                d.setMaDotThu(r.getString("ma_dot_thu")); d.setTenDot(r.getString("ten_dot"));
                d.setNamThu(r.getInt("nam_thu"));
                d.setNgayBatDau(r.getDate("ngay_bat_dau").toLocalDate());
                d.setHanNop(r.getDate("han_nop").toLocalDate()); result.add(d);
            }
        }
        return result;
    }

    public void save(DotThu d, boolean create) throws SQLException {
        ThuPhiValidation.requireAccountant();
        String id = ThuPhiValidation.text(d.getMaDotThu(), 20, "Mã đợt thu");
        String name = ThuPhiValidation.text(d.getTenDot(), 150, "Tên đợt thu");
        if (d.getNamThu() < 1900 || d.getNamThu() > 9999)
            throw new IllegalArgumentException("Năm thu phải từ 1900 đến 9999.");
        if (d.getNgayBatDau() == null || d.getHanNop() == null || d.getHanNop().isBefore(d.getNgayBatDau()))
            throw new IllegalArgumentException("Hạn nộp phải từ ngày bắt đầu trở đi.");
        String sql = create
                ? "INSERT INTO dot_thu(ten_dot,nam_thu,ngay_bat_dau,han_nop,ma_dot_thu) VALUES (?,?,?,?,?)"
                : "UPDATE dot_thu SET ten_dot=?,nam_thu=?,ngay_bat_dau=?,han_nop=? WHERE ma_dot_thu=?";
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, name); p.setInt(2, d.getNamThu());
            p.setDate(3, Date.valueOf(d.getNgayBatDau())); p.setDate(4, Date.valueOf(d.getHanNop())); p.setString(5, id);
            if (p.executeUpdate() != 1) throw new IllegalArgumentException("Đợt thu không còn tồn tại.");
        }
    }
}
