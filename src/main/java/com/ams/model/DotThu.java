package com.ams.model;

import java.time.LocalDate;

public class DotThu {
    private String maDotThu;
    private String tenDot;
    private int namThu;
    private LocalDate ngayBatDau;
    private LocalDate hanNop;

    public DotThu() {}

    public String getMaDotThu() { return maDotThu; }
    public void setMaDotThu(String maDotThu) { this.maDotThu = maDotThu; }

    public String getTenDot() { return tenDot; }
    public void setTenDot(String tenDot) { this.tenDot = tenDot; }

    public int getNamThu() { return namThu; }
    public void setNamThu(int namThu) { this.namThu = namThu; }

    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public LocalDate getHanNop() { return hanNop; }
    public void setHanNop(LocalDate hanNop) { this.hanNop = hanNop; }
}