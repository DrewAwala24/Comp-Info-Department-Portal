package com.department.portal.model;

public enum CompetencyStatus {
    PENDING("Pending Review"),
    COMPETENT("Competent (C)"),
    NOT_YET_COMPETENT("Not Yet Competent (NYC)");

    private final String displayName;

    CompetencyStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
