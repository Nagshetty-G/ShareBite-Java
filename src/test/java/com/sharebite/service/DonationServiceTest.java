package com.sharebite.service;

import com.sharebite.exception.InvalidInputException;
import com.sharebite.model.*;
import com.sharebite.model.enums.DonationStatus;
import com.sharebite.model.enums.FoodType;
import com.sharebite.util.PasswordUtil;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DonationServiceTest {

    @Test
    void postingWithoutSafetyChecklistThrows() {
        DonationService service = new DonationService();
        FoodDonation d = new FoodDonation();
        d.setDonorId(2);
        d.setFoodName("Rice & Dal");
        d.setFoodType(FoodType.VEG);
        d.setQuantityServings(25);
        d.setPreparedTime(LocalDateTime.now());
        d.setBestBeforeTime(LocalDateTime.now().plusHours(4));
        d.setSafetyChecked(false);

        assertThrows(InvalidInputException.class, () -> service.postDonation(d));
    }

    @Test
    void cancellingDeliveredDonationThrows() {
        DonationService service = new DonationService();
        FoodDonation d = new FoodDonation();
        d.setId(1);
        d.setStatus(DonationStatus.DELIVERED);
        assertThrows(InvalidInputException.class, () -> service.cancelDonation(d));
    }

    @Test
    void passwordHashingAndVerificationWorks() {
        String hash = PasswordUtil.hashPassword("ShareBite@123");
        assertTrue(PasswordUtil.verifyPassword("ShareBite@123", hash));
        assertFalse(PasswordUtil.verifyPassword("WrongPass", hash));
    }

    @Test
    void polymorphicUserDashboardTitlesWork() {
        AuthService auth = new AuthService();
        List<User> roster = List.of(
                new Donor(1, "Hotel A", "a@sb.org", "h", "9999999", "APPROVED", "Grand Hotel", "Hotel", "Addr", new GeoLocation()),
                new Receiver(2, "Home B", "b@sb.org", "h", "9999998", "APPROVED", "Shanti Home", "Old Age Home", 50, "Addr", new GeoLocation()),
                new DeliveryPerson(3, "Ravi", "c@sb.org", "h", "9999997", "APPROVED", "Bike", true, new GeoLocation()),
                new Admin(4, "Asha", "d@sb.org", "h", "9999996", "APPROVED", "Ops")
        );
        List<String> titles = auth.getDashboardTitlesPolymorphic(roster);
        assertEquals(4, titles.size());
        assertTrue(titles.get(0).contains("Donor Dashboard"));
        assertTrue(titles.get(1).contains("Receiver Dashboard"));
        assertTrue(titles.get(2).contains("Delivery Partner Dashboard"));
        assertTrue(titles.get(3).contains("Admin Control Center"));
    }

    @Test
    void offlineChatbotFallbackAnswersSafetyQuery() {
        ChatbotService bot = new ChatbotService();
        String reply = bot.offlineReply("Give me food safety tips");
        assertTrue(reply.toLowerCase().contains("safety"));
    }
}
