package com.sharebite.controller;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.sharebite.dao.DonationDao;
import com.sharebite.exception.InvalidInputException;
import com.sharebite.model.FoodDonation;
import com.sharebite.model.GeoLocation;
import com.sharebite.ui.ToastHelper;
import com.sharebite.util.SessionManager;
import com.sharebite.util.ValidationUtil;
import javafx.application.Platform;
import javafx.concurrent.Task;
import javafx.concurrent.Worker;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.web.WebEngine;
import javafx.scene.web.WebView;
import javafx.stage.Stage;
import netscape.javascript.JSObject;

import java.awt.Desktop;
import java.net.URI;
import java.net.URL;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.List;
import java.util.function.Consumer;

/**
 * Embeds OpenStreetMap (Leaflet) or Google Maps (when SHAREBITE_GMAPS_API_KEY is set)
 * in JavaFX WebView with GPS "Locate Me" (IP Geolocation + manual fallback) and JS bridge.
 */
public class MapViewController {
    @FXML private WebView mapWebView;
    @FXML private Label statusBanner;
    @FXML private Label selectedCoordsLabel;
    @FXML private TextField manualLatField;
    @FXML private TextField manualLngField;
    @FXML private Button locateMeBtn;

    private static Consumer<GeoLocation> locationCallback;
    private GeoLocation pickedLocation = new GeoLocation();
    private WebEngine engine;
    private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(6)).build();
    private final Gson gson = new Gson();

    public static void setLocationCallback(Consumer<GeoLocation> callback) {
        locationCallback = callback;
    }

    @FXML
    public void initialize() {
        engine = mapWebView.getEngine();
        engine.setUserAgent("Mozilla/5.0 (Windows NT 10.0; Win64; x64) ShareBite-Desktop/1.0");
        URL mapUrl = getClass().getResource("/map/map.html");
        if (mapUrl != null) {
            engine.load(mapUrl.toExternalForm());
        }

        engine.getLoadWorker().stateProperty().addListener((obs, oldState, newState) -> {
            if (newState == Worker.State.SUCCEEDED) {
                JSObject window = (JSObject) engine.executeScript("window");
                window.setMember("javaBridge", new JavaBridge());

                String gmapsKey = System.getenv("SHAREBITE_GMAPS_API_KEY");
                if (gmapsKey != null && !gmapsKey.isBlank()) {
                    statusBanner.setText("Google Maps Mode");
                    engine.executeScript("window.initGoogleMaps('" + gmapsKey.replace("'", "") + "');");
                } else {
                    statusBanner.setText("OpenStreetMap Mode");
                    plotAvailableDonations();
                }
            } else if (newState == Worker.State.FAILED) {
                statusBanner.setText("Map needs internet — use manual coordinates");
            }
        });
        mapWebView.widthProperty().addListener((obs, o, n) -> {
            if (engine.getLoadWorker().getState() == Worker.State.SUCCEEDED) {
                engine.executeScript("window.refreshMapSize && window.refreshMapSize();");
            }
        });
        mapWebView.heightProperty().addListener((obs, o, n) -> {
            if (engine.getLoadWorker().getState() == Worker.State.SUCCEEDED) {
                engine.executeScript("window.refreshMapSize && window.refreshMapSize();");
            }
        });
    }

    private void plotAvailableDonations() {
        try {
            List<FoodDonation> list = SessionManager.getInstance().isDemoMode()
                    ? com.sharebite.util.DemoDataStore.getDonations()
                    : new DonationDao().findAvailable();
            for (FoodDonation d : list) {
                String safeTitle = d.getFoodName().replace("'", "");
                String safeDetails = d.getQuantityServings() + " servings • " + d.getPickupAddress().replace("'", "");
                engine.executeScript(String.format("window.addFoodMarker(%f, %f, '%s', '%s');",
                        d.getLocation().getLatitude(), d.getLocation().getLongitude(), safeTitle, safeDetails));
            }
            for (com.sharebite.model.DeliveryPerson dp : new com.sharebite.service.DeliveryService().getActiveRiders()) {
                String safeName = dp.getName().replace("'", "");
                String details = dp.getVehicleType() + " • Live Rider";
                engine.executeScript(String.format("window.addDeliveryMarker(%f, %f, '%s', '%s');",
                        dp.getCurrentLocation().getLatitude(), dp.getCurrentLocation().getLongitude(), safeName, details));
            }
        } catch (Exception ignored) {
            // Safe fallback if offline or DB unavailable
        }
    }

    /**
     * Detects approximate GPS coordinates via IP Geolocation on a background Task
     * (reliable on desktop JavaFX where browser navigator.geolocation is restricted).
     */
    @FXML
    public void handleLocateMe() {
        locateMeBtn.setDisable(true);
        selectedCoordsLabel.setText("Detecting your GPS location...");

        Task<GeoLocation> gpsTask = new Task<>() {
            @Override
            protected GeoLocation call() throws Exception {
                HttpRequest req = HttpRequest.newBuilder()
                        .uri(URI.create("https://ipapi.co/json/"))
                        .timeout(Duration.ofSeconds(6))
                        .header("User-Agent", "ShareBite-JavaFX/1.0")
                        .GET()
                        .build();
                HttpResponse<String> resp = httpClient.send(req, HttpResponse.BodyHandlers.ofString());
                if (resp.statusCode() == 200) {
                    JsonObject json = gson.fromJson(resp.body(), JsonObject.class);
                    if (json.has("latitude") && json.has("longitude")) {
                        return new GeoLocation(json.get("latitude").getAsDouble(), json.get("longitude").getAsDouble());
                    }
                }
                throw new IllegalStateException("Location service unavailable (HTTP " + resp.statusCode() + ")");
            }
        };

        gpsTask.setOnSucceeded(e -> Platform.runLater(() -> {
            locateMeBtn.setDisable(false);
            pickedLocation = gpsTask.getValue();
            manualLatField.setText(String.format("%.6f", pickedLocation.getLatitude()));
            manualLngField.setText(String.format("%.6f", pickedLocation.getLongitude()));
            selectedCoordsLabel.setText("📍 GPS Detected: " + pickedLocation);
            engine.executeScript(String.format("window.setUserLocation(%f, %f, '📍 Your GPS Location');",
                    pickedLocation.getLatitude(), pickedLocation.getLongitude()));
        }));

        gpsTask.setOnFailed(e -> Platform.runLater(() -> {
            locateMeBtn.setDisable(false);
            selectedCoordsLabel.setText("GPS unavailable offline — please enter Latitude/Longitude manually.");
            ToastHelper.showError((Stage) mapWebView.getScene().getWindow(),
                    "Could not auto-detect GPS location. Enter coordinates manually.");
        }));

        new Thread(gpsTask, "gps-locator").start();
    }

    @FXML
    public void handleUseManualLocation() {
        try {
            double lat = ValidationUtil.parseCoordinate(manualLatField.getText(), "Latitude", -90, 90);
            double lng = ValidationUtil.parseCoordinate(manualLngField.getText(), "Longitude", -180, 180);
            pickedLocation = new GeoLocation(lat, lng);
            selectedCoordsLabel.setText("Selected: " + pickedLocation);
            engine.executeScript(String.format("window.centerMap(%f, %f);", lat, lng));
        } catch (InvalidInputException e) {
            ToastHelper.showError((Stage) mapWebView.getScene().getWindow(), e.getMessage());
        }
    }

    @FXML
    public void handleOpenInGoogleMaps() {
        double lat = pickedLocation.getLatitude();
        double lng = pickedLocation.getLongitude();
        try {
            if (!manualLatField.getText().isBlank() && !manualLngField.getText().isBlank()) {
                lat = ValidationUtil.parseCoordinate(manualLatField.getText(), "Latitude", -90, 90);
                lng = ValidationUtil.parseCoordinate(manualLngField.getText(), "Longitude", -180, 180);
            }
            String url = String.format("https://www.google.com/maps/search/?api=1&query=%.6f,%.6f", lat, lng);
            if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                Desktop.getDesktop().browse(URI.create(url));
            } else {
                ToastHelper.showInfo((Stage) mapWebView.getScene().getWindow(), "Open URL: " + url);
            }
        } catch (Exception e) {
            ToastHelper.showError((Stage) mapWebView.getScene().getWindow(),
                    "Could not open Google Maps: " + e.getMessage());
        }
    }

    @FXML
    public void handleConfirmPin() {
        if (locationCallback != null) {
            locationCallback.accept(pickedLocation);
            locationCallback = null;
        }
        ((Stage) mapWebView.getScene().getWindow()).close();
    }

    /** Exposed to JavaScript as window.javaBridge. */
    public class JavaBridge {
        public void onMapClicked(double lat, double lng) {
            pickedLocation = new GeoLocation(lat, lng);
            manualLatField.setText(String.format("%.6f", lat));
            manualLngField.setText(String.format("%.6f", lng));
            selectedCoordsLabel.setText("Selected pin: " + pickedLocation);
        }

        public void onGoogleMapsLoaded() {
            Platform.runLater(MapViewController.this::plotAvailableDonations);
        }
    }
}
