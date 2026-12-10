# BỘ TEST CASE – HỆ THỐNG QUẢN LÝ HỘ KHẨU & THU PHÍ (AMS)

**Người viết:** Lan Hương | **Dữ liệu nền:** `database/schema.sql` + `database/seed_data.sql`
**Tài khoản test:** `totruong / 123456` (TO_TRUONG), `ketoan / 123456` (KE_TOAN)

## A. Đăng nhập & Phân quyền

| ID | Mô tả | Các bước | Kết quả mong đợi | Kết quả thực tế |
|----|-------|----------|------------------|-----------------|
| TC01 | Đăng nhập đúng | Nhập totruong / 123456 | Vào màn hình chính, hiện "Vai trò: TO_TRUONG" | |
| TC02 | Sai mật khẩu | Nhập totruong / sai | Báo "Sai tài khoản, mật khẩu hoặc tài khoản đã bị khóa" | |
| TC03 | Để trống | Bấm Đăng nhập khi chưa nhập gì | Báo "Vui lòng nhập đầy đủ..." | |
| TC04 | Menu của TO_TRUONG | Đăng nhập totruong | Thấy: Hộ khẩu, Biến đổi, Thống kê dân số, Quản lý Tài khoản. KHÔNG thấy Thu phí | |
| TC05 | Menu của KE_TOAN | Đăng nhập ketoan | Thấy: Hộ khẩu, Thu phí, Thống kê thu phí. KHÔNG thấy Tài khoản, Biến đổi, Thống kê dân số | |
| TC06 | Hộ khẩu chế độ chỉ xem | Đăng nhập ketoan, mở Hộ khẩu | Ẩn nút Thêm, Sửa, Đổi chủ hộ, Tách hộ | |
| TC07 | Tài khoản bị khóa | Khóa một tài khoản rồi đăng nhập bằng nó | Không đăng nhập được | |
| TC08 | Đăng xuất | Bấm Đăng xuất | Về màn hình đăng nhập, không quay lại được bằng nút Back | |

## B. Hộ khẩu

| ID | Mô tả | Các bước | Kết quả mong đợi | Kết quả thực tế |
|----|-------|----------|------------------|-----------------|
| TC09 | Xem danh sách | Mở Hộ khẩu | Có HK001, HK002, HK003; số nhân khẩu lần lượt 3, 3, 2 | |
| TC10 | Thêm hộ trùng mã | Thêm hộ mã HK001 | Báo lỗi trùng mã, không thêm | |
| TC11 | Thêm hộ để trống | Bỏ trống số nhà rồi lưu | Báo lỗi dữ liệu rỗng | |
| TC12 | Đổi chủ hộ | HK001: đổi chủ hộ sang NK002 | `ma_chu_ho` = NK002; có dòng DOI_CHU_HO trong `bien_doi_nhan_khau` | |
| TC13 | Tách hộ | Tách NK003 sang hộ mới | Hộ mới được tạo, NK003 chuyển hộ, có dòng TACH_HO; lỗi giữa chừng thì không lưu gì (Transaction) | |

## C. Nhân khẩu & Biến đổi

| ID | Mô tả | Các bước | Kết quả mong đợi | Kết quả thực tế |
|----|-------|----------|------------------|-----------------|
| TC14 | Tìm theo họ tên | Tìm "Nguyễn" | Ra NK001, NK003 | |
| TC15 | Thêm nhân khẩu trùng CCCD | Thêm người có CCCD 079080001122 | Báo lỗi trùng CCCD | |
| TC16 | Chuyển đi | Chọn NK003, đánh dấu Chuyển đi | `trang_thai` = CHUYEN_DI, dữ liệu vẫn còn, có dòng CHUYEN_DI | |
| TC17 | Qua đời | Chọn một nhân khẩu, đánh dấu Qua đời | `trang_thai` = QUA_DOI, có dòng QUA_DOI | |
| TC18 | Thống kê dân số | Mở Thống kê dân số (seed gốc) | Nam 5, Nữ 3; tổng 8; THUONG_TRU 7, TAM_TRU 1 | |

## D. Công thức phí vệ sinh (QUAN TRỌNG)

Công thức: **Phải nộp = 6.000 × 12 × số nhân khẩu** (chỉ tính THUONG_TRU và TAM_TRU).

| ID | Mô tả | Các bước | Kết quả mong đợi | Kết quả thực tế |
|----|-------|----------|------------------|-----------------|
| TC19 | Hộ 3 người | Tạo danh sách phải nộp, xem HK001 | `so_nhan_khau_tinh` = 3, phải nộp = 216,000 | |
| TC20 | Hộ có người TAM_TRU | Xem HK002 (NK006 là TAM_TRU) | Tính đủ 3 người = 216,000 | |
| TC21 | Hộ 2 người | Xem HK003 | 2 người = 144,000 | |
| TC22 | Thêm 1 nhân khẩu | Thêm 1 người THUONG_TRU vào HK003, tạo đợt thu mới | 3 người = 216,000 | |
| TC23 | Có người chuyển đi | Chuyển đi 1 người của HK001, tạo đợt thu mới | 2 người = 144,000 (người CHUYEN_DI không tính) | |
| TC24 | Có người qua đời | Đánh dấu QUA_DOI 1 người, tạo đợt thu mới | Người QUA_DOI không tính | |
| TC25 | Tạo danh sách 2 lần | Tạo danh sách phải nộp cho cùng một đợt 2 lần | Không bị nhân đôi dòng (ràng buộc UNIQUE), báo lỗi hoặc bỏ qua | |
| TC26 | Đóng góp tự nguyện | Ghi nhận HK002 ủng hộ 200,000 cho UH_2707 | Lưu thành công, không bị giới hạn định mức, `nguoi_thu` = kế toán đang đăng nhập | |
| TC27 | Nhập số tiền âm / chữ | Nhập -5 hoặc "abc" vào số tiền | Báo lỗi, không lưu | |

## E. Thống kê thu phí (phần của Hương)

Dùng dữ liệu seed gốc, đăng nhập `ketoan`.

| ID | Mô tả | Các bước | Kết quả mong đợi | Kết quả thực tế |
|----|-------|----------|------------------|-----------------|
| TC28 | Mở màn hình | Menu → Thống kê thu phí | Hiện ComboBox đợt thu, bảng trống có chữ "Chọn một đợt thu..." | Đạt |
| TC29 | Thống kê đợt phí vệ sinh | Chọn "Thu phí vệ sinh năm 2026" | Đã thu **360,000**; Còn thiếu **216,000**; Hộ đã nộp **2**; Hộ chưa nộp đủ **1**; bảng 3 dòng | Đạt |
| TC30 | Lọc hộ chưa nộp | Tick "Chỉ hiện hộ chưa nộp đủ" | Chỉ còn 1 dòng: HK002, phải nộp 216,000, đã nộp 0 | Đạt |
| TC31 | Thống kê đợt đóng góp | Chọn "Vận động ủng hộ 27/07/2026" | Đã thu **150,000**; Còn thiếu **0**; Hộ đã nộp **2**; Hộ chưa nộp **0** | Không Đạt |
| TC32 | Nộp thừa không âm | Sửa DB cho HK001 đã nộp 300,000 (phải nộp 216,000) | Cột Còn thiếu = 0, không bị số âm | Không Đạt|
| TC33 | Tra cứu HK001 | Chọn "HK001 - Nguyễn Văn An" | 2 dòng: ủng hộ 27/07 (đã nộp 100,000) và phí vệ sinh (216,000) | Không Đạt |
| TC34 | Tra cứu HK002 | Chọn HK002 | 1 dòng phí vệ sinh, đã nộp 0 | Không Đạt |
| TC35 | Hộ chưa có khoản thu | Thêm hộ mới chưa có chi tiết thu, chọn hộ đó | Báo "chưa có khoản thu nào", bảng trống | |
| TC36 | Hiển thị tiền | Xem các cột tiền | Có dấu phân cách (216,000), căn phải | Đạt |
| TC37 | Xuất Excel | Chọn đợt phí vệ sinh, bấm Xuất Excel, lưu file | Mở được bằng Excel; có tiêu đề, 4 dòng tổng hợp, bảng chi tiết, dòng TỔNG CỘNG; tiền có dấu phân cách | Đạt |
| TC38 | Xuất khi chưa chọn đợt | Bấm Xuất Excel khi chưa chọn | Báo "Vui lòng chọn đợt thu..." | Đạt |
| TC39 | Xuất file đang mở | Mở file xlsx bằng Excel rồi xuất đè lên | Báo lỗi xuất file, app không bị treo | Đạt |
| TC40 | Phân quyền | Đăng nhập totruong | Kiểm tra: màn hình Thống kê thu phí có hiện cho Tổ trưởng không (theo thiết kế hiện tại là KHÔNG) | Không |

## F. Ghi chú / lỗi phát hiện

- Hộ nào chưa có dòng `chi_tiet_thu` trong đợt (do chưa chạy "Tạo danh sách phải nộp") sẽ không xuất hiện trong thống kê "chưa nộp". Phụ thuộc phần của Nhi.
- Màn hình Thống kê thu phí chỉ mở được khi Long nối `openThongKeThu()` vào `loadView(...)`.