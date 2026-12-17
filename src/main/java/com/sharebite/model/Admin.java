package com.sharebite.model;

import com.sharebite.model.enums.Role;

/**
 * Admin subclass responsible for user verification and platform analytics.
 */
public class Admin extends User {
    private String department;

    public Admin() {
        super();
        setRole(Role.ADMIN);
        setStatus("APPROVED");
        this.department = "Operations";
    }

    public Admin(int id, String name, String email, String passwordHash, String phone, String status, String department) {
        super(id, name, email, passwordHash, phone, Role.ADMIN, status);
        this.department = (department == null || department.isBlank()) ? "Operations" : department;
    }

    public Admin(Admin other) {
        super(other);
        this.department = other.department;
    }

    @Override
    public String getDashboardTitle() {
        return "Admin Control Center — " + getName();
    }

    public String getDepartment() { return department; }
    public void setDepartment(String department) { this.department = department; }
}
