package com.sharebite.ui.animation;

import javafx.animation.*;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.util.Duration;

/**
 * Reusable JavaFX animations across ShareBite:
 * FadeTransition, TranslateTransition, ScaleTransition,
 * ParallelTransition, SequentialTransition, and Timeline count-up.
 */
public final class AnimationHelper {

    private AnimationHelper() {}

    public static void fadeIn(Node node, double millis) {
        node.setOpacity(0);
        FadeTransition ft = new FadeTransition(Duration.millis(millis), node);
        ft.setFromValue(0);
        ft.setToValue(1);
        ft.play();
    }

    public static void slideUpFade(Node node, double millis) {
        node.setOpacity(0);
        node.setTranslateY(24);
        FadeTransition ft = new FadeTransition(Duration.millis(millis), node);
        ft.setFromValue(0);
        ft.setToValue(1);

        TranslateTransition tt = new TranslateTransition(Duration.millis(millis), node);
        tt.setFromY(24);
        tt.setToY(0);

        new ParallelTransition(ft, tt).play();
    }

    public static void pulseNode(Node node) {
        ScaleTransition st = new ScaleTransition(Duration.millis(750), node);
        st.setFromX(1.0);
        st.setFromY(1.0);
        st.setToX(1.12);
        st.setToY(1.12);
        st.setAutoReverse(true);
        st.setCycleCount(Animation.INDEFINITE);
        st.play();
    }

    public static void attachHoverScale(Node node) {
        node.setOnMouseEntered(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
            st.setToX(1.03);
            st.setToY(1.03);
            st.play();
        });
        node.setOnMouseExited(e -> {
            ScaleTransition st = new ScaleTransition(Duration.millis(150), node);
            st.setToX(1.0);
            st.setToY(1.0);
            st.play();
        });
    }

    /**
     * Timeline-based count-up animation for Admin/Donor impact statistics.
     */
    public static void animateCountUp(Label label, int targetValue, int durationMs) {
        if (targetValue <= 0) {
            label.setText("0");
            return;
        }
        final int steps = 25;
        final int[] currentStep = {0};
        Timeline timeline = new Timeline(new KeyFrame(Duration.millis((double) durationMs / steps), e -> {
            currentStep[0]++;
            int val = (int) Math.round((double) targetValue * currentStep[0] / steps);
            label.setText(String.valueOf(Math.min(val, targetValue)));
        }));
        timeline.setCycleCount(steps);
        timeline.play();
    }

    public static SequentialTransition createSplashSequence(Node logo, Node tagline) {
        logo.setScaleX(0.6);
        logo.setScaleY(0.6);
        logo.setOpacity(0);
        tagline.setOpacity(0);

        ScaleTransition logoScale = new ScaleTransition(Duration.millis(800), logo);
        logoScale.setToX(1.0);
        logoScale.setToY(1.0);
        FadeTransition logoFade = new FadeTransition(Duration.millis(800), logo);
        logoFade.setToValue(1.0);
        ParallelTransition logoIn = new ParallelTransition(logoScale, logoFade);

        FadeTransition tagFade = new FadeTransition(Duration.millis(700), tagline);
        tagFade.setToValue(1.0);

        return new SequentialTransition(logoIn, tagFade);
    }
}
