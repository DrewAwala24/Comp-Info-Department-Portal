package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "project_archives")
public class ProjectArchive {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "project_title", nullable = false, length = 200)
    @NotBlank(message = "Project title is required")
    private String projectTitle;

    @Column(name = "student_names", columnDefinition = "TEXT", nullable = false)
    @NotBlank(message = "Student names are required")
    private String studentNames;

    @Column(name = "cohort_code", length = 40)
    private String cohortCode;

    @Column(name = "tvet_level", length = 30)
    private String tvetLevel;

    @Column(name = "tech_stack", length = 300)
    private String techStack;

    @Column(name = "abstract_summary", columnDefinition = "TEXT")
    private String abstractSummary;

    @Column(name = "github_or_demo_url", length = 500)
    private String githubOrDemoUrl;

    @Column(name = "completion_year", nullable = false)
    private int completionYear;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "approved_by")
    private User approvedBy;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    public ProjectArchive() {
    }

    public ProjectArchive(Long id, String projectTitle, String studentNames, String cohortCode,
                          String tvetLevel, String techStack, String abstractSummary,
                          String githubOrDemoUrl, int completionYear, User approvedBy,
                          LocalDateTime createdAt) {
        this.id = id;
        this.projectTitle = projectTitle;
        this.studentNames = studentNames;
        this.cohortCode = cohortCode;
        this.tvetLevel = tvetLevel;
        this.techStack = techStack;
        this.abstractSummary = abstractSummary;
        this.githubOrDemoUrl = githubOrDemoUrl;
        this.completionYear = completionYear;
        this.approvedBy = approvedBy;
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

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public String getStudentNames() { return studentNames; }
    public void setStudentNames(String studentNames) { this.studentNames = studentNames; }

    public String getCohortCode() { return cohortCode; }
    public void setCohortCode(String cohortCode) { this.cohortCode = cohortCode; }

    public String getTvetLevel() { return tvetLevel; }
    public void setTvetLevel(String tvetLevel) { this.tvetLevel = tvetLevel; }

    public String getTechStack() { return techStack; }
    public void setTechStack(String techStack) { this.techStack = techStack; }

    public String getAbstractSummary() { return abstractSummary; }
    public void setAbstractSummary(String abstractSummary) { this.abstractSummary = abstractSummary; }

    public String getGithubOrDemoUrl() { return githubOrDemoUrl; }
    public void setGithubOrDemoUrl(String githubOrDemoUrl) { this.githubOrDemoUrl = githubOrDemoUrl; }

    public int getCompletionYear() { return completionYear; }
    public void setCompletionYear(int completionYear) { this.completionYear = completionYear; }

    public User getApprovedBy() { return approvedBy; }
    public void setApprovedBy(User approvedBy) { this.approvedBy = approvedBy; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String projectTitle;
        private String studentNames;
        private String cohortCode;
        private String tvetLevel;
        private String techStack;
        private String abstractSummary;
        private String githubOrDemoUrl;
        private int completionYear;
        private User approvedBy;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder projectTitle(String projectTitle) { this.projectTitle = projectTitle; return this; }
        public Builder studentNames(String studentNames) { this.studentNames = studentNames; return this; }
        public Builder cohortCode(String cohortCode) { this.cohortCode = cohortCode; return this; }
        public Builder tvetLevel(String tvetLevel) { this.tvetLevel = tvetLevel; return this; }
        public Builder techStack(String techStack) { this.techStack = techStack; return this; }
        public Builder abstractSummary(String abstractSummary) { this.abstractSummary = abstractSummary; return this; }
        public Builder githubOrDemoUrl(String githubOrDemoUrl) { this.githubOrDemoUrl = githubOrDemoUrl; return this; }
        public Builder completionYear(int completionYear) { this.completionYear = completionYear; return this; }
        public Builder approvedBy(User approvedBy) { this.approvedBy = approvedBy; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public ProjectArchive build() {
            return new ProjectArchive(id, projectTitle, studentNames, cohortCode, tvetLevel,
                    techStack, abstractSummary, githubOrDemoUrl, completionYear, approvedBy, createdAt);
        }
    }
}
