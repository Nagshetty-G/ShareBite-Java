package com.sharebite;

import com.sharebite.service.ExpirySchedulerService;
import com.sharebite.ui.SceneNavigator;
import javafx.application.Application;
import javafx.scene.text.Font;
import javafx.stage.Stage;

import java.io.InputStream;

/**
 * Main JavaFX Entry Point for ShareBite.
 */
public class MainApp extends Application {

    @Override
    public void start(Stage primaryStage) {
        loadBundledFonts();
        primaryStage.setTitle("ShareBite — Share a Bite, Share Hope");
        primaryStage.setMinWidth(980);
        primaryStage.setMinHeight(660);

        SceneNavigator.init(primaryStage);
        SceneNavigator.navigateTo("/fxml/splash.fxml");
        primaryStage.show();

        // Start background auto-expiry scheduler
        ExpirySchedulerService.getInstance().start();
    }

    @Override
    public void stop() {
        ExpirySchedulerService.getInstance().stop();
    }

    private void loadBundledFonts() {
        String[] fontFiles = {
                "/fonts/NotoSans-Regular.ttf",
                "/fonts/NotoSansDevanagari-Regular.ttf",
                "/fonts/NotoSansKannada-Regular.ttf",
                "/fonts/NotoSansTelugu-Regular.ttf",
                "/fonts/NotoSansTamil-Regular.ttf"
        };
        for (String path : fontFiles) {
            try (InputStream is = getClass().getResourceAsStream(path)) {
                if (is != null) {
                    Font.loadFont(is, 14);
                }
            } catch (Exception ignored) {
                // Falls back gracefully to OS fonts (e.g., Nirmala UI on Windows)
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
