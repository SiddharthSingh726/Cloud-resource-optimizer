package com.optimizer.model.enums;

public enum CloudProvider {
    AWS("Amazon Web Services"),
    AZURE("Microsoft Azure");

    private final String displayName;

    CloudProvider(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
