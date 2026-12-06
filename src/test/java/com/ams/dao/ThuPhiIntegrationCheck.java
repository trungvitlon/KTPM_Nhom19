package com.ams.dao;

import com.ams.config.*;
import com.ams.model.*;
import java.sql.*;
import java.time.LocalDate;

/** Run against a disposable database initialized with database/schema.sql only. */
public class ThuPhiIntegrationCheck {
    public static void main(String[] args) throws Exception {
        try {
            SessionManager.setCurrentUser(new TaiKhoan(1,"test","Test","KE_TOAN",true));
            try (Connection c = DatabaseConfig.getConnection(); Statement s = c.createStatement()) {
                s.execute("INSERT INTO tai_khoan(ma_tai_khoan,ten_dang_nhap,mat_khau_hash,ho_ten,vai_tro) VALUES(1,'test','unused','Test','KE_TOAN')");
                s.execute("INSERT INTO ho_khau(ma_ho,so_nha,duong_pho,phuong_xa,quan_huyen) VALUES('TEST_HO','1','A','B','C')");
                for (String state : new String[]{"THUONG_TRU","TAM_TRU","CHUYEN_DI","QUA_DOI"})
                    s.execute("INSERT INTO nhan_khau(ma_nhan_khau,ma_ho,ho_ten,ngay_sinh,gioi_tinh,quan_he_chu_ho,trang_thai) VALUES('" + state + "','TEST_HO','Test','2000-01-01','Nam','Con','" + state + "')");
            }
            DotThu d = new DotThu(); d.setMaDotThu("TEST_DOT"); d.setTenDot("Test"); d.setNamThu(2026);
            d.setNgayBatDau(LocalDate.now()); d.setHanNop(LocalDate.now().plusDays(1));
            new DotThuDAO().save(d,true);
            ChiTietThuDAO dao = new ChiTietThuDAO();
            check(dao.generateSanitation("TEST_DOT")==1,"Generate");
            check(dao.generateSanitation("TEST_DOT")==0,"Idempotency");
            ChiTietThu row = dao.findByDot("TEST_DOT","TEST_HO").getFirst();
            check(row.getSoNhanKhauTinh()==2 && row.getSoTienPhaiNop()==144000,"Current residents");
            dao.recordPayment("TEST_DOT","TEST_HO","VS_NAM",44000,LocalDate.now(),"first");
            dao.recordPayment("TEST_DOT","TEST_HO","VS_NAM",100000,LocalDate.now(),"second");
            rejected(() -> dao.recordPayment("TEST_DOT","TEST_HO","VS_NAM",1,LocalDate.now(),"overpay"));
            row = dao.findByDot("TEST_DOT","").getFirst();
            check(row.getSoTienDaNop()==144000 && row.getNguoiThu()==1,"Cumulative payment");
            try (Connection c = DatabaseConfig.getConnection(); Statement s = c.createStatement()) {
                s.execute("UPDATE nhan_khau SET trang_thai='CHUYEN_DI' WHERE ma_nhan_khau='TAM_TRU'");
            }
            dao.generateSanitation("TEST_DOT");
            check(dao.findByDot("TEST_DOT","").getFirst().getSoTienPhaiNop()==144000,"Snapshot");
            KhoanThu k = new KhoanThu(); k.setMaKhoanThu("TEST_DG"); k.setTenKhoanThu("Đóng góp");
            k.setLoai("DONG_GOP"); new KhoanThuDAO().save(k,true);
            dao.recordPayment("TEST_DOT","TEST_HO","TEST_DG",1000000,LocalDate.now(),"donation");
            check(dao.findByDot("TEST_DOT","").stream().anyMatch(x -> x.getSoTienDaNop()==1000000 && x.getSoTienPhaiNop()==0),"Donation");
            k.setLoai("BAT_BUOC"); rejected(() -> new KhoanThuDAO().save(k,false));
            rejected(() -> dao.recordPayment("TEST_DOT","MISSING","TEST_DG",100,LocalDate.now(),"invalid"));
            check(dao.findByDot("TEST_DOT","").size()==2,"Rollback");
            SessionManager.setCurrentUser(new TaiKhoan(2,"leader","Leader","TO_TRUONG",true));
            rejected(() -> dao.generateSanitation("TEST_DOT"));
            rejected(() -> dao.recordPayment("TEST_DOT","TEST_HO","TEST_DG",100,LocalDate.now(),"unauthorized"));
            System.out.println("PASS: generation, snapshots, payments, rollback, donations, authorization");
        } finally { SessionManager.clear(); DatabaseConfig.close(); }
    }
    private static void check(boolean ok, String message) { if (!ok) throw new AssertionError(message); }
    private static void rejected(Action action) throws Exception {
        try { action.run(); } catch (IllegalArgumentException | SecurityException | SQLException expected) { return; }
        throw new AssertionError("Expected rejection");
    }
    private interface Action { void run() throws Exception; }
}
