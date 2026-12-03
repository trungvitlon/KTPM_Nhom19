# Hệ thống Quản lý Hộ khẩu, Nhân khẩu & Thu phí (AMS)

## Yêu cầu môi trường
- JDK 21 hoặc 25
- PostgreSQL 15/16 + pgAdmin 4
- IntelliJ IDEA (tích hợp Maven)

## Các bước cài đặt sau khi Pull code
1. Mở **pgAdmin 4**, tạo database tên `ams_db`.
2. Mở **Query Tool** trên `ams_db` và chạy `database/schema.sql`, sau đó chạy tiếp `database/seed_data.sql` để có dữ liệu mẫu test.
3. Copy file `src/main/resources/application.properties.example` thành `src/main/resources/application.properties` và điền mật khẩu `postgres` của máy bạn.
4. Mở thư mục dự án bằng IntelliJ IDEA → chuột phải `pom.xml` → **Maven → Reload Project**.
5. Chạy file `src/main/java/com/ams/Launcher.java`.

## Tài khoản đăng nhập mặc định
- Tổ trưởng: `totruong` / `123456`
- Kế toán: `ketoan` / `123456`

## Quy ước Git
- Không code trực tiếp trên `main`. Tạo nhánh riêng theo phân hệ:
    - `feat/ho-khau`
    - `feat/nhan-khau`
    - `feat/thu-phi`
    - `feat/thong-ke-bao-cao`