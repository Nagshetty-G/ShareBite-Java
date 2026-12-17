package com.sharebite.model;

import com.sharebite.model.enums.Role;
import java.time.LocalDateTime;

/**
 * Abstract base class demonstrating:
 * - Inheritance (Donor, Receiver, DeliveryPerson, Admin extend User)
 * - Encapsulation (private fields + validated setters)
 * - Deliberate access modifiers (private, package-private, protected, public)
 * - Constructors (default, parameterized, copy)
 * - Static counter & final constant
 */
public abstract class User {
    // final constant
    public static final String DEFAULT_STATUS = "PENDING";
    // static counter across all User instances
    private static int totalUsersCreated = 0;

    // private fields (strict encapsulation)
    private int id;
    private String name;
    private String email;
    private String passwordHash;
    private String phone;
    private Role role;
    private String status;
    private LocalDateTime createdAt;

    // package-private field accessible only within com.sharebite.model
    String internalAuditTag;

    /** Default constructor. */
    protected User() {
        this.status = DEFAULT_STATUS;
        this.createdAt = LocalDateTime.now();
        this.internalAuditTag = "NEW_USER";
        totalUsersCreated++;
    }

    /** Parameterized constructor. */
    protected User(int id, String name, String email, String passwordHash,
                   String phone, Role role, String status) {
        this();
        setId(id);
        setName(name);
        setEmail(email);
        setPasswordHash(passwordHash);
        setPhone(phone);
        setRole(role);
        setStatus(status);
    }

    /** Copy constructor. */
    protected User(User other) {
        this();
        if (other == null) {
            throw new IllegalArgumentException("User to copy cannot be null");
        }
        this.id = other.id;
        this.name = other.name;
        this.email = other.email;
        this.passwordHash = other.passwordHash;
        this.phone = other.phone;
        this.role = other.role;
        this.status = other.status;
        this.createdAt = other.createdAt;
        this.internalAuditTag = other.internalAuditTag;
    }

    /** Abstract method overridden by every subclass (Polymorphism). */
    public abstract String getDashboardTitle();

    /** Protected helper for subclasses to format common identity info. */
    protected String formatBaseIdentity() {
        return name + " <" + email + ">";
    }

    public static int getTotalUsersCreated() {
        return totalUsersCreated;
    }

    public int getId() { return id; }
    public void setId(int id) {
        if (id < 0) throw new IllegalArgumentException("User ID cannot be negative");
        this.id = id;
    }

    public String getName() { return name; }
    public void setName(String name) {
        if (name == null || name.isBlank()) throw new IllegalArgumentException("Name cannot be blank");
        this.name = name.trim();
    }

    public String getEmail() { return email; }
    public void setEmail(String email) {
        if (email == null || !email.contains("@")) throw new IllegalArgumentException("Invalid email");
        this.email = email.trim().toLowerCase();
    }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank()) throw new IllegalArgumentException("Password hash required");
        this.passwordHash = passwordHash;
    }

    public String getPhone() { return phone; }
    public void setPhone(String phone) {
        if (phone == null || phone.trim().length() < 7) throw new IllegalArgumentException("Invalid phone number");
        this.phone = phone.trim();
    }

    public Role getRole() { return role; }
    public void setRole(Role role) {
        if (role == null) throw new IllegalArgumentException("Role cannot be null");
        this.role = role;
    }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        this.status = (status == null || status.isBlank()) ? DEFAULT_STATUS : status.trim().toUpperCase();
    }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s)", role != null ? role.getDisplayName() : "User", formatBaseIdentity(), status);
    }
}
