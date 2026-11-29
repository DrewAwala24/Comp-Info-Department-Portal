package com.department.portal.model;

public enum IssueType {
    HARDWARE("Hardware"),
    SOFTWARE("Software"),
    NETWORK("Network");

    private final String label;

    IssueType(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
