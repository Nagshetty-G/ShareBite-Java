package com.sharebite.util;

import com.sharebite.model.FoodDonation;
import com.sharebite.model.GeoLocation;
import com.sharebite.model.enums.FoodType;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class DistanceUtilTest {

    @Test
    void sameLocationDistanceIsZero() {
        GeoLocation blr = new GeoLocation(12.9716, 77.5946);
        assertEquals(0.0, DistanceUtil.calculateKm(blr, blr), 0.001);
    }

    @Test
    void haversineKnownDistanceBengaluruToMysuru() {
        double km = DistanceUtil.calculateKm(12.9716, 77.5946, 12.2958, 76.6394);
        assertTrue(km > 120 && km < 140, "Expected ~128 km, got " + km);
    }

    @Test
    void sortNearestFirstOrdersCorrectly() {
        GeoLocation origin = new GeoLocation(12.9716, 77.5946);

        FoodDonation far = new FoodDonation();
        far.setFoodName("Far");
        far.setFoodType(FoodType.VEG);
        far.setQuantityServings(10);
        far.setLocation(new GeoLocation(13.0827, 80.2707)); // Chennai

        FoodDonation near = new FoodDonation();
        near.setFoodName("Near");
        near.setFoodType(FoodType.VEG);
        near.setQuantityServings(10);
        near.setLocation(new GeoLocation(12.9784, 77.6408)); // Indiranagar

        List<FoodDonation> sorted = DistanceUtil.sortNearestFirst(List.of(far, near), origin);
        assertEquals("Near", sorted.get(0).getFoodName());
        assertEquals("Far", sorted.get(1).getFoodName());
    }
}
