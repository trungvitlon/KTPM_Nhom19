package com.ams.controller;

import com.ams.App;
import com.ams.config.SessionManager;
import com.ams.dao.TaiKhoanDAO;
import com.ams.model.TaiKhoan;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class LoginController {
    @FXML private TextField txtUsername;
    @FXML private PasswordField txtPassword;
    @FXML private Label lblError;

    private final TaiKhoanDAO taiKhoanDAO = new TaiKhoanDAO();

    @FXML
    public void initialize() {
        taiKhoanDAO.seedDefaultAccountsIfEmpty();
    }

    @FXML
    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = txtPassword.getText();

        if (user.isEmpty() || pass.isEmpty()) {
            lblError.setText("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            return;
        }

        try {
            TaiKhoan tk = taiKhoanDAO.login(user, pass);
            if (tk == null) {
                lblError.setText("Sai tài khoản, mật khẩu hoặc tài khoản đã bị khóa.");
                return;
            }
            SessionManager.setCurrentUser(tk);
            App.switchScene("/com/ams/fxml/main_layout.fxml", "Quản lý Hộ khẩu & Thu phí", 1100, 700);
        } catch (Exception e) {
            lblError.setText("Lỗi hệ thống: " + e.getMessage());
        }
    }
}