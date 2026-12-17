package com.sharebite.controller;

import com.sharebite.model.FoodDonation;
import com.sharebite.model.User;
import com.sharebite.model.enums.DonationStatus;
import com.sharebite.service.AdminService;
import com.sharebite.ui.SceneNavigator;
import com.sharebite.ui.ToastHelper;
import com.sharebite.ui.animation.AnimationHelper;
import com.sharebite.util.CsvUtil;
import com.sharebite.util.SessionManager;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.chart.*;
import javafx.scene.control.*;
import javafx.stage.FileChooser;
import javafx.util.StringConverter;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Admin Command Center with 4-card Bento KPIs, search/filter pills,
 * custom status badges, integer-only BarChart, and Meal Impact PieChart.
 */
public class AdminDashboardController {
    @FXML private Label dashboardTitleLabel;
    @FXML private Label mealsSavedLabel;
    @FXML private Label activeDeliveriesLabel;
    @FXML private Label activeDonorsLabel;
    @FXML private Label pendingApprovalsLabel;

    @FXML private TextField userSearchField;
    @FXML private ToggleButton userAllChip;
    @FXML private ToggleButton userPendingChip;
    @FXML private ToggleButton userApprovedChip;

    @FXML private TableView<User> usersTable;
    @FXML private TableColumn<User, Number> colUserId;
    @FXML private TableColumn<User, String> colUserName;
    @FXML private TableColumn<User, String> colUserEmail;
    @FXML private TableColumn<User, String> colUserRole;
    @FXML private TableColumn<User, String> colUserStatus;

    @FXML private TextField donationSearchField;
    @FXML private ToggleButton donAllChip;
    @FXML private ToggleButton donPostedChip;
    @FXML private ToggleButton donClaimedChip;
    @FXML private ToggleButton donDeliveredChip;

    @FXML private TableView<FoodDonation> allDonationsTable;
    @FXML private TableColumn<FoodDonation, Number> colDonId;
    @FXML private TableColumn<FoodDonation, String> colDonFood;
    @FXML private TableColumn<FoodDonation, String> colDonDonor;
    @FXML private TableColumn<FoodDonation, String> colDonReceiver;
    @FXML private TableColumn<FoodDonation, Number> colDonServings;
    @FXML private TableColumn<FoodDonation, String> colDonStatus;

    @FXML private BarChart<String, Number> statusChart;
    @FXML private NumberAxis statusYAxis;
    @FXML private PieChart impactPieChart;

    private final AdminService adminService = new AdminService();
    private final List<User> allUsers = new ArrayList<>();
    private final List<FoodDonation> allDonations = new ArrayList<>();

    @FXML
    public void initialize() {
        User current = SessionManager.getInstance().getCurrentUser();
        if (current != null) {
            dashboardTitleLabel.setText(current.getDashboardTitle());
        }

        setupUserTableAndFilters();
        setupDonationTableAndFilters();
        configureIntegerYAxis();
        loadDashboardData();
    }

    private void setupUserTableAndFilters() {
        ToggleGroup ug = new ToggleGroup();
        userAllChip.setToggleGroup(ug);
        userPendingChip.setToggleGroup(ug);
        userApprovedChip.setToggleGroup(ug);
        userAllChip.setSelected(true);
        refreshChipStyles(List.of(userAllChip, userPendingChip, userApprovedChip), userAllChip);
        userSearchField.textProperty().addListener((obs, o, n) -> applyUserFilters());

        colUserId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colUserName.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getName()));
        colUserEmail.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEmail()));
        colUserRole.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getRole().getDisplayName()));
        colUserStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus()));

        colUserStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(item);
                String style = switch (item.toUpperCase()) {
                    case "APPROVED" -> "-fx-background-color: rgba(16,185,129,0.18); -fx-text-fill: #059669;";
                    case "PENDING" -> "-fx-background-color: rgba(249,115,22,0.18); -fx-text-fill: #EA580C;";
                    default -> "-fx-background-color: rgba(239,68,68,0.16); -fx-text-fill: #DC2626;";
                };
                badge.setStyle(style + " -fx-font-weight: 800; -fx-font-size: 11px; -fx-padding: 4 10; -fx-background-radius: 999;");
                setGraphic(badge);
                setText(null);
            }
        });
    }

    private void setupDonationTableAndFilters() {
        ToggleGroup dg = new ToggleGroup();
        donAllChip.setToggleGroup(dg);
        donPostedChip.setToggleGroup(dg);
        donClaimedChip.setToggleGroup(dg);
        donDeliveredChip.setToggleGroup(dg);
        donAllChip.setSelected(true);
        refreshChipStyles(List.of(donAllChip, donPostedChip, donClaimedChip, donDeliveredChip), donAllChip);
        donationSearchField.textProperty().addListener((obs, o, n) -> applyDonationFilters());

        colDonId.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getId()));
        colDonFood.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getFoodName()));
        colDonDonor.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getDonorName()));
        colDonReceiver.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getReceiverName() != null ? c.getValue().getReceiverName() : "-"));
        colDonServings.setCellValueFactory(c -> new SimpleIntegerProperty(c.getValue().getQuantityServings()));
        colDonStatus.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getStatus().getLabel()));

        colDonStatus.setCellFactory(col -> new TableCell<>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) { setGraphic(null); setText(null); return; }
                Label badge = new Label(item);
                String style = switch (item) {
                    case "Delivered", "Claimed" -> "-fx-background-color: rgba(16,185,129,0.18); -fx-text-fill: #059669;";
                    case "Posted", "Assigned", "Picked Up" -> "-fx-background-color: rgba(99,102,241,0.16); -fx-text-fill: #4F46E5;";
                    default -> "-fx-background-color: rgba(239,68,68,0.14); -fx-text-fill: #DC2626;";
                };
                badge.setStyle(style + " -fx-font-weight: 800; -fx-font-size: 11px; -fx-padding: 4 10; -fx-background-radius: 999;");
                setGraphic(badge);
                setText(null);
            }
        });
    }

    private void configureIntegerYAxis() {
        statusYAxis.setAutoRanging(false);
        statusYAxis.setLowerBound(0);
        statusYAxis.setTickUnit(1);
        statusYAxis.setMinorTickVisible(false);
        statusYAxis.setTickLabelFormatter(new StringConverter<>() {
            @Override
            public String toString(Number object) {
                return (object.doubleValue() == object.intValue()) ? String.valueOf(object.intValue()) : "";
            }
            @Override
            public Number fromString(String string) { return Integer.parseInt(string); }
        });
    }

    @FXML
    public void loadDashboardData() {
        allUsers.clear();
        allUsers.addAll(adminService.getAllUsers());
        applyUserFilters();

        allDonations.clear();
        allDonations.addAll(adminService.getAllDonations());
        applyDonationFilters();

        int mealsSaved = adminService.getTotalMealsSaved();
        int approvedUsers = adminService.getApprovedUserCount();
        int pendingCount = (int) allUsers.stream().filter(u -> "PENDING".equalsIgnoreCase(u.getStatus())).count();
        Map<DonationStatus, Integer> breakdown = adminService.getDonationStatusBreakdown();
        int activeDeliveries = breakdown.getOrDefault(DonationStatus.CLAIMED, 0)
                + breakdown.getOrDefault(DonationStatus.ASSIGNED, 0)
                + breakdown.getOrDefault(DonationStatus.PICKED_UP, 0);

        AnimationHelper.animateCountUp(mealsSavedLabel, mealsSaved, 650);
        AnimationHelper.animateCountUp(activeDeliveriesLabel, activeDeliveries, 650);
        AnimationHelper.animateCountUp(activeDonorsLabel, approvedUsers, 650);
        AnimationHelper.animateCountUp(pendingApprovalsLabel, pendingCount, 650);

        int maxCount = breakdown.values().stream().mapToInt(Integer::intValue).max().orElse(1);
        statusYAxis.setUpperBound(Math.max(2, maxCount + 1));

        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Donations");
        breakdown.forEach((status, count) -> {
            XYChart.Data<String, Number> data = new XYChart.Data<>(status.getLabel(), count);
            series.getData().add(data);
        });
        statusChart.getData().setAll(series);

        List<PieChart.Data> pieData = new ArrayList<>();
        breakdown.forEach((status, count) -> {
            if (count > 0) pieData.add(new PieChart.Data(status.getLabel() + " (" + count + ")", count));
        });
        impactPieChart.setData(FXCollections.observableArrayList(pieData));
    }

    @FXML
    public void applyUserFilters() {
        ToggleButton active = userPendingChip.isSelected() ? userPendingChip
                : userApprovedChip.isSelected() ? userApprovedChip : userAllChip;
        refreshChipStyles(List.of(userAllChip, userPendingChip, userApprovedChip), active);

        String q = userSearchField.getText() == null ? "" : userSearchField.getText().trim().toLowerCase();
        List<User> filtered = allUsers.stream()
                .filter(u -> {
                    if (active == userPendingChip) return "PENDING".equalsIgnoreCase(u.getStatus());
                    if (active == userApprovedChip) return "APPROVED".equalsIgnoreCase(u.getStatus());
                    return true;
                })
                .filter(u -> q.isEmpty() || u.getName().toLowerCase().contains(q) || u.getEmail().toLowerCase().contains(q))
                .toList();
        usersTable.setItems(FXCollections.observableArrayList(filtered));
        usersTable.refresh();
    }

    @FXML
    public void applyDonationFilters() {
        ToggleButton active = donPostedChip.isSelected() ? donPostedChip
                : donClaimedChip.isSelected() ? donClaimedChip
                : donDeliveredChip.isSelected() ? donDeliveredChip : donAllChip;
        refreshChipStyles(List.of(donAllChip, donPostedChip, donClaimedChip, donDeliveredChip), active);

        String q = donationSearchField.getText() == null ? "" : donationSearchField.getText().trim().toLowerCase();
        List<FoodDonation> filtered = allDonations.stream()
                .filter(d -> {
                    if (active == donPostedChip) return d.getStatus() == DonationStatus.POSTED;
                    if (active == donClaimedChip) return d.getStatus() == DonationStatus.CLAIMED;
                    if (active == donDeliveredChip) return d.getStatus() == DonationStatus.DELIVERED;
                    return true;
                })
                .filter(d -> q.isEmpty()
                        || (d.getFoodName() != null && d.getFoodName().toLowerCase().contains(q))
                        || (d.getDonorName() != null && d.getDonorName().toLowerCase().contains(q))
                        || (d.getReceiverName() != null && d.getReceiverName().toLowerCase().contains(q)))
                .toList();
        allDonationsTable.setItems(FXCollections.observableArrayList(filtered));
        allDonationsTable.refresh();
    }

    private void refreshChipStyles(List<ToggleButton> group, ToggleButton active) {
        for (ToggleButton btn : group) {
            btn.getStyleClass().remove("chip-btn-active");
            if (btn == active) btn.getStyleClass().add("chip-btn-active");
        }
    }

    @FXML
    public void handleApproveUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            ToastHelper.showError(SceneNavigator.getPrimaryStage(), "Please select a user row first.");
            return;
        }
        adminService.approveUser(selected.getId());
        ToastHelper.showSuccess(SceneNavigator.getPrimaryStage(), "Approved " + selected.getName());
        loadDashboardData();
    }

    @FXML
    public void handleRejectUser() {
        User selected = usersTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            ToastHelper.showError(SceneNavigator.getPrimaryStage(), "Please select a user row first.");
            return;
        }
        adminService.rejectUser(selected.getId());
        ToastHelper.showInfo(SceneNavigator.getPrimaryStage(), "Rejected " + selected.getName());
        loadDashboardData();
    }

    @FXML
    public void handleExportAllCsv() {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("sharebite-all-donations.csv");
        File file = chooser.showSaveDialog(SceneNavigator.getPrimaryStage());
        if (file != null) {
            try {
                CsvUtil.exportToCsv(allDonationsTable.getItems(), file.toPath());
                ToastHelper.showSuccess(SceneNavigator.getPrimaryStage(), "Exported " + file.getName());
            } catch (Exception e) {
                ToastHelper.showError(SceneNavigator.getPrimaryStage(), "Export failed: " + e.getMessage());
            }
        }
    }
}
