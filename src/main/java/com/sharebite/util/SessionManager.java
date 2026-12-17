package com.sharebite.util;

import com.sharebite.model.User;
import com.sharebite.model.enums.Role;

/**
 * Singleton managing the active authenticated user session and selected login role.
 */
public final class SessionManager {
    private static SessionManager instance;

    private User currentUser;
    private Role selectedRole = Role.DONOR;
    private boolean darkMode = ConfigManager.isDarkMode();
    private boolean demoMode = false;

    private SessionManager() {}

    public static synchronized SessionManager getInstance() {
        if (instance == null) {
            instance = new SessionManager();
        }
        return instance;
    }

    public User getCurrentUser() {
        return currentUser;
    }

    public void setCurrentUser(User currentUser) {
        this.currentUser = currentUser;
        if (currentUser != null) {
            this.selectedRole = currentUser.getRole();
        }
    }

    public boolean isLoggedIn() {
        return currentUser != null;
    }

    public Role getSelectedRole() {
        return selectedRole;
    }

    public void setSelectedRole(Role selectedRole) {
        if (selectedRole != null) {
            this.selectedRole = selectedRole;
        }
    }

    public boolean isDarkMode() {
        return darkMode;
    }

    public void setDarkMode(boolean darkMode) {
        this.darkMode = darkMode;
        ConfigManager.setDarkMode(darkMode);
    }

    public boolean isDemoMode() {
        return demoMode;
    }

    public void setDemoMode(boolean demoMode) {
        this.demoMode = demoMode;
    }

    public void clearSession() {
        this.currentUser = null;
        this.demoMode = false;
    }
}
