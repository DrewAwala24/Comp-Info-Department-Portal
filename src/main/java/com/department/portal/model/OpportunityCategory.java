package com.department.portal.model;

public enum OpportunityCategory {
    INDUSTRIAL_ATTACHMENT("Industrial Attachment"),
    HACKATHON("Hackathon"),
    TECH_WORKSHOP("Tech Workshop");

    private final String label;

    OpportunityCategory(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
