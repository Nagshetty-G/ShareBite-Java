package com.sharebite.controller;

import com.sharebite.service.ChatbotService;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.util.Duration;

/**
 * Chatbot drawer controller with chat bubbles, typing indicator animation,
 * quick-reply buttons, and non-blocking background HTTP calls.
 */
public class ChatbotController {
    @FXML private ScrollPane chatScroll;
    @FXML private VBox messagesBox;
    @FXML private TextField inputField;
    @FXML private Button sendButton;
    @FXML private Label modeLabel;

    private final ChatbotService chatbotService = new ChatbotService();

    @FXML
    public void initialize() {
        modeLabel.setText(chatbotService.isOnlineAiConfigured()
                ? "Online LLM Active (+ Offline FAQ Fallback)"
                : "Offline FAQ Mode (Set SHAREBITE_AI_API_KEY for Live AI)");
        addBubble("🤖 Hi! I'm ShareBite Helper. Ask me how to donate, find nearby food, or food-safety tips.", false);
    }

    @FXML public void quickDonate() { sendQuery("How do I donate surplus food?"); }
    @FXML public void quickFindFood() { sendQuery("How do I find food near me?"); }
    @FXML public void quickSafety() { sendQuery("Share food safety tips"); }

    @FXML
    public void handleSend() {
        String text = inputField.getText();
        if (text == null || text.isBlank()) return;
        inputField.clear();
        sendQuery(text.trim());
    }

    private void sendQuery(String query) {
        addBubble(query, true);
        Label typingLabel = addBubble("Typing...", false);
        Timeline typingAnim = startTypingAnimation(typingLabel);
        sendButton.setDisable(true);

        Task<String> aiTask = new Task<>() {
            @Override
            protected String call() {
                return chatbotService.ask(query);
            }
        };

        aiTask.setOnSucceeded(e -> Platform.runLater(() -> {
            typingAnim.stop();
            typingLabel.setText(aiTask.getValue());
            sendButton.setDisable(false);
            chatScroll.setVvalue(1.0);
        }));

        aiTask.setOnFailed(e -> Platform.runLater(() -> {
            typingAnim.stop();
            typingLabel.setText(chatbotService.offlineReply(query));
            sendButton.setDisable(false);
        }));

        new Thread(aiTask, "chatbot-worker").start();
    }

    private Timeline startTypingAnimation(Label label) {
        final String[] dots = {"Typing.", "Typing..", "Typing..."};
        final int[] idx = {0};
        Timeline tl = new Timeline(new KeyFrame(Duration.millis(350), e -> {
            label.setText(dots[idx[0] % dots.length]);
            idx[0]++;
        }));
        tl.setCycleCount(Timeline.INDEFINITE);
        tl.play();
        return tl;
    }

    private Label addBubble(String text, boolean isUser) {
        Label bubble = new Label(text);
        bubble.setWrapText(true);
        bubble.setMaxWidth(310);
        bubble.setStyle(isUser
                ? "-fx-background-color: #2E7D32; -fx-text-fill: white; -fx-padding: 10 14; -fx-background-radius: 14 14 2 14;"
                : "-fx-background-color: #E2E8F0; -fx-text-fill: #1E293B; -fx-padding: 10 14; -fx-background-radius: 14 14 14 2;");

        HBox row = new HBox(bubble);
        row.setAlignment(isUser ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        messagesBox.getChildren().add(row);
        Platform.runLater(() -> chatScroll.setVvalue(1.0));
        return bubble;
    }
}
