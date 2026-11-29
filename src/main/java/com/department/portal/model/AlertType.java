package com.department.portal.model;

public enum AlertType {
    LAB_CHANGE("Lab Change", "bg-warning text-dark"),
    CLASS_RESCHEDULED("Class Rescheduled", "bg-info text-dark"),
    URGENT_NOTICE("Urgent Notice", "bg-danger text-white");

    private final String label;
    private final String badgeClass;

    AlertType(String label, String badgeClass) {
        this.label = label;
        this.badgeClass = badgeClass;
    }

    public String getLabel() {
        return label;
    }

    public String getBadgeClass() {
        return badgeClass;
    }
}
