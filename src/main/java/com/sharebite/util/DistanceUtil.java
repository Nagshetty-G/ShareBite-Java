package com.sharebite.util;

import com.sharebite.model.FoodDonation;
import com.sharebite.model.GeoLocation;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

/**
 * Implements the Haversine formula and PriorityQueue-based nearest-first sorting.
 */
public final class DistanceUtil {
    public static final double EARTH_RADIUS_KM = 6371.0;

    private DistanceUtil() {}

    public static double calculateKm(GeoLocation a, GeoLocation b) {
        if (a == null || b == null) return Double.MAX_VALUE;
        return calculateKm(a.getLatitude(), a.getLongitude(), b.getLatitude(), b.getLongitude());
    }

    public static double calculateKm(double lat1, double lng1, double lat2, double lng2) {
        double dLat = Math.toRadians(lat2 - lat1);
        double dLng = Math.toRadians(lng2 - lng1);
        double rLat1 = Math.toRadians(lat1);
        double rLat2 = Math.toRadians(lat2);

        double a = Math.sin(dLat / 2) * Math.sin(dLat / 2)
                + Math.cos(rLat1) * Math.cos(rLat2)
                * Math.sin(dLng / 2) * Math.sin(dLng / 2);
        double c = 2 * Math.atan2(Math.sqrt(a), Math.sqrt(1 - a));
        return EARTH_RADIUS_KM * c;
    }

    /**
     * Uses a PriorityQueue (min-heap) to sort FoodDonations nearest-first from origin.
     */
    public static List<FoodDonation> sortNearestFirst(List<FoodDonation> donations, GeoLocation origin) {
        PriorityQueue<FoodDonation> pq = new PriorityQueue<>(
                Comparator.comparingDouble(d -> calculateKm(origin, d.getLocation()))
        );
        pq.addAll(donations);

        List<FoodDonation> sorted = new ArrayList<>(pq.size());
        while (!pq.isEmpty()) {
            sorted.add(pq.poll());
        }
        return sorted;
    }
}
