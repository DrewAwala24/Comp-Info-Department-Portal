package com.department.portal.model;

public enum MaterialCategory {
    LECTURE_NOTES("Lecture Notes / Slides"),
    LAB_MANUAL("Practical Lab Manual"),
    KNEC_PAST_PAPER("KNEC Past Paper"),
    CDACC_GUIDE("CDACC Assessment Guide");

    private final String displayName;

    MaterialCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
