package com.ams.model;

import java.time.LocalDate;

public class HoKhau {
    private String maHo;
    private String maChuHo;
    private String tenChuHo; // Dùng khi JOIN hiển thị lên bảng
    private String soNha;
    private String duongPho;
    private String phuongXa;
    private String quanHuyen;
    private LocalDate ngayLap;
    private int soNhanKhau;  // Dùng khi thống kê / tính phí

    public HoKhau() {}

    public String getMaHo() { return maHo; }
    public void setMaHo(String maHo) { this.maHo = maHo; }

    public String getMaChuHo() { return maChuHo; }
    public void setMaChuHo(String maChuHo) { this.maChuHo = maChuHo; }

    public String getTenChuHo() { return tenChuHo; }
    public void setTenChuHo(String tenChuHo) { this.tenChuHo = tenChuHo; }

    public String getSoNha() { return soNha; }
    public void setSoNha(String soNha) { this.soNha = soNha; }

    public String getDuongPho() { return duongPho; }
    public void setDuongPho(String duongPho) { this.duongPho = duongPho; }

    public String getPhuongXa() { return phuongXa; }
    public void setPhuongXa(String phuongXa) { this.phuongXa = phuongXa; }

    public String getQuanHuyen() { return quanHuyen; }
    public void setQuanHuyen(String quanHuyen) { this.quanHuyen = quanHuyen; }

    public LocalDate getNgayLap() { return ngayLap; }
    public void setNgayLap(LocalDate ngayLap) { this.ngayLap = ngayLap; }

    public int getSoNhanKhau() { return soNhanKhau; }
    public void setSoNhanKhau(int soNhanKhau) { this.soNhanKhau = soNhanKhau; }

    public String getDiaChiDayDu() {
        return String.format("%s %s, %s, %s", soNha, duongPho, phuongXa, quanHuyen);
    }
}