package com.organdonor;

import com.organdonor.config.ServiceLocator;
import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class MainApp extends Application {

    private static final Logger log = LoggerFactory.getLogger(MainApp.class);

    @Override
    public void start(Stage primaryStage) {
        log.info("Starting Organ Donor Accounting System...");
        showLoginWindow(primaryStage);
    }

    private void showLoginWindow(Stage primaryStage) {
        Stage loginStage = new Stage();
        loginStage.setTitle("МІС — Вхід до системи");
        loginStage.setResizable(false);

        
        VBox leftPanel = new VBox(20);
        leftPanel.setPrefWidth(260);
        leftPanel.setAlignment(Pos.CENTER);
        leftPanel.setPadding(new Insets(40, 30, 40, 30));
        leftPanel.setStyle("-fx-background-color: #003d7a;");

        Label icon = new Label("🏥");
        icon.setStyle("-fx-font-size: 52px;");

        Label sysName = new Label("МІС");
        sysName.setStyle("-fx-font-size: 36px; -fx-font-weight: bold; -fx-text-fill: #ffffff;");

        Label sysSubtitle = new Label("Медична інформаційна\nсистема");
        sysSubtitle.setStyle("-fx-font-size: 13px; -fx-text-fill: #90bce0; -fx-text-alignment: center;");
        sysSubtitle.setAlignment(Pos.CENTER);

        
        Pane divider = new Pane();
        divider.setStyle("-fx-background-color: #1a5fa8; -fx-pref-height: 1; -fx-max-width: 160;");

        Label moduleLabel = new Label("Модуль обліку\nдонорів органів");
        moduleLabel.setStyle("-fx-font-size: 12px; -fx-text-fill: #7aaed0; -fx-text-alignment: center;");
        moduleLabel.setAlignment(Pos.CENTER);

        Label version = new Label("v1.0.0  •  2026");
        version.setStyle("-fx-font-size: 10px; -fx-text-fill: #4a7a9a;");

        leftPanel.getChildren().addAll(icon, sysName, sysSubtitle, divider, moduleLabel, version);

        
        VBox rightPanel = new VBox(0);
        rightPanel.setPrefWidth(340);
        rightPanel.setStyle("-fx-background-color: #f8fafc;");
        rightPanel.setAlignment(Pos.CENTER);

        
        VBox formHeader = new VBox(4);
        formHeader.setPadding(new Insets(32, 32, 24, 32));
        formHeader.setStyle("-fx-background-color: #ffffff; -fx-border-color: #d0dce8; -fx-border-width: 0 0 1 0;");
        Label loginTitle = new Label("Вхід до системи");
        loginTitle.setStyle("-fx-font-size: 20px; -fx-font-weight: bold; -fx-text-fill: #003d7a;");
        Label loginSubtitle = new Label("Введіть ваші облікові дані");
        loginSubtitle.setStyle("-fx-font-size: 12px; -fx-text-fill: #7a9ab8;");
        formHeader.getChildren().addAll(loginTitle, loginSubtitle);

        
        VBox formBody = new VBox(12);
        formBody.setPadding(new Insets(24, 32, 24, 32));
        formBody.setStyle("-fx-background-color: #ffffff;");

        Label userLabel = new Label("Логін");
        userLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #4a6a8a;");

        TextField usernameField = new TextField();
        usernameField.setPromptText("Введіть логін");
        usernameField.setPrefHeight(38);
        usernameField.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #b0c4d8;" +
                "-fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 6 10 6 10;");

        Label passLabel = new Label("Пароль");
        passLabel.setStyle("-fx-font-size: 11px; -fx-font-weight: bold; -fx-text-fill: #4a6a8a;");

        PasswordField passwordField = new PasswordField();
        passwordField.setPromptText("Введіть пароль");
        passwordField.setPrefHeight(38);
        passwordField.setStyle("-fx-background-color: #f8fafc; -fx-border-color: #b0c4d8;" +
                "-fx-border-radius: 3; -fx-background-radius: 3; -fx-padding: 6 10 6 10;");

        Label errorLabel = new Label();
        errorLabel.setStyle("-fx-text-fill: #c0392b; -fx-font-size: 12px; -fx-font-weight: bold;");
        errorLabel.setVisible(false);
        errorLabel.setWrapText(true);

        Button loginButton = new Button("Увійти до системи");
        loginButton.setMaxWidth(Double.MAX_VALUE);
        loginButton.setPrefHeight(40);
        loginButton.setStyle("-fx-background-color: #1a6fc4; -fx-text-fill: white;" +
                "-fx-font-weight: bold; -fx-font-size: 13px; -fx-background-radius: 3; -fx-cursor: hand;");

        formBody.getChildren().addAll(userLabel, usernameField, passLabel, passwordField, errorLabel, loginButton);

        
        HBox hint = new HBox();
        hint.setPadding(new Insets(12, 32, 20, 32));
        hint.setStyle("-fx-background-color: #f0f4f8; -fx-border-color: #d0dce8; -fx-border-width: 1 0 0 0;");
        Label hintLabel = new Label("💡  Тест: admin / admin123");
        hintLabel.setStyle("-fx-font-size: 11px; -fx-text-fill: #7a9ab8;");
        hint.getChildren().add(hintLabel);

        rightPanel.getChildren().addAll(formHeader, formBody, hint);

        
        Runnable doLogin = () -> {
            String u = usernameField.getText().trim();
            String p = passwordField.getText();
            if (u.isEmpty() || p.isEmpty()) {
                errorLabel.setText("⚠  Заповніть усі поля");
                errorLabel.setVisible(true);
                return;
            }
            var userOpt = ServiceLocator.getInstance().getAuthService().login(u, p);
            if (userOpt.isPresent()) {
                loginStage.close();
                showMainWindow(primaryStage, userOpt.get().getUsername());
            } else {
                errorLabel.setText("⚠  Невірний логін або пароль");
                errorLabel.setVisible(true);
                passwordField.clear();
                passwordField.requestFocus();
            }
        };

        loginButton.setOnAction(e -> doLogin.run());
        passwordField.setOnAction(e -> doLogin.run());

        
        HBox root = new HBox(leftPanel, rightPanel);

        String css = getClass().getResource("/css/styles.css") != null
                ? getClass().getResource("/css/styles.css").toExternalForm() : "";

        Scene scene = new Scene(root, 600, 420);
        if (!css.isEmpty()) scene.getStylesheets().add(css);

        loginStage.setScene(scene);
        loginStage.show();
    }

    private void showMainWindow(Stage primaryStage, String username) {
        primaryStage.setTitle("МІС — Система обліку донорів органів");
        primaryStage.setMinWidth(1100);
        primaryStage.setMinHeight(680);

        com.organdonor.presentation.view.MainView mainView =
                new com.organdonor.presentation.view.MainView(primaryStage, username);

        Scene scene = new Scene(mainView.getRoot(), 1280, 780);
        String css = getClass().getResource("/css/styles.css") != null
                ? getClass().getResource("/css/styles.css").toExternalForm() : "";
        if (!css.isEmpty()) scene.getStylesheets().add(css);

        primaryStage.setScene(scene);
        primaryStage.show();
    }

    @Override
    public void stop() {
        log.info("Application stopping...");
        ServiceLocator.getInstance().shutdown();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
