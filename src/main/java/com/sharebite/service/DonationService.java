package com.sharebite.service;

import com.sharebite.dao.DonationDao;
import com.sharebite.dao.NotificationDao;
import com.sharebite.exception.DonationAlreadyClaimedException;
import com.sharebite.exception.DonationExpiredException;
import com.sharebite.exception.InvalidInputException;
import com.sharebite.model.FoodDonation;
import com.sharebite.model.GeoLocation;
import com.sharebite.model.Notification;
import com.sharebite.model.enums.DonationStatus;
import com.sharebite.model.enums.FoodType;
import com.sharebite.util.ActivityLogger;
import com.sharebite.util.DemoDataStore;
import com.sharebite.util.DistanceUtil;
import com.sharebite.util.SessionManager;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Donation business logic featuring:
 * - Method overloading (searchDonations)
 * - Java Streams & Lambdas for filtering/sorting
 * - Atomic transaction delegation for claiming
 */
public class DonationService {
    private final DonationDao donationDao = new DonationDao();
    private final NotificationDao notificationDao = new NotificationDao();

    public FoodDonation postDonation(FoodDonation donation) throws InvalidInputException {
        if (!donation.isSafetyChecked()) {
            throw new InvalidInputException("You must complete the food-safety checklist before posting.");
        }
        if (donation.getBestBeforeTime() == null || donation.getBestBeforeTime().isBefore(donation.getPreparedTime())) {
            throw new InvalidInputException("Best-before time must be after prepared time.");
        }
        donation.setStatus(DonationStatus.POSTED);
        if (SessionManager.getInstance().isDemoMode()) {
            return DemoDataStore.addDonation(donation);
        }
        FoodDonation saved = donationDao.save(donation);
        ActivityLogger.log("Donor#" + donation.getDonorId(), "Posted donation #" + saved.getId() + " (" + saved.getFoodName() + ")");
        return saved;
    }

    public List<FoodDonation> getDonationsByDonor(int donorId) {
        if (SessionManager.getInstance().isDemoMode()) {
            return DemoDataStore.getDonations().stream().filter(d -> d.getDonorId() == donorId).toList();
        }
        return donationDao.findByDonorId(donorId);
    }

    public List<FoodDonation> getDonationsByReceiver(int receiverId) {
        if (SessionManager.getInstance().isDemoMode()) {
            return DemoDataStore.getDonations().stream()
                    .filter(d -> Integer.valueOf(receiverId).equals(d.getClaimedByReceiverId()))
                    .toList();
        }
        return donationDao.findByReceiverId(receiverId);
    }

    public List<FoodDonation> getAvailableDonationsSorted(GeoLocation receiverOrigin) {
        List<FoodDonation> available = SessionManager.getInstance().isDemoMode()
                ? DemoDataStore.getDonations().stream().filter(d -> d.getStatus() == DonationStatus.POSTED).toList()
                : donationDao.findAvailable();
        return DistanceUtil.sortNearestFirst(available, receiverOrigin);
    }

    // --- Method Overloading Demo (3 overloads of searchDonations) ---

    public List<FoodDonation> searchDonations(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return donationDao.findAvailable();
        }
        return donationDao.searchByKeyword(keyword);
    }

    public List<FoodDonation> searchDonations(FoodType type) {
        return donationDao.findAvailable().stream()
                .filter(d -> type == null || d.getFoodType() == type)
                .toList();
    }

    public List<FoodDonation> searchDonations(double lat, double lng, double radiusKm) {
        GeoLocation origin = new GeoLocation(lat, lng);
        List<FoodDonation> withinRadius = donationDao.findAvailable().stream()
                .filter(d -> DistanceUtil.calculateKm(origin, d.getLocation()) <= radiusKm)
                .toList();
        return DistanceUtil.sortNearestFirst(withinRadius, origin);
    }

    public void claimDonation(int donationId, int receiverId)
            throws DonationExpiredException, DonationAlreadyClaimedException {
        if (SessionManager.getInstance().isDemoMode()) {
            FoodDonation target = DemoDataStore.getDonations().stream()
                    .filter(d -> d.getId() == donationId).findFirst()
                    .orElseThrow(() -> new DonationAlreadyClaimedException("Donation not found."));
            if (target.getBestBeforeTime().isBefore(LocalDateTime.now())) {
                throw new DonationExpiredException("This food donation has already expired.");
            }
            if (target.getStatus() != DonationStatus.POSTED) {
                throw new DonationAlreadyClaimedException("This donation was already claimed or closed.");
            }
            target.setStatus(DonationStatus.CLAIMED);
            target.setClaimedByReceiverId(receiverId);
            DemoDataStore.addTaskForDonation(target);
            return;
        }
        donationDao.claimDonation(donationId, receiverId);
        donationDao.findById(donationId).ifPresent(d ->
                notificationDao.save(new Notification(d.getDonorId(),
                        "Donation Claimed!",
                        "Your listing '" + d.getFoodName() + "' has been claimed.")));
        ActivityLogger.log("Receiver#" + receiverId, "Claimed donation #" + donationId);
    }

    public boolean cancelDonation(FoodDonation donation) throws InvalidInputException {
        if (!donation.getStatus().canTransitionTo(DonationStatus.CANCELLED)) {
            throw new InvalidInputException("Cannot cancel donation in status: " + donation.getStatus());
        }
        if (SessionManager.getInstance().isDemoMode()) {
            donation.setStatus(DonationStatus.CANCELLED);
            return true;
        }
        boolean ok = donationDao.updateStatus(donation.getId(), DonationStatus.CANCELLED);
        if (ok) {
            ActivityLogger.log("Donor#" + donation.getDonorId(), "Cancelled donation #" + donation.getId());
        }
        return ok;
    }

    public boolean confirmReceipt(FoodDonation donation) throws InvalidInputException {
        if (donation.getStatus() != DonationStatus.PICKED_UP && donation.getStatus() != DonationStatus.DELIVERED) {
            throw new InvalidInputException("Receipt can only be confirmed after pickup/delivery.");
        }
        if (SessionManager.getInstance().isDemoMode()) {
            donation.setStatus(DonationStatus.DELIVERED);
            return true;
        }
        boolean ok = donationDao.updateStatus(donation.getId(), DonationStatus.DELIVERED);
        if (ok) {
            ActivityLogger.log("Receiver", "Confirmed receipt of donation #" + donation.getId());
        }
        return ok;
    }
}
