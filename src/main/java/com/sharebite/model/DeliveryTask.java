package com.sharebite.model;

import java.time.LocalDateTime;

/** Represents a last-mile delivery task for a claimed FoodDonation. */
public class DeliveryTask {
    private int id;
    private int donationId;
    private Integer deliveryPersonId;
    private String status; // OPEN, ASSIGNED, PICKED_UP, DELIVERED
    private LocalDateTime assignedAt;
    private LocalDateTime pickedUpAt;
    private LocalDateTime deliveredAt;

    // Joined display fields
    private String foodName;
    private int quantityServings;
    private String pickupAddress;
    private String dropAddress;
    private GeoLocation pickupLocation;
    private GeoLocation dropLocation;
    private double distanceKm;
    private Double riderLat;
    private Double riderLng;

    public DeliveryTask() {
        this.status = "OPEN";
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getDonationId() { return donationId; }
    public void setDonationId(int donationId) { this.donationId = donationId; }

    public Integer getDeliveryPersonId() { return deliveryPersonId; }
    public void setDeliveryPersonId(Integer deliveryPersonId) { this.deliveryPersonId = deliveryPersonId; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public LocalDateTime getAssignedAt() { return assignedAt; }
    public void setAssignedAt(LocalDateTime assignedAt) { this.assignedAt = assignedAt; }

    public LocalDateTime getPickedUpAt() { return pickedUpAt; }
    public void setPickedUpAt(LocalDateTime pickedUpAt) { this.pickedUpAt = pickedUpAt; }

    public LocalDateTime getDeliveredAt() { return deliveredAt; }
    public void setDeliveredAt(LocalDateTime deliveredAt) { this.deliveredAt = deliveredAt; }

    public String getFoodName() { return foodName; }
    public void setFoodName(String foodName) { this.foodName = foodName; }

    public int getQuantityServings() { return quantityServings; }
    public void setQuantityServings(int quantityServings) { this.quantityServings = quantityServings; }

    public String getPickupAddress() { return pickupAddress; }
    public void setPickupAddress(String pickupAddress) { this.pickupAddress = pickupAddress; }

    public String getDropAddress() { return dropAddress; }
    public void setDropAddress(String dropAddress) { this.dropAddress = dropAddress; }

    public GeoLocation getPickupLocation() { return pickupLocation; }
    public void setPickupLocation(GeoLocation pickupLocation) { this.pickupLocation = pickupLocation; }

    public GeoLocation getDropLocation() { return dropLocation; }
    public void setDropLocation(GeoLocation dropLocation) { this.dropLocation = dropLocation; }

    public double getDistanceKm() { return distanceKm; }
    public void setDistanceKm(double distanceKm) { this.distanceKm = distanceKm; }

    public Double getRiderLat() { return riderLat; }
    public void setRiderLat(Double riderLat) { this.riderLat = riderLat; }

    public Double getRiderLng() { return riderLng; }
    public void setRiderLng(Double riderLng) { this.riderLng = riderLng; }

    public String getRiderLocationText() {
        if (riderLat == null || riderLng == null) return "Not shared yet";
        return String.format("%.4f, %.4f", riderLat, riderLng);
    }
}
