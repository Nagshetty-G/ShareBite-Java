package com.sharebite.ui;

import com.sharebite.model.Notification;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ListCell;
import javafx.scene.control.ListView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.time.format.DateTimeFormatter;

/**
 * Renders ListView<Notification> items as modern floating cards with badges and shadows.
 */
public final class NotificationCellHelper {
    private static final DateTimeFormatter TIME_FMT = DateTimeFormatter.ofPattern("dd MMM, hh:mm a");

    private NotificationCellHelper() {}

    public static void applyFloatingCards(ListView<Notification> listView) {
        listView.getStyleClass().add("notification-list");
        listView.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Notification item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) {
                    setText(null);
                    setGraphic(null);
                    setStyle("-fx-background-color: transparent; -fx-padding: 0;");
                    return;
                }

                HBox card = new HBox(14);
                card.setAlignment(Pos.CENTER_LEFT);
                card.getStyleClass().add("notification-card");
                card.setPadding(new Insets(14, 18, 14, 18));

                Label badge = new Label(item.isRead() ? "✓" : "!");
                badge.setStyle(item.isRead()
                        ? "-fx-background-color: rgba(148,163,184,0.22); -fx-text-fill: #64748B; -fx-font-weight: 900; -fx-min-width: 38; -fx-min-height: 38; -fx-alignment: center; -fx-background-radius: 999;"
                        : "-fx-background-color: linear-gradient(to bottom right, #10B981, #F97316); -fx-text-fill: white; -fx-font-weight: 900; -fx-min-width: 38; -fx-min-height: 38; -fx-alignment: center; -fx-background-radius: 999;");

                VBox textBox = new VBox(4);
                HBox.setHgrow(textBox, Priority.ALWAYS);

                Label title = new Label(item.getTitle());
                title.getStyleClass().add("notif-title");
                title.setStyle("-fx-font-weight: 800; -fx-font-size: 14.5px;");

                Label msg = new Label(item.getMessage());
                msg.setWrapText(true);
                msg.getStyleClass().addAll("subtitle", "notif-msg");

                textBox.getChildren().addAll(title, msg);

                Region spacer = new Region();
                HBox.setHgrow(spacer, Priority.SOMETIMES);

                VBox metaBox = new VBox(6);
                metaBox.setAlignment(Pos.CENTER_RIGHT);

                if (!item.isRead()) {
                    Label newPill = new Label("NEW");
                    newPill.setStyle("-fx-background-color: rgba(16,185,129,0.16); -fx-text-fill: #059669; -fx-font-size: 10.5px; -fx-font-weight: 800; -fx-padding: 3 10; -fx-background-radius: 999;");
                    metaBox.getChildren().add(newPill);
                }

                if (item.getCreatedAt() != null) {
                    Label time = new Label(item.getCreatedAt().format(TIME_FMT));
                    time.setStyle("-fx-font-size: 11.5px; -fx-opacity: 0.65;");
                    metaBox.getChildren().add(time);
                }

                card.getChildren().addAll(badge, textBox, spacer, metaBox);

                VBox wrapper = new VBox(card);
                wrapper.setPadding(new Insets(6, 10, 6, 10));
                wrapper.setStyle("-fx-background-color: transparent;");

                setText(null);
                setGraphic(wrapper);
                setStyle("-fx-background-color: transparent; -fx-padding: 0;");
            }
        });
    }
}
