package com.ams.model;

import java.time.LocalDate;

public class NhanKhau {
    private String maNhanKhau;
    private String maHo;
    private String hoTen;
    private String biDanh;
    private LocalDate ngaySinh;
    private String gioiTinh;
    private String noiSinh;
    private String nguyenQuan;
    private String danToc;
    private String ngheNghiep;
    private String noiLamViec;
    private String soCccd;
    private LocalDate ngayCapCccd;
    private String noiCapCccd;
    private String noiThuongTruTruoc;
    private String quanHeChuHo;
    private String trangThai; // THUONG_TRU, TAM_TRU, CHUYEN_DI, QUA_DOI

    public NhanKhau() {}

    public String getMaNhanKhau() { return maNhanKhau; }
    public void setMaNhanKhau(String maNhanKhau) { this.maNhanKhau = maNhanKhau; }

    public String getMaHo() { return maHo; }
    public void setMaHo(String maHo) { this.maHo = maHo; }

    public String getHoTen() { return hoTen; }
    public void setHoTen(String hoTen) { this.hoTen = hoTen; }

    public String getBiDanh() { return biDanh; }
    public void setBiDanh(String biDanh) { this.biDanh = biDanh; }

    public LocalDate getNgaySinh() { return ngaySinh; }
    public void setNgaySinh(LocalDate ngaySinh) { this.ngaySinh = ngaySinh; }

    public String getGioiTinh() { return gioiTinh; }
    public void setGioiTinh(String gioiTinh) { this.gioiTinh = gioiTinh; }

    public String getNoiSinh() { return noiSinh; }
    public void setNoiSinh(String noiSinh) { this.noiSinh = noiSinh; }

    public String getNguyenQuan() { return nguyenQuan; }
    public void setNguyenQuan(String nguyenQuan) { this.nguyenQuan = nguyenQuan; }

    public String getDanToc() { return danToc; }
    public void setDanToc(String danToc) { this.danToc = danToc; }

    public String getNgheNghiep() { return ngheNghiep; }
    public void setNgheNghiep(String ngheNghiep) { this.ngheNghiep = ngheNghiep; }

    public String getNoiLamViec() { return noiLamViec; }
    public void setNoiLamViec(String noiLamViec) { this.noiLamViec = noiLamViec; }

    public String getSoCccd() { return soCccd; }
    public void setSoCccd(String soCccd) { this.soCccd = soCccd; }

    public LocalDate getNgayCapCccd() { return ngayCapCccd; }
    public void setNgayCapCccd(LocalDate ngayCapCccd) { this.ngayCapCccd = ngayCapCccd; }

    public String getNoiCapCccd() { return noiCapCccd; }
    public void setNoiCapCccd(String noiCapCccd) { this.noiCapCccd = noiCapCccd; }

    public String getNoiThuongTruTruoc() { return noiThuongTruTruoc; }
    public void setNoiThuongTruTruoc(String noiThuongTruTruoc) { this.noiThuongTruTruoc = noiThuongTruTruoc; }

    public String getQuanHeChuHo() { return quanHeChuHo; }
    public void setQuanHeChuHo(String quanHeChuHo) { this.quanHeChuHo = quanHeChuHo; }

    public String getTrangThai() { return trangThai; }
    public void setTrangThai(String trangThai) { this.trangThai = trangThai; }
}