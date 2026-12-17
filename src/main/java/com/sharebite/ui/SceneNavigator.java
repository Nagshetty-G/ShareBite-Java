package com.sharebite.ui;

import com.sharebite.i18n.I18nManager;
import com.sharebite.ui.animation.AnimationHelper;
import com.sharebite.util.SessionManager;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.util.Objects;

/**
 * Central JavaFX SceneNavigator supporting animated transitions,
 * runtime i18n ResourceBundle reloading, and Light/Dark theme switching.
 */
public final class SceneNavigator {
    private static Stage primaryStage;
    private static String currentFxml;

    private SceneNavigator() {}

    public static void init(Stage stage) {
        primaryStage = stage;
    }

    public static Stage getPrimaryStage() {
        return primaryStage;
    }

    public static void navigateTo(String fxmlPath) {
        currentFxml = fxmlPath;
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(SceneNavigator.class.getResource(fxmlPath)),
                    I18nManager.getBundle()
            );
            Parent loaded = loader.load();
            Parent root = fxmlPath.contains("splash") ? loaded : wrapWithFloatingAi(loaded);
            Scene scene = primaryStage.getScene();
            if (scene == null) {
                scene = new Scene(root, 1120, 720);
                primaryStage.setScene(scene);
            } else {
                scene.setRoot(root);
            }
            applyTheme(scene);
            AnimationHelper.fadeIn(root, 260);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load FXML: " + fxmlPath, e);
        }
    }

    /** Reloads the active screen immediately when language or theme changes. */
    public static void reloadCurrentScene() {
        if (currentFxml != null) {
            navigateTo(currentFxml);
        }
    }

    public static void applyTheme(Scene scene) {
        scene.getStylesheets().clear();
        scene.getStylesheets().add(Objects.requireNonNull(SceneNavigator.class.getResource("/css/base.css")).toExternalForm());
        scene.getStylesheets().add(Objects.requireNonNull(SceneNavigator.class.getResource("/css/roles.css")).toExternalForm());
        String themeCss = SessionManager.getInstance().isDarkMode()
                ? "/css/dark-theme.css"
                : "/css/light-theme.css";
        scene.getStylesheets().add(Objects.requireNonNull(SceneNavigator.class.getResource(themeCss)).toExternalForm());
    }

    public static void openModal(String fxmlPath, String title) {
        try {
            FXMLLoader loader = new FXMLLoader(
                    Objects.requireNonNull(SceneNavigator.class.getResource(fxmlPath)),
                    I18nManager.getBundle()
            );
            Parent root = loader.load();
            Stage modal = new Stage();
            modal.initOwner(primaryStage);
            modal.initModality(Modality.APPLICATION_MODAL);
            modal.setTitle(title);
            Scene scene = new Scene(root);
            applyTheme(scene);
            modal.setScene(scene);
            AnimationHelper.slideUpFade(root, 220);
            modal.show();
        } catch (IOException e) {
            throw new RuntimeException("Failed to open modal: " + fxmlPath, e);
        }
    }

    private static Parent wrapWithFloatingAi(Parent content) {
        Button fab = new Button("✦ AI");
        fab.getStyleClass().add("btn-floating-ai");
        fab.setStyle("-fx-min-width: 60; -fx-min-height: 60; -fx-max-width: 60; -fx-max-height: 60; "
                + "-fx-background-radius: 999; -fx-padding: 0; -fx-font-size: 14px; -fx-font-weight: 900;");
        fab.setTooltip(new Tooltip("Ask ShareBite AI Assistant"));
        fab.setOnAction(e -> openModal("/fxml/chatbot_drawer.fxml", "ShareBite AI Assistant"));
        AnimationHelper.attachHoverScale(fab);

        StackPane wrapper = new StackPane(content, fab);
        StackPane.setAlignment(fab, Pos.BOTTOM_RIGHT);
        StackPane.setMargin(fab, new Insets(0, 24, 24, 0));
        return wrapper;
    }
}
