package com.ams.model;

import java.time.LocalDate;

public class TamTruVang {
    private int maTtv;
    private String maNhanKhau;
    private String hoTenNhanKhau; // Dùng hiển thị
    private String loai;          // TAM_TRU, TAM_VANG
    private LocalDate ngayBatDau;
    private LocalDate ngayKetThuc;
    private String diaChiTam;
    private String lyDo;

    public TamTruVang() {}

    public int getMaTtv() { return maTtv; }
    public void setMaTtv(int maTtv) { this.maTtv = maTtv; }

    public String getMaNhanKhau() { return maNhanKhau; }
    public void setMaNhanKhau(String maNhanKhau) { this.maNhanKhau = maNhanKhau; }

    public String getHoTenNhanKhau() { return hoTenNhanKhau; }
    public void setHoTenNhanKhau(String hoTenNhanKhau) { this.hoTenNhanKhau = hoTenNhanKhau; }

    public String getLoai() { return loai; }
    public void setLoai(String loai) { this.loai = loai; }

    public LocalDate getNgayBatDau() { return ngayBatDau; }
    public void setNgayBatDau(LocalDate ngayBatDau) { this.ngayBatDau = ngayBatDau; }

    public LocalDate getNgayKetThuc() { return ngayKetThuc; }
    public void setNgayKetThuc(LocalDate ngayKetThuc) { this.ngayKetThuc = ngayKetThuc; }

    public String getDiaChiTam() { return diaChiTam; }
    public void setDiaChiTam(String diaChiTam) { this.diaChiTam = diaChiTam; }

    public String getLyDo() { return lyDo; }
    public void setLyDo(String lyDo) { this.lyDo = lyDo; }
}