package com.sharebite.controller;

import com.sharebite.exception.DuplicateUserException;
import com.sharebite.exception.InvalidInputException;
import com.sharebite.model.*;
import com.sharebite.model.enums.Role;
import com.sharebite.service.AuthService;
import com.sharebite.ui.SceneNavigator;
import com.sharebite.ui.ToastHelper;
import com.sharebite.util.PasswordUtil;
import com.sharebite.util.SessionManager;
import com.sharebite.util.ValidationUtil;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;

/**
 * Role-adaptive Registration screen with inline validation.
 */
public class RegisterController {
    @FXML private VBox roleBanner;
    @FXML private Label registerTitleLabel;
    @FXML private TextField nameField;
    @FXML private TextField emailField;
    @FXML private TextField phoneField;
    @FXML private PasswordField passwordField;
    @FXML private VBox orgBox;
    @FXML private TextField orgNameField;
    @FXML private ComboBox<String> categoryCombo;
    @FXML private TextField addressField;
    @FXML private VBox capacityBox;
    @FXML private TextField capacityField;
    @FXML private VBox vehicleBox;
    @FXML private ComboBox<String> vehicleCombo;
    @FXML private TextField latField;
    @FXML private TextField lngField;
    @FXML private Label errorLabel;

    private final AuthService authService = new AuthService();

    @FXML
    public void initialize() {
        Role role = SessionManager.getInstance().getSelectedRole();
        registerTitleLabel.setText("Register as " + role.getDisplayName());
        roleBanner.getStyleClass().removeAll("role-donor-banner", "role-receiver-banner", "role-delivery-banner");

        switch (role) {
            case DONOR -> {
                roleBanner.getStyleClass().add("role-donor-banner");
                categoryCombo.getItems().setAll("Restaurant", "Hotel", "Caterer", "Function Hall", "Event Organizer", "Household");
                categoryCombo.getSelectionModel().selectFirst();
            }
            case RECEIVER -> {
                roleBanner.getStyleClass().add("role-receiver-banner");
                categoryCombo.getItems().setAll("Old Age Home", "Orphanage (Anath Ashram)", "NGO", "Community Kitchen");
                categoryCombo.getSelectionModel().selectFirst();
                capacityBox.setVisible(true);
                capacityBox.setManaged(true);
            }
            case DELIVERY_PERSON -> {
                roleBanner.getStyleClass().add("role-delivery-banner");
                orgBox.setVisible(false);
                orgBox.setManaged(false);
                vehicleBox.setVisible(true);
                vehicleBox.setManaged(true);
                vehicleCombo.getItems().setAll("Two-Wheeler", "Bicycle", "Car", "Van");
                vehicleCombo.getSelectionModel().selectFirst();
            }
            default -> {}
        }
    }

    @FXML
    public void handleRegister() {
        errorLabel.setVisible(false);
        errorLabel.setManaged(false);

        Role role = SessionManager.getInstance().getSelectedRole();
        try {
            ValidationUtil.requireNonBlank(nameField.getText(), "Full Name");
            ValidationUtil.validateEmail(emailField.getText());
            ValidationUtil.validatePhone(phoneField.getText());
            ValidationUtil.validatePassword(passwordField.getText());

            double lat = ValidationUtil.parseCoordinate(latField.getText(), "Latitude", -90, 90);
            double lng = ValidationUtil.parseCoordinate(lngField.getText(), "Longitude", -180, 180);
            GeoLocation location = new GeoLocation(lat, lng);
            String hash = PasswordUtil.hashPassword(passwordField.getText());

            User newUser;
            if (role == Role.DONOR) {
                ValidationUtil.requireNonBlank(orgNameField.getText(), "Organization Name");
                ValidationUtil.requireNonBlank(addressField.getText(), "Address");
                newUser = new Donor(0, nameField.getText(), emailField.getText(), hash, phoneField.getText(),
                        "PENDING", orgNameField.getText(), categoryCombo.getValue(), addressField.getText(), location);
            } else if (role == Role.RECEIVER) {
                ValidationUtil.requireNonBlank(orgNameField.getText(), "Organization Name");
                ValidationUtil.requireNonBlank(addressField.getText(), "Address");
                int cap = ValidationUtil.parsePositiveInt(capacityField.getText(), "Capacity Servings", 10000);
                newUser = new Receiver(0, nameField.getText(), emailField.getText(), hash, phoneField.getText(),
                        "PENDING", orgNameField.getText(), categoryCombo.getValue(), cap, addressField.getText(), location);
            } else {
                newUser = new DeliveryPerson(0, nameField.getText(), emailField.getText(), hash, phoneField.getText(),
                        "PENDING", vehicleCombo.getValue(), true, location);
            }

            authService.register(newUser);
            ToastHelper.showSuccess(SceneNavigator.getPrimaryStage(),
                    "Registered! An Admin will approve your account shortly.");
            SceneNavigator.navigateTo("/fxml/login.fxml");
        } catch (InvalidInputException | DuplicateUserException e) {
            errorLabel.setText(e.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        } catch (com.sharebite.exception.DatabaseException e) {
            errorLabel.setText("Database unavailable (" + e.getMessage() + "). Start MySQL & run sql/01_schema.sql, or go Back and use Demo Login.");
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        } catch (Exception e) {
            errorLabel.setText("Registration error: " + e.getMessage());
            errorLabel.setVisible(true);
            errorLabel.setManaged(true);
        }
    }

    @FXML
    public void goBack() {
        SceneNavigator.navigateTo("/fxml/login.fxml");
    }
}
