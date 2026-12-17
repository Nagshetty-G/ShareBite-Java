package com.sharebite.controller;

import com.sharebite.exception.AuthenticationException;
import com.sharebite.exception.DatabaseException;
import com.sharebite.exception.InvalidInputException;
import com.sharebite.model.User;
import com.sharebite.model.enums.Role;
import com.sharebite.service.AuthService;
import com.sharebite.ui.SceneNavigator;
import com.sharebite.ui.ToastHelper;
import com.sharebite.util.DemoDataStore;
import com.sharebite.util.SessionManager;
import com.sharebite.util.ValidationUtil;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Role-adaptive Login screen controller with background Task authentication
 * so the JavaFX GUI never freezes.
 */
public class LoginController {
    @FXML private VBox roleBanner;
    @FXML private Label roleTitleLabel;
    @FXML private Label roleSubtitleLabel;
    @FXML private TextField emailField;
    @FXML private PasswordField passwordField;
    @FXML private Label errorLabel;
    @FXML private Button loginButton;
    @FXML private ProgressIndicator loadingSpinner;
    @FXML private Hyperlink registerLink;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        Role role = SessionManager.getInstance().getSelectedRole();
        roleTitleLabel.setText(role.getDisplayName() + " Login");
        roleBanner.getStyleClass().removeAll("role-donor-banner", "role-receiver-banner", "role-delivery-banner", "role-admin-banner");
        switch (role) {
            case DONOR -> roleBanner.getStyleClass().add("role-donor-banner");
            case RECEIVER -> roleBanner.getStyleClass().add("role-receiver-banner");
            case DELIVERY_PERSON -> roleBanner.getStyleClass().add("role-delivery-banner");
            case ADMIN -> {
                roleBanner.getStyleClass().add("role-admin-banner");
                registerLink.setVisible(false);
            }
        }
    }

    @FXML
    public void handleLogin() {
        clearError();
        String email = emailField.getText();
        String password = passwordField.getText();
        Role role = SessionManager.getInstance().getSelectedRole();

        try {
            ValidationUtil.validateEmail(email);
            ValidationUtil.validatePassword(password);
        } catch (InvalidInputException e) {
            showError(e.getMessage());
            return;
        }

        setLoading(true);
        Task<User> loginTask = new Task<>() {
            @Override
            protected User call() throws Exception {
                return authService.login(email, password, role);
            }
        };

        loginTask.setOnSucceeded(e -> {
            setLoading(false);
            User user = loginTask.getValue();
            SessionManager.getInstance().setCurrentUser(user);
            ToastHelper.showSuccess(SceneNavigator.getPrimaryStage(), "Welcome, " + user.getName() + "!");
            SceneNavigator.navigateTo(user.getRole().getDashboardFxml());
        });

        loginTask.setOnFailed(e -> {
            setLoading(false);
            Throwable ex = loginTask.getException();
            if (ex instanceof AuthenticationException) {
                showError(ex.getMessage());
            } else {
                showError("Login failed: " + (ex != null ? ex.getMessage() : "Unknown error"));
            }
        });

        new Thread(loginTask, "login-worker").start();
    }

    @FXML
    public void handleDemoLogin() {
        Role role = SessionManager.getInstance().getSelectedRole();
        User demoUser = DemoDataStore.getDemoUserForRole(role);
        emailField.setText(demoUser.getEmail());
        passwordField.setText("ShareBite@123");

        clearError();
        setLoading(true);
        Task<User> task = new Task<>() {
            @Override
            protected User call() throws Exception {
                try {
                    SessionManager.getInstance().setDemoMode(false);
                    return authService.login(demoUser.getEmail(), "ShareBite@123", role);
                } catch (DatabaseException | AuthenticationException ex) {
                    // Fallback to in-memory DemoDataStore if MySQL is not running or not seeded
                    SessionManager.getInstance().setDemoMode(true);
                    return demoUser;
                }
            }
        };
        task.setOnSucceeded(e -> {
            setLoading(false);
            User user = task.getValue();
            SessionManager.getInstance().setCurrentUser(user);
            String note = SessionManager.getInstance().isDemoMode()
                    ? "Demo Mode active (MySQL offline): " + user.getName()
                    : "Welcome, " + user.getName() + "!";
            ToastHelper.showSuccess(SceneNavigator.getPrimaryStage(), note);
            SceneNavigator.navigateTo(user.getRole().getDashboardFxml());
        });
        task.setOnFailed(e -> setLoading(false));
        new Thread(task, "demo-login-worker").start();
    }

    @FXML
    public void goToRegister() {
        SceneNavigator.navigateTo("/fxml/register.fxml");
    }

    @FXML
    public void goBack() {
        SceneNavigator.navigateTo("/fxml/role_selection.fxml");
    }

    private void setLoading(boolean loading) {
        loginButton.setDisable(loading);
        loadingSpinner.setVisible(loading);
        loadingSpinner.setManaged(loading);
    }

    private void showError(String msg) {
        errorLabel.setText(msg);
        errorLabel.setVisible(true);
        errorLabel.setManaged(true);
    }

    private void clearError() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);
    }
}
