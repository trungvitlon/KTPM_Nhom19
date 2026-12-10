package com.ams.dao;

import com.ams.config.DatabaseConfig;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class ThongKeThuDAO {

    public static class DotItem {
        private final String maDot;
        private final String tenDot;
        private final int namThu;

        public DotItem(String maDot, String tenDot, int namThu) {
            this.maDot = maDot;
            this.tenDot = tenDot;
            this.namThu = namThu;
        }
        public String getMaDot() { return maDot; }
        public String getTenDot() { return tenDot; }
        @Override public String toString() { return tenDot + " (" + namThu + ")"; }
    }

    public static class TongHop {
        public long daThu;
        public long conThieu;
        public int soHoDaNop;
        public int soHoChuaNop;
    }

    public static class DongThu {
        private String maHo;
        private String chuHo;
        private String tenDot;
        private String tenKhoan;
        private long phaiNop;
        private long daNop;
        private LocalDate ngayNop;

        public String getMaHo() { return maHo; }
        public String getChuHo() { return chuHo; }
        public String getTenDot() { return tenDot; }
        public String getTenKhoan() { return tenKhoan; }
        public long getPhaiNop() { return phaiNop; }
        public long getDaNop() { return daNop; }
        public long getConThieu() { return Math.max(phaiNop - daNop, 0); }
        public LocalDate getNgayNop() { return ngayNop; }
    }

        public static class HoItem {
        private final String maHo;
        private final String chuHo;

        public HoItem(String maHo, String chuHo) {
            this.maHo = maHo;
            this.chuHo = chuHo;
        }
        public String getMaHo() { return maHo; }
        @Override public String toString() {
            return maHo + " - " + (chuHo == null ? "(chưa có chủ hộ)" : chuHo);
        }
    }

    /** Danh sách hộ khẩu cho ComboBox tra cứu */
    public List<HoItem> layDanhSachHo() throws SQLException {
        String sql = """
            SELECT hk.ma_ho, nk.ho_ten
            FROM ho_khau hk
            LEFT JOIN nhan_khau nk ON nk.ma_nhan_khau = hk.ma_chu_ho
            ORDER BY hk.ma_ho
            """;
        List<HoItem> ds = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new HoItem(rs.getString(1), rs.getString(2)));
            }
        }
        return ds;
    }
    
    /** Danh sách đợt thu cho ComboBox */
    public List<DotItem> layDanhSachDot() throws SQLException {
        String sql = "SELECT ma_dot_thu, ten_dot, nam_thu FROM dot_thu ORDER BY nam_thu DESC, ngay_bat_dau DESC";
        List<DotItem> ds = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                ds.add(new DotItem(rs.getString(1), rs.getString(2), rs.getInt(3)));
            }
        }
        return ds;
    }

    /** Thống kê tổng hợp 1 đợt thu */
    public TongHop tongHop(String maDot) throws SQLException {
        String sql = """
            SELECT COALESCE(SUM(ct.so_tien_da_nop), 0) AS da_thu,
                   COALESCE(SUM(GREATEST(ct.so_tien_phai_nop - ct.so_tien_da_nop, 0))
                            FILTER (WHERE kt.loai = 'BAT_BUOC'), 0) AS con_thieu,
                   COUNT(DISTINCT ct.ma_ho) FILTER (WHERE ct.so_tien_da_nop > 0) AS ho_da_nop,
                   COUNT(DISTINCT ct.ma_ho) FILTER (WHERE kt.loai = 'BAT_BUOC'
                                                    AND ct.so_tien_da_nop < ct.so_tien_phai_nop) AS ho_chua_nop
            FROM chi_tiet_thu ct
            JOIN khoan_thu kt ON kt.ma_khoan_thu = ct.ma_khoan_thu
            WHERE ct.ma_dot = ?
            """;
        TongHop t = new TongHop();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDot);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    t.daThu = rs.getLong("da_thu");
                    t.conThieu = rs.getLong("con_thieu");
                    t.soHoDaNop = rs.getInt("ho_da_nop");
                    t.soHoChuaNop = rs.getInt("ho_chua_nop");
                }
            }
        }
        return t;
    }

    /** Chi tiết theo đợt. chiChuaNop = true: chỉ hộ có phí BẮT BUỘC chưa nộp đủ */
    public List<DongThu> danhSachTheoDot(String maDot, boolean chiChuaNop) throws SQLException {
        String sql = """
            SELECT ct.ma_ho, nk.ho_ten, kt.ten_khoan_thu,
                   ct.so_tien_phai_nop, ct.so_tien_da_nop, ct.ngay_nop
            FROM chi_tiet_thu ct
            JOIN khoan_thu kt ON kt.ma_khoan_thu = ct.ma_khoan_thu
            JOIN ho_khau hk ON hk.ma_ho = ct.ma_ho
            LEFT JOIN nhan_khau nk ON nk.ma_nhan_khau = hk.ma_chu_ho
            WHERE ct.ma_dot = ?
            """
            + (chiChuaNop ? " AND kt.loai = 'BAT_BUOC' AND ct.so_tien_da_nop < ct.so_tien_phai_nop " : "")
            + " ORDER BY ct.ma_ho, kt.ten_khoan_thu";
        List<DongThu> ds = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maDot);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DongThu d = new DongThu();
                    d.maHo = rs.getString("ma_ho");
                    d.chuHo = rs.getString("ho_ten");
                    d.tenKhoan = rs.getString("ten_khoan_thu");
                    d.phaiNop = rs.getLong("so_tien_phai_nop");
                    d.daNop = rs.getLong("so_tien_da_nop");
                    Date nn = rs.getDate("ngay_nop");
                    d.ngayNop = nn == null ? null : nn.toLocalDate();
                    ds.add(d);
                }
            }
        }
        return ds;
    }

    /** Lịch sử đóng góp của 1 hộ qua mọi đợt */
    public List<DongThu> lichSuTheoHo(String maHo) throws SQLException {
        String sql = """
            SELECT ct.ma_ho, dt.ten_dot, kt.ten_khoan_thu,
                   ct.so_tien_phai_nop, ct.so_tien_da_nop, ct.ngay_nop
            FROM chi_tiet_thu ct
            JOIN dot_thu dt ON dt.ma_dot_thu = ct.ma_dot
            JOIN khoan_thu kt ON kt.ma_khoan_thu = ct.ma_khoan_thu
            WHERE ct.ma_ho = ?
            ORDER BY dt.nam_thu DESC, dt.ngay_bat_dau DESC
            """;
        List<DongThu> ds = new ArrayList<>();
        try (Connection c = DatabaseConfig.getConnection();
             PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, maHo);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    DongThu d = new DongThu();
                    d.maHo = rs.getString("ma_ho");
                    d.tenDot = rs.getString("ten_dot");
                    d.tenKhoan = rs.getString("ten_khoan_thu");
                    d.phaiNop = rs.getLong("so_tien_phai_nop");
                    d.daNop = rs.getLong("so_tien_da_nop");
                    Date nn = rs.getDate("ngay_nop");
                    d.ngayNop = nn == null ? null : nn.toLocalDate();
                    ds.add(d);
                }
            }
        }
        return ds;
    }
}