package com.sharebite.service;

import com.sharebite.dao.NotificationDao;
import com.sharebite.model.Notification;
import com.sharebite.util.DemoDataStore;
import com.sharebite.util.SessionManager;
import java.util.List;

/** Service for user notifications. */
public class NotificationService {
    private final NotificationDao notificationDao = new NotificationDao();

    public List<Notification> getUserNotifications(int userId) {
        if (SessionManager.getInstance().isDemoMode()) {
            return DemoDataStore.getNotifications(userId);
        }
        return notificationDao.findByUserId(userId);
    }

    public void sendNotification(int userId, String title, String message) {
        if (SessionManager.getInstance().isDemoMode()) return;
        notificationDao.save(new Notification(userId, title, message));
    }
}
