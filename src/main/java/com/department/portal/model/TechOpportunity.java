package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "tech_opportunities")
public class TechOpportunity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Title is required")
    private String title;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    @NotNull(message = "Category is required")
    private OpportunityCategory category = OpportunityCategory.INDUSTRIAL_ATTACHMENT;

    @Column(nullable = false, length = 150)
    @NotBlank(message = "Organization is required")
    private String organization;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "application_link", length = 500)
    private String applicationLink;

    @Column
    private LocalDate deadline;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "posted_by")
    private User postedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public TechOpportunity() {
    }

    public TechOpportunity(Long id, String title, OpportunityCategory category, String organization,
                           String description, String applicationLink, LocalDate deadline,
                           User postedBy, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.category = category != null ? category : OpportunityCategory.INDUSTRIAL_ATTACHMENT;
        this.organization = organization;
        this.description = description;
        this.applicationLink = applicationLink;
        this.deadline = deadline;
        this.postedBy = postedBy;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public OpportunityCategory getCategory() { return category; }
    public void setCategory(OpportunityCategory category) { this.category = category; }

    public String getOrganization() { return organization; }
    public void setOrganization(String organization) { this.organization = organization; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getApplicationLink() { return applicationLink; }
    public void setApplicationLink(String applicationLink) { this.applicationLink = applicationLink; }

    public LocalDate getDeadline() { return deadline; }
    public void setDeadline(LocalDate deadline) { this.deadline = deadline; }

    public User getPostedBy() { return postedBy; }
    public void setPostedBy(User postedBy) { this.postedBy = postedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String title;
        private OpportunityCategory category = OpportunityCategory.INDUSTRIAL_ATTACHMENT;
        private String organization;
        private String description;
        private String applicationLink;
        private LocalDate deadline;
        private User postedBy;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder category(OpportunityCategory category) { this.category = category; return this; }
        public Builder organization(String organization) { this.organization = organization; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder applicationLink(String applicationLink) { this.applicationLink = applicationLink; return this; }
        public Builder deadline(LocalDate deadline) { this.deadline = deadline; return this; }
        public Builder postedBy(User postedBy) { this.postedBy = postedBy; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public TechOpportunity build() {
            return new TechOpportunity(id, title, category, organization, description,
                    applicationLink, deadline, postedBy, createdAt);
        }
    }
}
