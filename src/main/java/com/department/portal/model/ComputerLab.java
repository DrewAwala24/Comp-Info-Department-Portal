package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

@Entity
@Table(name = "computer_labs")
public class ComputerLab {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 80)
    @NotBlank(message = "Lab name is required")
    private String name;

    @Column(nullable = false)
    private int capacity = 30;

    @Column(name = "software_summary", columnDefinition = "TEXT")
    private String softwareSummary;

    @Column(name = "is_active", nullable = false)
    private boolean isActive = true;

    public ComputerLab() {
    }

    public ComputerLab(Long id, String name, int capacity, String softwareSummary, boolean isActive) {
        this.id = id;
        this.name = name;
        this.capacity = capacity;
        this.softwareSummary = softwareSummary;
        this.isActive = isActive;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public int getCapacity() { return capacity; }
    public void setCapacity(int capacity) { this.capacity = capacity; }

    public String getSoftwareSummary() { return softwareSummary; }
    public void setSoftwareSummary(String softwareSummary) { this.softwareSummary = softwareSummary; }

    public boolean isActive() { return isActive; }
    public void setActive(boolean active) { isActive = active; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String name;
        private int capacity = 30;
        private String softwareSummary;
        private boolean isActive = true;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder name(String name) { this.name = name; return this; }
        public Builder capacity(int capacity) { this.capacity = capacity; return this; }
        public Builder softwareSummary(String softwareSummary) { this.softwareSummary = softwareSummary; return this; }
        public Builder isActive(boolean isActive) { this.isActive = isActive; return this; }
        public ComputerLab build() {
            return new ComputerLab(id, name, capacity, softwareSummary, isActive);
        }
    }
}
