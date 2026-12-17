package com.sharebite.controller;

import com.sharebite.ui.SceneNavigator;
import com.sharebite.ui.animation.AnimationHelper;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.animation.Timeline;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.ProgressBar;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Animated 3.5-second intro splash screen with ShareBite logo,
 * plate/heart pulse animation, tagline, and Skip button.
 */
public class SplashController {
    @FXML private VBox logoContainer;
    @FXML private Label plateHeartIcon;
    @FXML private Label taglineLabel;
    @FXML private ProgressBar loadingBar;

    private PauseTransition autoAdvance;

    @FXML
    public void initialize() {
        SequentialTransition seq = AnimationHelper.createSplashSequence(logoContainer, taglineLabel);
        seq.play();
        AnimationHelper.pulseNode(plateHeartIcon);

        Timeline barFill = new Timeline(
                new KeyFrame(Duration.ZERO, new KeyValue(loadingBar.progressProperty(), 0)),
                new KeyFrame(Duration.seconds(3.5), new KeyValue(loadingBar.progressProperty(), 1))
        );
        barFill.play();

        autoAdvance = new PauseTransition(Duration.seconds(3.6));
        autoAdvance.setOnFinished(e -> goToRoleSelection());
        autoAdvance.play();
    }

    @FXML
    public void handleSkip() {
        if (autoAdvance != null) {
            autoAdvance.stop();
        }
        goToRoleSelection();
    }

    private void goToRoleSelection() {
        SceneNavigator.navigateTo("/fxml/role_selection.fxml");
    }
}
