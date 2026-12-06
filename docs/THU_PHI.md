# Phân hệ thu phí — Nhi

Đăng nhập kế toán và mở **Thu phí**. Ba tab quản lý khoản thu, đợt thu và thu tiền.

- Mã khoản/đợt tối đa 20 ký tự, không thay đổi khi sửa; mã trùng bị từ chối.
- Lập danh sách vệ sinh dùng khoản `VS_NAM`: 6.000 × 12 × số người `THUONG_TRU` hoặc `TAM_TRU` trong mỗi hộ.
- Số nhân khẩu và tiền phải nộp được lưu tại lúc lập danh sách. Tạo lại chỉ thêm hộ chưa có, giữ nguyên dữ liệu cũ.
- Chọn đợt, tìm mã hộ/tên chủ hộ, chọn dòng để điền mã hộ và khoản thu. Với đóng góp, nhập trực tiếp mã hộ và chọn khoản đóng góp.
- Số tiền nhập là **tiền nộp thêm**, được cộng vào tổng. Phí bắt buộc không nhận quá phần còn thiếu; đóng góp không có định mức (giới hạn lưu trữ 15 chữ số).
- Ngày nộp không ở tương lai hoặc trước lần nộp gần nhất. Người thu lấy từ tài khoản kế toán đang đăng nhập.
- Schema hiện lưu tổng tiền, ngày, người thu và ghi chú gần nhất; chưa có bảng biên lai từng lần nộp.
- Không cho đổi loại khoản thu đã phát sinh chi tiết. Các thao tác ghi đều kiểm tra quyền kế toán ở DAO.

## Kiểm thử tích hợp

`src/test/java/com/ams/dao/ThuPhiIntegrationCheck.java` là chương trình kiểm thử độc lập, chỉ chạy trên database tạm trống đã nạp `database/schema.sql`, không nạp seed data. Cung cấp `application.properties` riêng trên classpath trước `target/classes`, rồi chạy class `com.ams.dao.ThuPhiIntegrationCheck` với JDBC/HikariCP/SLF4J trên classpath.

Bao phủ: đếm đúng cư trú, công thức 144.000 VNĐ cho 2 người, tạo lặp, cộng dồn hai lần nộp, chặn nộp quá, giữ nguyên số tiền khi dân số thay đổi, đóng góp trực tiếp, khóa đổi loại đã dùng, rollback khi mã hộ sai và chặn tổ trưởng ghi dữ liệu.

## Kiểm tra giao diện thủ công

1. Kế toán mở màn hình, thêm/sửa khoản thu và đợt thu; thử mã trùng, tên rỗng, ngày kết thúc trước bắt đầu và số tiền âm.
2. Lập danh sách vệ sinh hai lần, kiểm tra lần sau thêm 0 hộ nếu dân cư không đổi.
3. Tìm mã hộ/tên chủ hộ, ghi nhận nộp một phần rồi nộp đủ. Thử nộp vượt và hủy xác nhận.
4. Ghi đóng góp cho hộ chưa có dòng trong đợt; kiểm tra tổng tiền, ngày, người thu và ghi chú.
5. Đăng nhập tổ trưởng/tổ phó: không hiện menu thu phí.
