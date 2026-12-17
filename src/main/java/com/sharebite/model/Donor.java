package com.sharebite.model;

import com.sharebite.model.enums.Role;

/**
 * Donor subclass extending User and implementing Exportable.
 */
public class Donor extends User implements Exportable {
    private String organizationName;
    private String donorType;
    private String address;
    private GeoLocation location;

    public Donor() {
        super();
        setRole(Role.DONOR);
        this.location = new GeoLocation();
    }

    public Donor(int id, String name, String email, String passwordHash, String phone, String status,
                 String organizationName, String donorType, String address, GeoLocation location) {
        super(id, name, email, passwordHash, phone, Role.DONOR, status);
        setOrganizationName(organizationName);
        setDonorType(donorType);
        setAddress(address);
        setLocation(location);
    }

    public Donor(Donor other) {
        super(other);
        this.organizationName = other.organizationName;
        this.donorType = other.donorType;
        this.address = other.address;
        this.location = new GeoLocation(other.location);
    }

    @Override
    public String getDashboardTitle() {
        return "Donor Dashboard — " + (organizationName != null ? organizationName : getName());
    }

    @Override
    public String csvHeader() {
        return "ID,Name,Organization,Type,Email,Phone,Address,Status";
    }

    @Override
    public String toCsvRow() {
        return String.format("%d,\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",\"%s\",%s",
                getId(), getName(), organizationName, donorType, getEmail(), getPhone(), address, getStatus());
    }

    public String getOrganizationName() { return organizationName; }
    public void setOrganizationName(String organizationName) {
        if (organizationName == null || organizationName.isBlank()) {
            throw new IllegalArgumentException("Organization name is required");
        }
        this.organizationName = organizationName.trim();
    }

    public String getDonorType() { return donorType; }
    public void setDonorType(String donorType) { this.donorType = donorType; }

    public String getAddress() { return address; }
    public void setAddress(String address) { this.address = address; }

    public GeoLocation getLocation() { return location; }
    public void setLocation(GeoLocation location) {
        this.location = (location == null) ? new GeoLocation() : location;
    }

    @Override
    public String toString() {
        return super.toString() + " | Org: " + organizationName;
    }
}
