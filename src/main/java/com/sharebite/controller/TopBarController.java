package com.sharebite.controller;

import com.sharebite.i18n.I18nManager;
import com.sharebite.model.User;
import com.sharebite.model.enums.Language;
import com.sharebite.ui.SceneNavigator;
import com.sharebite.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;

/**
 * Shared TopBar controller providing runtime Language switching,
 * Dark/Light theme toggle, AI Chatbot trigger, and Logout.
 */
public class TopBarController {
    @FXML private Label userWelcomeLabel;
    @FXML private ComboBox<Language> languageCombo;
    @FXML private CheckBox darkModeCheck;
    @FXML private Button logoutBtn;

    @FXML
    public void initialize() {
        languageCombo.getItems().setAll(Language.values());
        languageCombo.setValue(I18nManager.getCurrentLanguage());
        languageCombo.setOnAction(e -> {
            Language selected = languageCombo.getValue();
            if (selected != null && selected != I18nManager.getCurrentLanguage()) {
                I18nManager.setLanguage(selected);
                SceneNavigator.reloadCurrentScene();
            }
        });

        darkModeCheck.setSelected(SessionManager.getInstance().isDarkMode());

        User user = SessionManager.getInstance().getCurrentUser();
        if (user != null) {
            userWelcomeLabel.setText("• " + user.getName() + " (" + user.getRole().getDisplayName() + ")");
            logoutBtn.setVisible(true);
            logoutBtn.setManaged(true);
        }
    }

    @FXML
    public void toggleTheme() {
        SessionManager.getInstance().setDarkMode(darkModeCheck.isSelected());
        if (SceneNavigator.getPrimaryStage().getScene() != null) {
            SceneNavigator.applyTheme(SceneNavigator.getPrimaryStage().getScene());
        }
    }

    @FXML
    public void openChatbot() {
        SceneNavigator.openModal("/fxml/chatbot_drawer.fxml", "ShareBite AI Assistant");
    }

    @FXML
    public void handleLogout() {
        SessionManager.getInstance().clearSession();
        SceneNavigator.navigateTo("/fxml/role_selection.fxml");
    }
}
