package com.ams.model;

import java.time.LocalDate;

public class ChiTietThu {
    private int maCtt;
    private String maDot;
    private String maHo;
    private String maKhoanThu;
    private int soNhanKhauTinh;
    private long soTienPhaiNop;
    private long soTienDaNop;
    private LocalDate ngayNop;
    private Integer nguoiThu;
    private String ghiChu;

    public ChiTietThu() {}

    public int getMaCtt() { return maCtt; }
    public void setMaCtt(int maCtt) { this.maCtt = maCtt; }

    public String getMaDot() { return maDot; }
    public void setMaDot(String maDot) { this.maDot = maDot; }

    public String getMaHo() { return maHo; }
    public void setMaHo(String maHo) { this.maHo = maHo; }

    public String getMaKhoanThu() { return maKhoanThu; }
    public void setMaKhoanThu(String maKhoanThu) { this.maKhoanThu = maKhoanThu; }

    public int getSoNhanKhauTinh() { return soNhanKhauTinh; }
    public void setSoNhanKhauTinh(int soNhanKhauTinh) { this.soNhanKhauTinh = soNhanKhauTinh; }

    public long getSoTienPhaiNop() { return soTienPhaiNop; }
    public void setSoTienPhaiNop(long soTienPhaiNop) { this.soTienPhaiNop = soTienPhaiNop; }

    public long getSoTienDaNop() { return soTienDaNop; }
    public void setSoTienDaNop(long soTienDaNop) { this.soTienDaNop = soTienDaNop; }

    public LocalDate getNgayNop() { return ngayNop; }
    public void setNgayNop(LocalDate ngayNop) { this.ngayNop = ngayNop; }

    public Integer getNguoiThu() { return nguoiThu; }
    public void setNguoiThu(Integer nguoiThu) { this.nguoiThu = nguoiThu; }

    public String getGhiChu() { return ghiChu; }
    public void setGhiChu(String ghiChu) { this.ghiChu = ghiChu; }
}