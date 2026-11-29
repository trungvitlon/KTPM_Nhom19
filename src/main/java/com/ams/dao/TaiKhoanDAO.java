package com.ams.dao;

import com.ams.config.DatabaseConfig;
import com.ams.model.TaiKhoan;
import org.mindrot.jbcrypt.BCrypt;

import java.sql.*;

public class TaiKhoanDAO {

    public void seedDefaultAccountsIfEmpty() {
        String countSql = "SELECT COUNT(*) FROM tai_khoan";
        String insertSql = "INSERT INTO tai_khoan (ten_dang_nhap, mat_khau_hash, ho_ten, vai_tro) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseConfig.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(countSql)) {

            if (rs.next() && rs.getInt(1) == 0) {
                try (PreparedStatement ps = conn.prepareStatement(insertSql)) {
                    ps.setString(1, "totruong");
                    ps.setString(2, BCrypt.hashpw("123456", BCrypt.gensalt()));
                    ps.setString(3, "Nguyễn Văn A");
                    ps.setString(4, "TO_TRUONG");
                    ps.executeUpdate();

                    ps.setString(1, "ketoan");
                    ps.setString(2, BCrypt.hashpw("123456", BCrypt.gensalt()));
                    ps.setString(3, "Trần Thị B");
                    ps.setString(4, "KE_TOAN");
                    ps.executeUpdate();
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public TaiKhoan login(String username, String rawPassword) throws SQLException {
        String sql = "SELECT ma_tai_khoan, ten_dang_nhap, mat_khau_hash, ho_ten, vai_tro, trang_thai " +
                "FROM tai_khoan WHERE ten_dang_nhap = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    boolean active = rs.getBoolean("trang_thai");
                    String hash = rs.getString("mat_khau_hash");
                    if (active && BCrypt.checkpw(rawPassword, hash)) {
                        return new TaiKhoan(
                                rs.getInt("ma_tai_khoan"),
                                rs.getString("ten_dang_nhap"),
                                rs.getString("ho_ten"),
                                rs.getString("vai_tro"),
                                true
                        );
                    }
                }
            }
        }
        return null;
    }
}