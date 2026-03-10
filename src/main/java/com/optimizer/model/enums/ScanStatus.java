package com.optimizer.model.enums;

public enum ScanStatus {
    RUNNING("Running", "primary"),
    COMPLETED("Completed", "success"),
    FAILED("Failed", "danger");

    private final String displayName;
    private final String badgeColor;

    ScanStatus(String displayName, String badgeColor) {
        this.displayName = displayName;
        this.badgeColor = badgeColor;
    }

    public String getDisplayName() { return displayName; }
    public String getBadgeColor() { return badgeColor; }
}
