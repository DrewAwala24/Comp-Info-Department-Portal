package com.department.portal.model;

public enum MilestoneStage {
    PROPOSAL("Proposal"),
    SYSTEM_DESIGN("System Design"),
    PROTOTYPE("Prototype"),
    FINAL_DOCUMENTATION("Final Documentation");

    private final String label;

    MilestoneStage(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
