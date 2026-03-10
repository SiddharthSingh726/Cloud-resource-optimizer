package com.optimizer.model.enums;

public enum RecommendationType {
    TERMINATE("Terminate Resource", "fa-power-off", "danger"),
    RIGHTSIZE("Rightsize Resource", "fa-compress-arrows-alt", "warning"),
    SCHEDULE("Schedule Stop/Start", "fa-clock", "info"),
    SNAPSHOT_DELETE("Snapshot & Delete", "fa-camera", "warning"),
    PURCHASE_SAVINGS_PLAN("Purchase Savings Plan", "fa-piggy-bank", "success");

    private final String displayName;
    private final String icon;
    private final String badgeColor;

    RecommendationType(String displayName, String icon, String badgeColor) {
        this.displayName = displayName;
        this.icon = icon;
        this.badgeColor = badgeColor;
    }

    public String getDisplayName() { return displayName; }
    public String getIcon() { return icon; }
    public String getBadgeColor() { return badgeColor; }
}
