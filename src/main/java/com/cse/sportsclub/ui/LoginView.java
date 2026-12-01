package com.cse.sportsclub.ui;

import com.cse.sportsclub.exception.AuthenticationException;
import com.cse.sportsclub.model.User;
import com.cse.sportsclub.service.AuthService;
import com.cse.sportsclub.service.ClubManager;
import com.cse.sportsclub.service.PersistenceService;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Sign-in window shown before the main application opens. */
public class LoginView {

    private final ClubManager club;
    private final PersistenceService store;
    private final AuthService authService;

    public LoginView(ClubManager club, PersistenceService store) {
        this.club = club;
        this.store = store;
        this.authService = new AuthService(club.getUsers());
    }

    public void showOn(Stage stage) {
        Label title = new Label("Sports Club");
        title.getStyleClass().add("login-title");
        Label subtitle = new Label("Management System - Fall 2026");
        subtitle.getStyleClass().add("login-subtitle");

        Label badge = new Label("CSE 331s / 339s  ·  OOP Project");
        badge.getStyleClass().add("login-badge");

        TextField username = UiKit.textField("Username  (admin / staff)");
        PasswordField password = new PasswordField();
        password.setPromptText("Password");
        password.setPrefWidth(280);

        Label error = new Label();
        error.getStyleClass().add("error-text");
        error.setWrapText(true);
        error.setMinHeight(18);

        Button signIn = new Button("Sign in");
        signIn.getStyleClass().add("button-primary");
        signIn.setMaxWidth(Double.MAX_VALUE);
        signIn.setPrefHeight(38);

        Label hint = new Label("Demo accounts:  admin / admin123   ·   staff / staff123");
        hint.getStyleClass().add("hint-text");

        Runnable attempt = () -> {
            try {
                User user = authService.login(username.getText(), password.getText());
                openMainWindow(stage, user);
            } catch (AuthenticationException ex) {
                error.setText(ex.getMessage());
                password.clear();
                password.requestFocus();
            }
        };

        signIn.setOnAction(e -> attempt.run());
        password.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                attempt.run();
            }
        });

        VBox card = new VBox(10,
                badge, title, subtitle,
                new Label(), // spacer
                UiKit.field("Username", username),
                UiKit.field("Password", password),
                error, signIn, hint);
        card.getStyleClass().add("login-card");
        card.setAlignment(Pos.CENTER_LEFT);
        card.setMaxWidth(420);

        StackPane root = new StackPane(card);
        root.getStyleClass().add("login-background");
        root.setPadding(new Insets(40));

        Scene scene = new Scene(root, 900, 600);
        scene.getStylesheets().add(stylesheet());

        stage.setTitle("Sports Club Management System - Sign in");
        stage.setScene(scene);
        stage.setMinWidth(820);
        stage.setMinHeight(560);
        stage.show();

        username.requestFocus();
    }

    private void openMainWindow(Stage stage, User user) {
        MainView main = new MainView(club, store, user, stage);
        main.showOn(stage);
    }

    static String stylesheet() {
        return LoginView.class.getResource("/styles/app.css").toExternalForm();
    }
}
