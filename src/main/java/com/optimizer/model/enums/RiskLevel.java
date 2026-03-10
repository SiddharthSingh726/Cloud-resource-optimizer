package com.optimizer.model.enums;

public enum RiskLevel {
    LOW("Low Risk", "success"),
    MEDIUM("Medium Risk", "warning"),
    HIGH("High Risk", "danger"),
    CRITICAL("Critical", "dark");

    private final String displayName;
    private final String badgeColor;

    RiskLevel(String displayName, String badgeColor) {
        this.displayName = displayName;
        this.badgeColor = badgeColor;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeColor() { return badgeColor; }
}
