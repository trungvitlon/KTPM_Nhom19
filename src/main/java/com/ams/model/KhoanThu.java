package com.ams.model;

public class KhoanThu {
    private String maKhoanThu;
    private String tenKhoanThu;
    private String loai;   // BAT_BUOC, DONG_GOP
    private long donGia;
    private String donVi;

    public KhoanThu() {}

    public String getMaKhoanThu() { return maKhoanThu; }
    public void setMaKhoanThu(String maKhoanThu) { this.maKhoanThu = maKhoanThu; }

    public String getTenKhoanThu() { return tenKhoanThu; }
    public void setTenKhoanThu(String tenKhoanThu) { this.tenKhoanThu = tenKhoanThu; }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public long getDonGia() { return donGia; }
    public void setDonGia(long donGia) { this.donGia = donGia; }

    public String getDonVi() { return donVi; }
    public void setDonVi(String donVi) { this.donVi = donVi; }
}