package com.sharebite.model;

/**
 * Value object encapsulating geographic coordinates with setter validation.
 */
public class GeoLocation {
    public static final double MIN_LAT = -90.0;
    public static final double MAX_LAT = 90.0;
    public static final double MIN_LNG = -180.0;
    public static final double MAX_LNG = 180.0;

    private double latitude;
    private double longitude;

    /** Default constructor (Bengaluru center). */
    public GeoLocation() {
        this(12.9716, 77.5946);
    }

    /** Parameterized constructor. */
    public GeoLocation(double latitude, double longitude) {
        setLatitude(latitude);
        setLongitude(longitude);
    }

    /** Copy constructor. */
    public GeoLocation(GeoLocation other) {
        if (other == null) {
            throw new IllegalArgumentException("GeoLocation to copy cannot be null");
        }
        this.latitude = other.latitude;
        this.longitude = other.longitude;
    }

    public double getLatitude() {
        return latitude;
    }

    public void setLatitude(double latitude) {
        if (latitude < MIN_LAT || latitude > MAX_LAT) {
            throw new IllegalArgumentException("Latitude must be between -90 and 90");
        }
        this.latitude = latitude;
    }

    public double getLongitude() {
        return longitude;
    }

    public void setLongitude(double longitude) {
        if (longitude < MIN_LNG || longitude > MAX_LNG) {
            throw new IllegalArgumentException("Longitude must be between -180 and 180");
        }
        this.longitude = longitude;
    }

    @Override
    public String toString() {
        return String.format("(%.6f, %.6f)", latitude, longitude);
    }
}
