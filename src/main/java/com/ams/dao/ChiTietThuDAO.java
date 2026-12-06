package com.ams.dao;

import com.ams.config.DatabaseConfig;
import com.ams.config.SessionManager;
import com.ams.model.ChiTietThu;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ChiTietThuDAO {
    public List<ChiTietThu> findByDot(String dot, String search) throws SQLException {
        List<ChiTietThu> result = new ArrayList<>();
        String sql = """
            SELECT c.* FROM chi_tiet_thu c JOIN ho_khau h ON h.ma_ho=c.ma_ho
            LEFT JOIN nhan_khau n ON n.ma_nhan_khau=h.ma_chu_ho
            WHERE c.ma_dot=? AND (strpos(lower(c.ma_ho),lower(?))>0
                OR strpos(lower(coalesce(n.ho_ten,'')),lower(?))>0)
            ORDER BY c.ma_ho,c.ma_khoan_thu
            """;
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, dot); p.setString(2, search == null ? "" : search.strip());
            p.setString(3, search == null ? "" : search.strip());
            try (ResultSet r = p.executeQuery()) {
                while (r.next()) {
                    ChiTietThu x = new ChiTietThu();
                    x.setMaCtt(r.getInt("ma_ctt")); x.setMaDot(r.getString("ma_dot"));
                    x.setMaHo(r.getString("ma_ho")); x.setMaKhoanThu(r.getString("ma_khoan_thu"));
                    x.setSoNhanKhauTinh(r.getInt("so_nhan_khau_tinh"));
                    x.setSoTienPhaiNop(r.getLong("so_tien_phai_nop")); x.setSoTienDaNop(r.getLong("so_tien_da_nop"));
                    Date date = r.getDate("ngay_nop"); x.setNgayNop(date == null ? null : date.toLocalDate());
                    x.setNguoiThu(r.getObject("nguoi_thu", Integer.class)); x.setGhiChu(r.getString("ghi_chu"));
                    result.add(x);
                }
            }
        }
        return result;
    }

    public int generateSanitation(String dot) throws SQLException {
        ThuPhiValidation.requireAccountant();
        // One atomic statement: snapshot only current residents, skip existing obligations.
        String sql = """
            INSERT INTO chi_tiet_thu(ma_dot,ma_ho,ma_khoan_thu,so_nhan_khau_tinh,so_tien_phai_nop)
            SELECT ?,h.ma_ho,'VS_NAM',count(n.ma_nhan_khau),6000::numeric*12*count(n.ma_nhan_khau)
            FROM ho_khau h LEFT JOIN nhan_khau n ON n.ma_ho=h.ma_ho
                AND n.trang_thai IN ('THUONG_TRU','TAM_TRU')
            GROUP BY h.ma_ho
            ON CONFLICT (ma_dot,ma_ho,ma_khoan_thu) DO NOTHING
            """;
        ThuPhiValidation.text(dot, 20, "Đợt thu");
        try (Connection c = DatabaseConfig.getConnection(); PreparedStatement p = c.prepareStatement(sql)) {
            p.setString(1, dot); return p.executeUpdate();
        }
    }

    /** Add a payment to the existing total; concurrent payments serialize on the row lock. */
    public void recordPayment(String dot, String household, String fee, long amount,
                              LocalDate date, String note) throws SQLException {
        ThuPhiValidation.requireAccountant();
        dot = ThuPhiValidation.text(dot, 20, "Đợt thu");
        household = ThuPhiValidation.text(household, 20, "Mã hộ");
        fee = ThuPhiValidation.text(fee, 20, "Khoản thu");
        ThuPhiValidation.money(amount);
        if (amount == 0 || date == null || date.isAfter(LocalDate.now()))
            throw new IllegalArgumentException("Nhập số tiền dương và ngày nộp không ở tương lai.");
        if (note != null && note.length() > 255) throw new IllegalArgumentException("Ghi chú tối đa 255 ký tự.");
        try (Connection c = DatabaseConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                String type;
                try (PreparedStatement p = c.prepareStatement("SELECT loai FROM khoan_thu WHERE ma_khoan_thu=? FOR SHARE")) {
                    p.setString(1, fee);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Khoản thu không tồn tại.");
                        type = r.getString(1);
                    }
                }
                if ("DONG_GOP".equals(type)) {
                    try (PreparedStatement p = c.prepareStatement("INSERT INTO chi_tiet_thu(ma_dot,ma_ho,ma_khoan_thu) VALUES (?,?,?) ON CONFLICT (ma_dot,ma_ho,ma_khoan_thu) DO NOTHING")) {
                        p.setString(1, dot); p.setString(2, household); p.setString(3, fee); p.executeUpdate();
                    }
                }
                try (PreparedStatement p = c.prepareStatement("SELECT ma_ctt,so_tien_phai_nop,so_tien_da_nop,ngay_nop FROM chi_tiet_thu WHERE ma_dot=? AND ma_ho=? AND ma_khoan_thu=? FOR UPDATE")) {
                    p.setString(1, dot); p.setString(2, household); p.setString(3, fee);
                    try (ResultSet r = p.executeQuery()) {
                        if (!r.next()) throw new IllegalArgumentException("Hộ chưa có trong danh sách phải nộp. Hãy lập danh sách trước.");
                        long total = Math.addExact(r.getLong("so_tien_da_nop"), amount);
                        ThuPhiValidation.money(total);
                        if ("BAT_BUOC".equals(type) && total > r.getLong("so_tien_phai_nop"))
                            throw new IllegalArgumentException("Số tiền vượt phần còn phải nộp.");
                        Date previous = r.getDate("ngay_nop");
                        if (previous != null && date.isBefore(previous.toLocalDate()))
                            throw new IllegalArgumentException("Ngày nộp phải từ lần nộp gần nhất trở đi.");
                        try (PreparedStatement update = c.prepareStatement("UPDATE chi_tiet_thu SET so_tien_da_nop=?,ngay_nop=?,nguoi_thu=?,ghi_chu=? WHERE ma_ctt=?")) {
                            update.setLong(1, total); update.setDate(2, Date.valueOf(date));
                            update.setInt(3, SessionManager.getCurrentUser().getMaTaiKhoan());
                            update.setString(4, note); update.setInt(5, r.getInt("ma_ctt")); update.executeUpdate();
                        }
                    }
                }
                c.commit();
            } catch (SQLException | RuntimeException e) { c.rollback(); throw e; }
        }
    }
}
