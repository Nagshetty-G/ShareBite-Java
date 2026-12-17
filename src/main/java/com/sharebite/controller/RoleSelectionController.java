package com.sharebite.controller;

import com.sharebite.model.enums.Role;
import com.sharebite.ui.SceneNavigator;
import com.sharebite.ui.animation.AnimationHelper;
import com.sharebite.util.SessionManager;
import javafx.fxml.FXML;
import javafx.scene.layout.VBox;

/**
 * Role selection screen with animated hover cards for Donor, Receiver, Delivery Person, and Admin.
 */
public class RoleSelectionController {
    @FXML private VBox donorCard;
    @FXML private VBox receiverCard;
    @FXML private VBox deliveryCard;
    @FXML private VBox adminCard;

    @FXML
    public void initialize() {
        AnimationHelper.attachHoverScale(donorCard);
        AnimationHelper.attachHoverScale(receiverCard);
        AnimationHelper.attachHoverScale(deliveryCard);
        AnimationHelper.attachHoverScale(adminCard);

        AnimationHelper.slideUpFade(donorCard, 300);
        AnimationHelper.slideUpFade(receiverCard, 360);
        AnimationHelper.slideUpFade(deliveryCard, 420);
        AnimationHelper.slideUpFade(adminCard, 480);
    }

    @FXML public void selectDonor() { openLoginFor(Role.DONOR); }
    @FXML public void selectReceiver() { openLoginFor(Role.RECEIVER); }
    @FXML public void selectDelivery() { openLoginFor(Role.DELIVERY_PERSON); }
    @FXML public void selectAdmin() { openLoginFor(Role.ADMIN); }

    @FXML
    public void openChatbot() {
        SceneNavigator.openModal("/fxml/chatbot_drawer.fxml", "ShareBite AI Assistant");
    }

    private void openLoginFor(Role role) {
        SessionManager.getInstance().setSelectedRole(role);
        SceneNavigator.navigateTo("/fxml/login.fxml");
    }
}
