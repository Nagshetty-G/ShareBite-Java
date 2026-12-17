package com.sharebite.model;

import com.sharebite.model.enums.DonationStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DonationStatusTest {

    @Test
    void validLifecycleTransitions() {
        assertTrue(DonationStatus.POSTED.canTransitionTo(DonationStatus.CLAIMED));
        assertTrue(DonationStatus.POSTED.canTransitionTo(DonationStatus.EXPIRED));
        assertTrue(DonationStatus.POSTED.canTransitionTo(DonationStatus.CANCELLED));
        assertTrue(DonationStatus.CLAIMED.canTransitionTo(DonationStatus.ASSIGNED));
        assertTrue(DonationStatus.ASSIGNED.canTransitionTo(DonationStatus.PICKED_UP));
        assertTrue(DonationStatus.PICKED_UP.canTransitionTo(DonationStatus.DELIVERED));
    }

    @Test
    void invalidTransitionsAreBlocked() {
        assertFalse(DonationStatus.POSTED.canTransitionTo(DonationStatus.DELIVERED));
        assertFalse(DonationStatus.DELIVERED.canTransitionTo(DonationStatus.POSTED));
        assertFalse(DonationStatus.EXPIRED.canTransitionTo(DonationStatus.CLAIMED));
        assertFalse(DonationStatus.CANCELLED.canTransitionTo(DonationStatus.CLAIMED));
    }
}
