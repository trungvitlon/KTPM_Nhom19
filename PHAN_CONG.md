# BẢNG PHÂN CÔNG VIỆC NHÓM (5 THÀNH VIÊN)
**Dự án:** Hệ thống Quản lý Hộ khẩu, Nhân khẩu & Thu phí – Đóng góp (AMS)  
**Công nghệ:** JavaFX (JDK 25) + PostgreSQL (JDBC / HikariCP)  
**Kiến trúc:** MVC + DAO (`model` – `dao` – `controller` – `fxml`)
> ### ⏰ DEADLINE HOÀN THÀNH: **09/12/2026**
> - **Hạn cuối đẩy code & tạo Merge Request:** **23:59 ngày 09/12/2026**
> - **Mục tiêu:** Các thành viên hoàn thiện đầy đủ phần chức năng được giao trên nhánh `feat/*` của mình, test chạy ổn định với Neon PostgreSQL và tạo Merge Request để Team Lead kiểm tra, gộp code.
---

## 1. Bảng tổng hợp phân chia công việc

| STT | Thành viên               | Nhánh Git | Phân hệ phụ trách | Các file chính cần thực hiện |
| :-: |:-------------------------| :--- | :--- | :--- |
| **1** | **Thành viên 1 (Long)**  | `main`, `dev`, `feat/tai-khoan` | Khung hệ thống, CSDL, Đăng nhập, Phân quyền & Quản lý Tài khoản | `schema.sql`, `DatabaseConfig.java`, `SessionManager.java`, `LoginController`, `MainLayoutController`, `TaiKhoanDAO`, `TaiKhoanController`, `tai_khoan.fxml`, `com.ams.util.*` |
| **2** | **Thành viên 2 (Trang)** | `feat/ho-khau` | Quản lý Sổ hộ khẩu & Thành viên trong hộ | `HoKhauDAO.java`, `HoKhauController.java`, `ho_khau.fxml` |
| **3** | **Thành viên 3 (Việt)**  | `feat/nhan-khau` | Quản lý Nhân khẩu, Tạm trú/Tạm vắng, Lịch sử biến đổi & Thống kê dân số | `NhanKhauDAO.java`, `NhanKhauController.java`, `nhan_khau.fxml`, `ThongKeDanSoDAO.java`, `ThongKeDanSoController.java`, `thong_ke_dan_so.fxml` |
| **4** | **Thành viên 4 (Nhi)**   | `feat/thu-phi` | Quản lý Khoản thu, Đợt thu & Ghi nhận nộp tiền của hộ dân | `KhoanThuDAO.java`, `DotThuDAO.java`, `ChiTietThuDAO.java`, `ThuPhiController.java`, `thu_phi.fxml` |
| **5** | **Thành viên 5 (Hương)** | `feat/thong-ke-bao-cao` | Thống kê thu phí, Tra cứu chi tiết theo hộ, Xuất báo cáo & Kiểm thử | `ThongKeThuDAO.java`, `ThongKeThuController.java`, `thong_ke_thu.fxml`, `style.css`, Tài liệu Test Case |

---

## 2. Mô tả chi tiết công việc từng thành viên

### Thành viên 1: Team Lead – Kiến trúc Core, Đăng nhập & Phân quyền
- **Cơ sở dữ liệu & Khung dự án:**
    - Thiết kế và chuẩn hóa script database/schema.sql (8 bảng) cùng dữ liệu mẫu, triển khai lên Neon PostgreSQL dùng chung cho cả nhóm.
    - Cấu hình Maven (`pom.xml`), kết nối PostgreSQL qua HikariCP (`DatabaseConfig.java`), quản lý phiên đăng nhập (`SessionManager.java`).
    - Tạo sẵn 8 lớp `Model` dùng chung trong `com.ams.model` để cả nhóm sử dụng thống nhất.
- **Đăng nhập & Khung giao diện chính:**
    - Xây dựng `login.fxml` & `LoginController.java` (xác thực mật khẩu mã hóa `BCrypt`).
    - Xây dựng `main_layout.fxml` & `MainLayoutController.java`: tự động ẩn/hiện menu theo vai trò (`TO_TRUONG`, `TO_PHO`, `KE_TOAN`).
- **Quản lý Tài khoản & Phân quyền (chỉ dành cho Tổ trưởng / Tổ phó):**
    - Xem danh sách tài khoản, thêm tài khoản mới, đổi vai trò, khóa/mở khóa tài khoản, đặt lại mật khẩu.
    - Chặn tự khóa hoặc tự hạ quyền tài khoản đang đăng nhập.
- **Điều phối Git & Tiện ích chung:**
    - Viết các lớp tiện ích dùng chung (`AlertUtil`, `FormatUtil`).
    - Duyệt Merge Request từ các nhánh `feat/*` vào `dev`/`main`, kiểm thử chéo và đóng gói sản phẩm.

---

### Thành viên 2: Phân hệ Quản lý Hộ khẩu
- **Quản lý danh sách Hộ khẩu:**
    - Hiển thị danh sách hộ khẩu gồm: số hộ khẩu (`ma_ho`), họ tên chủ hộ, địa chỉ đầy đủ (`so_nha`, `duong_pho`, `phuong_xa`, `quan_huyen`), số lượng nhân khẩu hiện tại và ngày lập.
    - Tìm kiếm / truy vấn nhanh theo số hộ khẩu, tên chủ hộ hoặc địa chỉ.
- **Thao tác nghiệp vụ Hộ khẩu:**
    - Thêm hộ khẩu mới và chỉnh sửa thông tin địa chỉ hộ khẩu (có kiểm tra dữ liệu rỗng và trùng mã hộ).
    - Chọn một hộ khẩu để xem danh sách các thành viên đang cư trú trong hộ.
    - **Đổi chủ hộ:** Chọn nhân khẩu mới làm chủ hộ, cập nhật `quan_he_chu_ho` và ghi lịch sử vào bảng `bien_doi_nhan_khau` (`DOI_CHU_HO`).
    - **Tách hộ:** Tạo sổ hộ khẩu mới, chọn các thành viên tách sang hộ mới, chỉ định chủ hộ mới và ghi lịch sử `TACH_HO` trong cùng một Transaction.
- **Phân quyền:**
    - Khi đăng nhập bằng tài khoản `KE_TOAN`, màn hình tự động chuyển sang chế độ **chỉ xem** (ẩn các nút Thêm, Sửa, Đổi chủ hộ, Tách hộ).

---

### Thành viên 3: Phân hệ Quản lý Nhân khẩu, Biến đổi & Thống kê dân số
- **Quản lý Nhân khẩu:**
    - Hiển thị và tìm kiếm nhân khẩu theo nhiều tiêu chí (mã nhân khẩu, họ tên, số CMND/CCCD, số hộ khẩu, trạng thái cư trú).
    - Thêm mới và cập nhật đầy đủ thông tin nhân thân: họ tên, bí danh, ngày sinh, giới tính, nơi sinh, nguyên quán, dân tộc, nghề nghiệp, nơi làm việc, CMND/CCCD (ngày cấp, nơi cấp), nơi thường trú trước khi chuyển đến, quan hệ với chủ hộ.
    - Xử lý biến đổi **Chuyển đi / Qua đời**: cập nhật `trang_thai` (`CHUYEN_DI`, `QUA_DOI`), giữ nguyên dữ liệu lịch sử và ghi nhận vào `bien_doi_nhan_khau`.
- **Quản lý Tạm trú / Tạm vắng & Lịch sử biến đổi:**
    - Đăng ký và theo dõi danh sách tạm trú / tạm vắng (`tam_tru_vang`: loại hình, ngày bắt đầu, ngày kết thúc, địa chỉ tạm, lý do).
    - Tra cứu nhật ký biến đổi nhân khẩu theo khoảng thời gian (`bien_doi_nhan_khau`).
- **Thống kê dân số:**
    - Thống kê số lượng nhân khẩu đang cư trú theo **Giới tính**, theo **Nhóm tuổi** (mầm non, học sinh, lao động, cao tuổi) và theo **Trạng thái cư trú**.

---

### Thành viên 4: Phân hệ Quản lý Khoản thu, Đợt thu & Ghi nhận Thu phí
- **Quản lý Danh mục Khoản thu (`khoan_thu`):**
    - Quản lý các khoản thu **bắt buộc** (mặc định phí vệ sinh `6.000 VNĐ / tháng / nhân khẩu`) và các khoản **đóng góp tự nguyện** (ủng hộ 27/07, Tết thiếu nhi, Vì người nghèo...).
- **Quản lý Đợt thu (`dot_thu`) & Tự động lập danh sách thu:**
    - Tạo mới, chỉnh sửa thông tin đợt thu (tên đợt, năm thu, ngày bắt đầu, hạn nộp).
    - Chức năng **Tạo danh sách phải nộp tự động** cho đợt thu phí vệ sinh: tự động đếm số nhân khẩu hiện đang cư trú (`THUONG_TRU`, `TAM_TRU`) của từng hộ và tính $\text{Số tiền phải nộp} = 6.000 \times 12 \times \text{Số nhân khẩu}$, lưu vào `chi_tiet_thu`.
- **Ghi nhận thu phí & đóng góp (`chi_tiet_thu`):**
    - Tìm kiếm hộ gia đình trong đợt thu, nhập số tiền đã nộp, ngày nộp, ghi chú và lưu `nguoi_thu` là tài khoản kế toán đang đăng nhập.
    - Đối với các khoản đóng góp tự nguyện, cho phép kế toán ghi nhận trực tiếp số tiền hộ dân ủng hộ không giới hạn định mức.

---

### Thành viên 5: Phân hệ Thống kê Thu phí, Tra cứu theo hộ, Báo cáo & Kiểm thử
- **Thống kê thu phí theo Đợt thu:**
    - Chọn một đợt thu để xem: tổng số tiền đã thu, tổng số tiền còn thiếu (đối với phí bắt buộc), tổng số hộ đã nộp và danh sách các hộ chưa nộp.
- **Tra cứu chi tiết theo Hộ gia đình:**
    - Chọn hoặc tìm một hộ khẩu cụ thể để xem toàn bộ lịch sử các khoản phí vệ sinh và các đợt đóng góp tự nguyện mà hộ đó đã nộp.
- **Xuất báo cáo & Đồng bộ giao diện:**
    - Xuất danh sách thu phí / báo cáo thống kê theo đợt ra file **Excel (`.xlsx`)** bằng thư viện Apache POI.
    - Xây dựng file `style.css` dùng chung để đồng bộ màu sắc, font chữ, bảng biểu cho toàn bộ ứng dụng.
- **Kiểm thử toàn hệ thống (QA):**
    - Viết bộ Test Case kiểm tra các luồng nghiệp vụ chính, đặc biệt là tính đúng đắn của công thức phí vệ sinh khi số nhân khẩu thay đổi và phân quyền giữa `TO_TRUONG` với `KE_TOAN`.

---

## 3. Quy ước làm việc trên GitLab
1. Pull code mới nhất từ `main` trước khi bắt đầu:
   ```bash
   git checkout main
   git pull origin main
   git checkout -b feat/<ten-phan-he>
   ```
2. Không sửa trực tiếp các file thuộc phân hệ của thành viên khác.
3. Khi hoàn thành chức năng, commit và push nhánh của mình lên GitLab, sau đó tạo **Merge Request** vào nhánh `dev` (hoặc `main`) để Team Lead kiểm tra và gộp code.