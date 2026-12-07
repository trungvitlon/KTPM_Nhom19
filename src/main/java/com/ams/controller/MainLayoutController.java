package com.ams.controller;

import com.ams.App;
import com.ams.config.SessionManager;
import com.ams.model.TaiKhoan;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;

public class MainLayoutController {
    @FXML private Label lblUserInfo;
    @FXML private Label lblRole;
    @FXML private Label lblPlaceholder;
    @FXML private StackPane contentArea;

    @FXML private Button btnHoKhau;
    @FXML private Button btnBienDoi;
    @FXML private Button btnThongKeDanSo;
    @FXML private Button btnThuPhi;
    @FXML private Button btnThongKeThu;
    @FXML private Button btnTaiKhoan;

    @FXML
    public void initialize() {
        TaiKhoan user = SessionManager.getCurrentUser();
        lblUserInfo.setText(user.getHoTen());
        lblRole.setText(SessionManager.isKeToan() ? "Kế toán" : "Ban quản lý");

        boolean isLeader = SessionManager.isToTruongOrPho();
        boolean isAccountant = SessionManager.isKeToan();

        // Phân quyền hiển thị menu
        setVisibleAndManaged(btnBienDoi, isLeader);
        setVisibleAndManaged(btnThongKeDanSo, isLeader);
        setVisibleAndManaged(btnTaiKhoan, isLeader);

        setVisibleAndManaged(btnThuPhi, isAccountant);
        setVisibleAndManaged(btnThongKeThu, isAccountant);
        // btnHoKhau hiện cho cả 2 (Kế toán xem ở chế độ chỉ đọc ở Bước 5)
    }

    private void setVisibleAndManaged(Button btn, boolean visible) {
        btn.setVisible(visible);
        btn.setManaged(visible);
    }

    private void loadView(String fxmlPath) {
        try {
            Parent view = FXMLLoader.load(getClass().getResource(fxmlPath));
            contentArea.getChildren().setAll(view);
        } catch (Exception e) {
            e.printStackTrace();
            lblPlaceholder.setText("Không thể tải màn hình: " + fxmlPath);
            contentArea.getChildren().setAll(lblPlaceholder);
        }
    }

    @FXML private void openHoKhau() { lblPlaceholder.setText("Màn hình Quản lý Hộ khẩu & Nhân khẩu (Bước 5)"); }
    @FXML private void openBienDoi() { lblPlaceholder.setText("Màn hình Biến đổi & Tạm trú/Tạm vắng (Bước 5)"); }
    @FXML private void openThongKeDanSo() { lblPlaceholder.setText("Màn hình Thống kê dân số (Bước 5)"); }
    @FXML private void openThuPhi() {
        if (SessionManager.isKeToan()) {
            for (Button button : new Button[]{btnHoKhau, btnBienDoi, btnThongKeDanSo, btnThuPhi, btnThongKeThu, btnTaiKhoan})
                button.getStyleClass().remove("nav-active");
            btnThuPhi.getStyleClass().add("nav-active");
            loadView("/com/ams/fxml/thu_phi.fxml");
        }
    }
    @FXML private void openThongKeThu() { lblPlaceholder.setText("Màn hình Thống kê thu phí (Bước 6)"); }
    @FXML private void openTaiKhoan() { lblPlaceholder.setText("Màn hình Quản lý Tài khoản & Phân quyền"); }

    @FXML
    private void handleLogout() throws Exception {
        SessionManager.clear();
        App.switchScene("/com/ams/fxml/login.fxml", "Đăng nhập hệ thống", 400, 320);
    }
}
