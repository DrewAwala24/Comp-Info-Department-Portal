package com.department.portal.model;

public enum NotificationCategory {
    TIMETABLE("Timetable", "bg-primary"),
    RESULTS("Results", "bg-success"),
    ANNOUNCEMENT("Announcement", "bg-warning text-dark"),
    DIRECT_MESSAGE("Direct Message", "bg-info text-dark");

    private final String label;
    private final String badgeClass;

    NotificationCategory(String label, String badgeClass) {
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
