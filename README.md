# Hệ thống Quản lý Hộ khẩu, Nhân khẩu & Thu phí (AMS)

## Yêu cầu môi trường
- JDK 21 hoặc 25
- IntelliJ IDEA (tích hợp Maven)
- Kết nối Internet (dùng chung Database PostgreSQL trên Neon)

## Các bước cài đặt sau khi Pull code
1. Copy file `src/main/resources/application.properties.example` thành `src/main/resources/application.properties`.
2. Dán thông tin `db.url`, `db.username`, `db.password` (Neon PostgreSQL) vào file `application.properties` vừa tạo.
3. Mở thư mục dự án bằng IntelliJ IDEA → chuột phải `pom.xml` → **Maven → Reload Project**.
4. Chạy file `src/main/java/com/ams/Launcher.java`.

## Tài khoản đăng nhập mặc định
- Tổ trưởng: `totruong` / `123456`
- Kế toán: `ketoan` / `123456`

## Quy ước Git
- Không code trực tiếp trên `main`. Tạo nhánh riêng theo phân hệ:
    - `feat/ho-khau`
    - `feat/nhan-khau`
    - `feat/thu-phi`
    - `feat/thong-ke-bao-cao`