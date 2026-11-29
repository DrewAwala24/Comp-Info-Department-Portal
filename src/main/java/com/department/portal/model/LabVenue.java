package com.department.portal.model;

/**
 * Standardized Computing & Informatics venues at Kitale National Polytechnic.
 */
public enum LabVenue {
    SOFTWARE_LAB_1("Software Lab 1"),
    SOFTWARE_LAB_2("Software Lab 2"),
    HARDWARE_NETWORKING_LAB("Hardware & Networking Lab"),
    CISCO_LAB("Cisco Lab"),
    LECTURE_HALL_A("Lecture Hall A"),
    LECTURE_HALL_B("Lecture Hall B");

    private final String label;

    LabVenue(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
