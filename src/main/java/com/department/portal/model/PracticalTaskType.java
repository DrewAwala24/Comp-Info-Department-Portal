package com.department.portal.model;

public enum PracticalTaskType {
    LAB_SHEET("Lab Sheet"),
    NETWORK_TOPOLOGY("Network Topology"),
    SOURCE_CODE("Source Code"),
    PROJECT_REPORT("Project Report");

    private final String label;

    PracticalTaskType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
