package com.ams.model;

public class TaiKhoan {
    private int maTaiKhoan;
    private String tenDangNhap;
    private String hoTen;
    private String vaiTro; // TO_TRUONG, TO_PHO, KE_TOAN
    private boolean trangThai;

    public TaiKhoan(int maTaiKhoan, String tenDangNhap, String hoTen, String vaiTro, boolean trangThai) {
        this.maTaiKhoan = maTaiKhoan;
        this.tenDangNhap = tenDangNhap;
        this.hoTen = hoTen;
        this.vaiTro = vaiTro;
        this.trangThai = trangThai;
    }

    public int getMaTaiKhoan() { return maTaiKhoan; }
    public String getTenDangNhap() { return tenDangNhap; }
    public String getHoTen() { return hoTen; }
    public String getVaiTro() { return vaiTro; }
    public boolean isTrangThai() { return trangThai; }
}