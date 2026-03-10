package com.optimizer.model.enums;

public enum RecommendationStatus {
    PENDING("Pending", "secondary"),
    APPROVED("Approved", "info"),
    EXECUTING("Executing", "primary"),
    COMPLETED("Completed", "success"),
    FAILED("Failed", "danger"),
    DISMISSED("Dismissed", "dark");

    private final String displayName;
    private final String badgeColor;

    RecommendationStatus(String displayName, String badgeColor) {
        this.displayName = displayName;
        this.badgeColor = badgeColor;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeColor() { return badgeColor; }
}
