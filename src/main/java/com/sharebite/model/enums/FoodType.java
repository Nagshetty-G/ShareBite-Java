package com.sharebite.model.enums;

/**
 * Dietary classification for surplus food donations.
 */
public enum FoodType {
    VEG("Vegetarian", "●"),
    NON_VEG("Non-Vegetarian", "▲"),
    VEGAN("Vegan", "✦");

    private final String displayName;
    private final String icon;

    FoodType(String displayName, String icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getIcon() {
        return icon;
    }

    public boolean isVegetarian() {
        return this == VEG || this == VEGAN;
    }

    @Override
    public String toString() {
        return icon + " " + displayName;
    }
}
