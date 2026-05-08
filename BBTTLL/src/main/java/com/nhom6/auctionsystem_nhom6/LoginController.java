package com.nhom6.auctionsystem_nhom6;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.input.KeyCode;
import org.example.service.AuthService;
import org.example.user.User;

public class LoginController {

    @FXML private TextField     usernameField;
    @FXML private PasswordField passwordField;
    @FXML private Label         errorLabel;
    @FXML private Button        loginBtn;

    // AuthService dùng chung (có thể inject qua singleton sau)
    private final AuthService authService = AppContext.getAuthService();

    @FXML
    public void initialize() {
        errorLabel.setVisible(false);

        // Nhấn Enter trong password field → login
        passwordField.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) handleLogin();
        });
    }

    @FXML
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        errorLabel.setVisible(false);

        if (username.isEmpty() || password.isEmpty()) {
            showError("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
            return;
        }

        User user = authService.login(username, password);
        if (user == null) {
            showError("Sai tên đăng nhập hoặc mật khẩu.");
            passwordField.clear();
            return;
        }

        AppContext.setCurrentUser(user);

        // Gửi lệnh LOGIN lên server
        ServerConnection conn = ServerConnection.getInstance();
        if (conn.isConnected()) {
            conn.send("LOGIN:" + username + ":" + password);
        }

        try {
            HelloApplication.showMainView();
        } catch (Exception e) {
            showError("Lỗi khi mở giao diện chính: " + e.getMessage());
            e.printStackTrace();
        }
    }

    @FXML
    private void handleRegister() {
        // TODO: mở màn hình đăng ký
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Đăng ký");
        alert.setHeaderText(null);
        alert.setContentText("Tính năng đăng ký sẽ sớm ra mắt!");
        alert.showAndWait();
    }

    private void showError(String message) {
        errorLabel.setText(message);
        errorLabel.setVisible(true);
    }
}
