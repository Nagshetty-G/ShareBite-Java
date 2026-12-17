package com.sharebite.model;

import com.sharebite.model.enums.Role;
import java.util.ArrayList;
import java.util.List;

/**
 * DeliveryPerson subclass (Volunteer / Rider).
 */
public class DeliveryPerson extends User implements Notifiable {
    private String vehicleType;
    private boolean available;
    private GeoLocation currentLocation;
    private final List<String> dispatchAlerts = new ArrayList<>();

    public DeliveryPerson() {
        super();
        setRole(Role.DELIVERY_PERSON);
        this.available = true;
        this.currentLocation = new GeoLocation();
    }

    public DeliveryPerson(int id, String name, String email, String passwordHash, String phone, String status,
                          String vehicleType, boolean available, GeoLocation currentLocation) {
        super(id, name, email, passwordHash, phone, Role.DELIVERY_PERSON, status);
        setVehicleType(vehicleType);
        setAvailable(available);
        setCurrentLocation(currentLocation);
    }

    public DeliveryPerson(DeliveryPerson other) {
        super(other);
        this.vehicleType = other.vehicleType;
        this.available = other.available;
        this.currentLocation = new GeoLocation(other.currentLocation);
    }

    @Override
    public String getDashboardTitle() {
        return "Delivery Partner Dashboard — " + getName();
    }

    @Override
    public void receiveNotification(String title, String message) {
        dispatchAlerts.add(title + ": " + message);
    }

    public List<String> getDispatchAlerts() {
        return List.copyOf(dispatchAlerts);
    }

    public String getVehicleType() { return vehicleType; }
    public void setVehicleType(String vehicleType) {
        this.vehicleType = (vehicleType == null || vehicleType.isBlank()) ? "Two-Wheeler" : vehicleType.trim();
    }

    public boolean isAvailable() { return available; }
    public void setAvailable(boolean available) { this.available = available; }

    public GeoLocation getCurrentLocation() { return currentLocation; }
    public void setCurrentLocation(GeoLocation currentLocation) {
        this.currentLocation = (currentLocation == null) ? new GeoLocation() : currentLocation;
    }
}
