-- =====================================================================
-- DỮ LIỆU MẪU ĐỂ TEST HỆ THỐNG (CHẠY SAU KHI ĐÃ CHẠY database/schema.sql)
-- =====================================================================

-- 1. Tạo 3 Hộ khẩu mẫu (tạm thời để ma_chu_ho = NULL)
INSERT INTO ho_khau (ma_ho, so_nha, duong_pho, phuong_xa, quan_huyen, ngay_lap) VALUES
                                                                                    ('HK001', 'Số 12', 'Đường Lê Lợi', 'Phường Bến Nghé', 'Quận 1', '2020-05-10'),
                                                                                    ('HK002', 'Số 45/2', 'Đường Nguyễn Trãi', 'Phường Nguyễn Cư Trinh', 'Quận 1', '2021-08-15'),
                                                                                    ('HK003', 'Số 88', 'Thôn Đông', 'Xã Kim Nỗ', 'Huyện Đông Anh', '2022-01-20')
    ON CONFLICT (ma_ho) DO NOTHING;

-- 2. Tạo 8 Nhân khẩu mẫu
INSERT INTO nhan_khau (
    ma_nhan_khau, ma_ho, ho_ten, bi_danh, ngay_sinh, gioi_tinh,
    noi_sinh, nguyen_quan, dan_toc, nghe_nghiep, noi_lam_viec,
    so_cccd, ngay_cap_cccd, noi_cap_cccd, noi_thuong_tru_truoc,
    quan_he_chu_ho, trang_thai
) VALUES
      ('NK001', 'HK001', 'Nguyễn Văn An', NULL, '1980-03-15', 'Nam',
       'TP.HCM', 'Nam Định', 'Kinh', 'Kỹ sư', 'Công ty ABC',
       '079080001122', '2021-06-01', 'Cục CS QLHC về TTXH', 'Quận 3, TP.HCM',
       'Chủ hộ', 'THUONG_TRU'),
      ('NK002', 'HK001', 'Trần Thị Bình', NULL, '1983-07-22', 'Nữ',
       'Hà Nội', 'Hà Nội', 'Kinh', 'Giáo viên', 'Trường THPT XYZ',
       '001183002233', '2021-06-01', 'Cục CS QLHC về TTXH', 'Quận 3, TP.HCM',
       'Vợ', 'THUONG_TRU'),
      ('NK003', 'HK001', 'Nguyễn Minh Khang', 'Cu Tí', '2010-11-05', 'Nam',
       'TP.HCM', 'Nam Định', 'Kinh', 'Học sinh', 'Trường THCS Lê Quý Đôn',
       NULL, NULL, NULL, NULL,
       'Con', 'THUONG_TRU'),

      ('NK004', 'HK002', 'Lê Hoàng Cường', NULL, '1975-01-10', 'Nam',
       'Đà Nẵng', 'Quảng Nam', 'Kinh', 'Kinh doanh', 'Tự do',
       '048075003344', '2022-02-14', 'Cục CS QLHC về TTXH', 'Quận 5, TP.HCM',
       'Chủ hộ', 'THUONG_TRU'),
      ('NK005', 'HK002', 'Phạm Thu Dung', NULL, '1978-09-18', 'Nữ',
       'TP.HCM', 'Long An', 'Kinh', 'Kế toán', 'Công ty DEF',
       '079178004455', '2022-02-14', 'Cục CS QLHC về TTXH', 'Quận 5, TP.HCM',
       'Vợ', 'THUONG_TRU'),
      ('NK006', 'HK002', 'Lê Ngọc Anh', NULL, '2004-04-30', 'Nữ',
       'TP.HCM', 'Quảng Nam', 'Kinh', 'Sinh viên', 'ĐH Bách Khoa',
       '079304005566', '2022-05-20', 'Cục CS QLHC về TTXH', NULL,
       'Con', 'TAM_TRU'),

      ('NK007', 'HK003', 'Hoàng Văn Đức', NULL, '1965-12-01', 'Nam',
       'Hà Nội', 'Hà Nội', 'Kinh', 'Nghỉ hưu', NULL,
       '001065006677', '2021-09-10', 'Cục CS QLHC về TTXH', 'Quận Hoàn Kiếm, Hà Nội',
       'Chủ hộ', 'THUONG_TRU'),
      ('NK008', 'HK003', 'Vũ Thị Hoa', NULL, '1968-06-12', 'Nữ',
       'Hải Dương', 'Hải Dương', 'Kinh', 'Nội trợ', NULL,
       '030168007788', '2021-09-10', 'Cục CS QLHC về TTXH', 'Quận Hoàn Kiếm, Hà Nội',
       'Vợ', 'THUONG_TRU')
    ON CONFLICT (ma_nhan_khau) DO NOTHING;

-- 3. Cập nhật Chủ hộ cho 3 hộ khẩu
UPDATE ho_khau SET ma_chu_ho = 'NK001' WHERE ma_ho = 'HK001';
UPDATE ho_khau SET ma_chu_ho = 'NK004' WHERE ma_ho = 'HK002';
UPDATE ho_khau SET ma_chu_ho = 'NK007' WHERE ma_ho = 'HK003';

-- 4. Dữ liệu mẫu Tạm trú / Tạm vắng & Biến đổi
INSERT INTO tam_tru_vang (ma_nhan_khau, loai, ngay_bat_dau, ngay_ket_thuc, dia_chi_tam, ly_do)
VALUES ('NK006', 'TAM_TRU', '2026-09-01', '2027-06-30', 'KTX Khu A, Thủ Đức', 'Đi học đại học');

INSERT INTO bien_doi_nhan_khau (ma_nhan_khau, ma_ho, loai_bien_doi, ngay_thuc_hien, noi_dung_chi_tiet)
VALUES ('NK003', 'HK001', 'THEM_MOI', '2026-01-10', 'Thêm nhân khẩu mới Nguyễn Minh Khang vào hộ HK001');

-- 5. Dữ liệu mẫu Khoản thu & Đợt thu
INSERT INTO khoan_thu (ma_khoan_thu, ten_khoan_thu, loai, don_gia, don_vi) VALUES
                                                                               ('VS_NAM', 'Phí vệ sinh môi trường hàng năm', 'BAT_BUOC', 6000, 'VNĐ/tháng/nhân khẩu'),
                                                                               ('UH_2707', 'Ủng hộ ngày Thương binh - Liệt sỹ 27/07', 'DONG_GOP', 0, 'Tự nguyện'),
                                                                               ('UH_NGHEO', 'Ủng hộ quỹ Vì người nghèo', 'DONG_GOP', 0, 'Tự nguyện')
    ON CONFLICT (ma_khoan_thu) DO NOTHING;

INSERT INTO dot_thu (ma_dot_thu, ten_dot, nam_thu, ngay_bat_dau, han_nop) VALUES
                                                                              ('DOT_VS_2026', 'Thu phí vệ sinh năm 2026', 2026, '2026-01-05', '2026-03-31'),
                                                                              ('DOT_2707_2026', 'Vận động ủng hộ 27/07/2026', 2026, '2026-07-01', '2026-07-27')
    ON CONFLICT (ma_dot_thu) DO NOTHING;

-- 6. Dữ liệu mẫu Chi tiết thu (Phí vệ sinh = 6.000 * 12 * số nhân khẩu)
INSERT INTO chi_tiet_thu (ma_dot, ma_ho, ma_khoan_thu, so_nhan_khau_tinh, so_tien_phai_nop, so_tien_da_nop, ngay_nop, ghi_chu) VALUES
                                                                                                                                   ('DOT_VS_2026', 'HK001', 'VS_NAM', 3, 216000, 216000, '2026-02-10', 'Đã nộp đủ'),
                                                                                                                                   ('DOT_VS_2026', 'HK002', 'VS_NAM', 3, 216000, 0, NULL, 'Chưa nộp'),
                                                                                                                                   ('DOT_VS_2026', 'HK003', 'VS_NAM', 2, 144000, 144000, '2026-02-15', 'Đã nộp đủ'),
                                                                                                                                   ('DOT_2707_2026', 'HK001', 'UH_2707', 0, 0, 100000, '2026-07-10', 'Ủng hộ tự nguyện'),
                                                                                                                                   ('DOT_2707_2026', 'HK003', 'UH_2707', 0, 0, 50000, '2026-07-12', 'Ủng hộ tự nguyện')
    ON CONFLICT (ma_dot, ma_ho, ma_khoan_thu) DO NOTHING;