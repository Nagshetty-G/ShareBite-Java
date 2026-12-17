package com.sharebite.model;

/**
 * Interface demonstrating abstraction/capabilities for users who receive alerts.
 */
public interface Notifiable {
    void receiveNotification(String title, String message);
}
