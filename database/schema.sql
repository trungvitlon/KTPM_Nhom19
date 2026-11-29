-- 1. Bảng Tài khoản & Phân quyền
CREATE TABLE tai_khoan (
                           ma_tai_khoan   SERIAL PRIMARY KEY,
                           ten_dang_nhap  VARCHAR(50) UNIQUE NOT NULL,
                           mat_khau_hash  VARCHAR(255) NOT NULL,
                           ho_ten         VARCHAR(100) NOT NULL,
                           vai_tro        VARCHAR(20) NOT NULL CHECK (vai_tro IN ('TO_TRUONG', 'TO_PHO', 'KE_TOAN')),
                           trang_thai     BOOLEAN NOT NULL DEFAULT TRUE,
                           ngay_tao       TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- 2. Bảng Hộ khẩu (địa chỉ tổ dân phố)
CREATE TABLE ho_khau (
                         ma_ho           VARCHAR(20) PRIMARY KEY,
                         ma_chu_ho       VARCHAR(20),
                         so_nha          VARCHAR(50) NOT NULL,
                         duong_pho       VARCHAR(100) NOT NULL,
                         phuong_xa       VARCHAR(100) NOT NULL,
                         quan_huyen      VARCHAR(100) NOT NULL,
                         ngay_lap        DATE DEFAULT CURRENT_DATE
);

-- 3. Bảng Nhân khẩu
CREATE TABLE nhan_khau (
                           ma_nhan_khau           VARCHAR(20) PRIMARY KEY,
                           ma_ho                  VARCHAR(20) NOT NULL REFERENCES ho_khau(ma_ho) ON UPDATE CASCADE,
                           ho_ten                 VARCHAR(100) NOT NULL,
                           bi_danh                VARCHAR(100),
                           ngay_sinh              DATE NOT NULL,
                           gioi_tinh              VARCHAR(10) NOT NULL CHECK (gioi_tinh IN ('Nam', 'Nữ', 'Khác')),
                           noi_sinh               VARCHAR(150),
                           nguyen_quan            VARCHAR(150),
                           dan_toc                VARCHAR(50),
                           nghe_nghiep            VARCHAR(100),
                           noi_lam_viec           VARCHAR(150),
                           so_cccd                VARCHAR(20) UNIQUE,
                           ngay_cap_cccd          DATE,
                           noi_cap_cccd           VARCHAR(150),
                           noi_thuong_tru_truoc   VARCHAR(255),
                           quan_he_chu_ho         VARCHAR(50) NOT NULL,
                           trang_thai             VARCHAR(30) NOT NULL DEFAULT 'THUONG_TRU'
                               CHECK (trang_thai IN ('THUONG_TRU', 'TAM_TRU', 'CHUYEN_DI', 'QUA_DOI'))
);

ALTER TABLE ho_khau
    ADD CONSTRAINT fk_ho_khau_chu_ho FOREIGN KEY (ma_chu_ho) REFERENCES nhan_khau(ma_nhan_khau);

-- 4. Bảng Tạm trú / Tạm vắng
CREATE TABLE tam_tru_vang (
                              ma_ttv         SERIAL PRIMARY KEY,
                              ma_nhan_khau   VARCHAR(20) NOT NULL REFERENCES nhan_khau(ma_nhan_khau) ON DELETE CASCADE,
                              loai           VARCHAR(20) NOT NULL CHECK (loai IN ('TAM_TRU', 'TAM_VANG')),
                              ngay_bat_dau   DATE NOT NULL,
                              ngay_ket_thuc  DATE,
                              dia_chi_tam    VARCHAR(255),
                              ly_do          VARCHAR(255)
);

-- 5. Bảng Lịch sử biến đổi nhân khẩu
CREATE TABLE bien_doi_nhan_khau (
                                    ma_bien_doi       SERIAL PRIMARY KEY,
                                    ma_nhan_khau      VARCHAR(20) REFERENCES nhan_khau(ma_nhan_khau),
                                    ma_ho             VARCHAR(20) REFERENCES ho_khau(ma_ho),
                                    loai_bien_doi     VARCHAR(30) NOT NULL
                                        CHECK (loai_bien_doi IN ('THEM_MOI', 'SUA_THONG_TIN', 'CHUYEN_DI', 'TACH_HO', 'DOI_CHU_HO', 'QUA_DOI')),
                                    ngay_thuc_hien    DATE NOT NULL DEFAULT CURRENT_DATE,
                                    noi_dung_chi_tiet TEXT,
                                    nguoi_thuc_hien   INT REFERENCES tai_khoan(ma_tai_khoan)
);

-- 6. Bảng Khoản thu
CREATE TABLE khoan_thu (
                           ma_khoan_thu   VARCHAR(20) PRIMARY KEY,
                           ten_khoan_thu  VARCHAR(150) NOT NULL,
                           loai           VARCHAR(20) NOT NULL CHECK (loai IN ('BAT_BUOC', 'DONG_GOP')),
                           don_gia        NUMERIC(15, 0) NOT NULL DEFAULT 0,
                           don_vi         VARCHAR(50)
);

-- 7. Bảng Đợt thu
CREATE TABLE dot_thu (
                         ma_dot_thu     VARCHAR(20) PRIMARY KEY,
                         ten_dot        VARCHAR(150) NOT NULL,
                         nam_thu        INT NOT NULL,
                         ngay_bat_dau   DATE NOT NULL,
                         han_nop        DATE NOT NULL
);

-- 8. Bảng Chi tiết thu
CREATE TABLE chi_tiet_thu (
                              ma_ctt            SERIAL PRIMARY KEY,
                              ma_dot            VARCHAR(20) NOT NULL REFERENCES dot_thu(ma_dot_thu),
                              ma_ho             VARCHAR(20) NOT NULL REFERENCES ho_khau(ma_ho),
                              ma_khoan_thu      VARCHAR(20) NOT NULL REFERENCES khoan_thu(ma_khoan_thu),
                              so_nhan_khau_tinh INT NOT NULL DEFAULT 0,
                              so_tien_phai_nop  NUMERIC(15, 0) NOT NULL DEFAULT 0,
                              so_tien_da_nop    NUMERIC(15, 0) NOT NULL DEFAULT 0,
                              ngay_nop          DATE,
                              nguoi_thu         INT REFERENCES tai_khoan(ma_tai_khoan),
                              ghi_chu           VARCHAR(255),
                              UNIQUE (ma_dot, ma_ho, ma_khoan_thu)
);

-- Dữ liệu mẫu ban đầu: Phí vệ sinh bắt buộc 6.000đ/tháng/nhân khẩu
INSERT INTO khoan_thu (ma_khoan_thu, ten_khoan_thu, loai, don_gia, don_vi)
VALUES ('VS_NAM', 'Phí vệ sinh môi trường hàng năm', 'BAT_BUOC', 6000, 'VNĐ/tháng/nhân khẩu');