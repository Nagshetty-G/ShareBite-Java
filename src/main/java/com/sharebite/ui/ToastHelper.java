package com.sharebite.ui;

import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.stage.Popup;
import javafx.stage.Stage;
import javafx.util.Duration;

/**
 * Displays non-blocking animated toast messages on the active JavaFX Stage.
 */
public final class ToastHelper {

    private ToastHelper() {}

    public static void showSuccess(Stage owner, String message) {
        show(owner, "✅ " + message, "#2E7D32");
    }

    public static void showError(Stage owner, String message) {
        show(owner, "⚠️ " + message, "#C62828");
    }

    public static void showInfo(Stage owner, String message) {
        show(owner, "ℹ️ " + message, "#1565C0");
    }

    private static void show(Stage owner, String text, String bgColor) {
        if (owner == null) return;
        Popup popup = new Popup();
        Label label = new Label(text);
        label.getStyleClass().add("toast-box");
        label.setStyle("-fx-background-color: " + bgColor + "; -fx-text-fill: white; "
                + "-fx-padding: 12 20; -fx-background-radius: 10; -fx-font-weight: bold;");

        StackPane box = new StackPane(label);
        box.setAlignment(Pos.CENTER);
        popup.getContent().add(box);
        popup.setAutoHide(true);
        popup.show(owner, owner.getX() + owner.getWidth() / 2 - 150, owner.getY() + owner.getHeight() - 90);

        FadeTransition fadeIn = new FadeTransition(Duration.millis(200), box);
        fadeIn.setFromValue(0);
        fadeIn.setToValue(1);

        PauseTransition stay = new PauseTransition(Duration.seconds(2.4));

        FadeTransition fadeOut = new FadeTransition(Duration.millis(350), box);
        fadeOut.setFromValue(1);
        fadeOut.setToValue(0);
        fadeOut.setOnFinished(e -> popup.hide());

        new SequentialTransition(fadeIn, stay, fadeOut).play();
    }
}
