package com.ams.model;

import java.time.LocalDate;

public class BienDoiNhanKhau {
    private int maBienDoi;
    private String maNhanKhau;
    private String maHo;
    private String loaiBienDoi; // THEM_MOI, SUA_THONG_TIN, CHUYEN_DI, TACH_HO, DOI_CHU_HO, QUA_DOI
    private LocalDate ngayThucHien;
    private String noiDungChiTiet;
    private int nguoiThucHien;

    public BienDoiNhanKhau() {}

    public int getMaBienDoi() { return maBienDoi; }
    public void setMaBienDoi(int maBienDoi) { this.maBienDoi = maBienDoi; }

    public String getMaNhanKhau() { return maNhanKhau; }
    public void setMaNhanKhau(String maNhanKhau) { this.maNhanKhau = maNhanKhau; }

    public String getMaHo() { return maHo; }
    public void setMaHo(String maHo) { this.maHo = maHo; }

    public String getLoaiBienDoi() { return loaiBienDoi; }
    public void setLoaiBienDoi(String loaiBienDoi) { this.loaiBienDoi = loaiBienDoi; }

    public LocalDate getNgayThucHien() { return ngayThucHien; }
    public void setNgayThucHien(LocalDate ngayThucHien) { this.ngayThucHien = ngayThucHien; }

    public String getNoiDungChiTiet() { return noiDungChiTiet; }
    public void setNoiDungChiTiet(String noiDungChiTiet) { this.noiDungChiTiet = noiDungChiTiet; }

    public int getNguoiThucHien() { return nguoiThucHien; }
    public void setNguoiThucHien(int nguoiThucHien) { this.nguoiThucHien = nguoiThucHien; }
}