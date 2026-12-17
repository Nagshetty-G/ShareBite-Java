package com.sharebite.dao;

import com.sharebite.model.FoodDonation;
import org.junit.jupiter.api.Assumptions;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Integration test for DonationDao against MySQL.
 * Skipped automatically if local MySQL is not running.
 */
class DonationDaoTest {

    @Test
    void canQueryAvailableDonationsWhenDatabaseIsUp() {
        boolean dbReachable = false;
        try (Connection conn = DBConnection.getInstance().getConnection()) {
            dbReachable = conn != null && !conn.isClosed();
        } catch (Exception ignored) {
            dbReachable = false;
        }
        Assumptions.assumeTrue(dbReachable, "Skipping DAO DB test: MySQL sharebite_db not running locally.");

        DonationDao dao = new DonationDao();
        List<FoodDonation> available = dao.findAvailable();
        assertNotNull(available);
    }
}
