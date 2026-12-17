package com.sharebite.service;

import com.sharebite.dao.DonationDao;
import com.sharebite.dao.UserDao;
import com.sharebite.model.FoodDonation;
import com.sharebite.model.User;
import com.sharebite.model.enums.DonationStatus;
import com.sharebite.model.enums.Role;
import com.sharebite.util.ActivityLogger;
import com.sharebite.util.DemoDataStore;
import com.sharebite.util.SessionManager;

import java.util.List;
import java.util.Map;
import java.util.TreeMap;

/** Service for Admin approvals and platform-wide impact analytics. */
public class AdminService {
    private final UserDao userDao = new UserDao();
    private final DonationDao donationDao = new DonationDao();

    public List<User> getAllUsers() {
        if (SessionManager.getInstance().isDemoMode()) return DemoDataStore.getUsers();
        return userDao.findAll();
    }

    public boolean approveUser(int userId) {
        if (SessionManager.getInstance().isDemoMode()) {
            DemoDataStore.getUsers().stream().filter(u -> u.getId() == userId).findFirst()
                    .ifPresent(u -> u.setStatus("APPROVED"));
            return true;
        }
        boolean ok = userDao.updateStatus(userId, "APPROVED");
        if (ok) ActivityLogger.log("Admin", "Approved user #" + userId);
        return ok;
    }

    public boolean rejectUser(int userId) {
        if (SessionManager.getInstance().isDemoMode()) {
            DemoDataStore.getUsers().stream().filter(u -> u.getId() == userId).findFirst()
                    .ifPresent(u -> u.setStatus("REJECTED"));
            return true;
        }
        boolean ok = userDao.updateStatus(userId, "REJECTED");
        if (ok) ActivityLogger.log("Admin", "Rejected user #" + userId);
        return ok;
    }

    public List<FoodDonation> getAllDonations() {
        if (SessionManager.getInstance().isDemoMode()) return DemoDataStore.getDonations();
        return donationDao.findAll();
    }

    public int getTotalMealsSaved() {
        if (SessionManager.getInstance().isDemoMode()) {
            return DemoDataStore.getDonations().stream()
                    .filter(d -> d.getStatus() == DonationStatus.CLAIMED
                            || d.getStatus() == DonationStatus.ASSIGNED
                            || d.getStatus() == DonationStatus.PICKED_UP
                            || d.getStatus() == DonationStatus.DELIVERED)
                    .mapToInt(FoodDonation::getQuantityServings)
                    .sum();
        }
        return donationDao.getTotalMealsSaved();
    }

    public int getApprovedDonorCount() {
        if (SessionManager.getInstance().isDemoMode()) {
            return (int) DemoDataStore.getUsers().stream()
                    .filter(u -> u.getRole() == Role.DONOR && "APPROVED".equals(u.getStatus())).count();
        }
        return userDao.countApprovedByRole(Role.DONOR);
    }

    public int getApprovedUserCount() {
        if (SessionManager.getInstance().isDemoMode()) {
            return (int) DemoDataStore.getUsers().stream()
                    .filter(u -> "APPROVED".equalsIgnoreCase(u.getStatus())).count();
        }
        return userDao.countApprovedUsers();
    }

    public Map<DonationStatus, Integer> getDonationStatusBreakdown() {
        if (SessionManager.getInstance().isDemoMode()) {
            Map<DonationStatus, Integer> map = new TreeMap<>();
            for (FoodDonation d : DemoDataStore.getDonations()) {
                map.merge(d.getStatus(), 1, Integer::sum);
            }
            return map;
        }
        return donationDao.getDonationCountsByStatus();
    }
}
