package com.department.portal.model;

import jakarta.persistence.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "practical_submissions",
       uniqueConstraints = @UniqueConstraint(name = "uq_task_student", columnNames = {"task_id", "student_id"}))
public class PracticalSubmission {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "task_id", nullable = false)
    private PracticalTask task;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    private User student;

    @Column(name = "file_path", nullable = false, length = 500)
    private String filePath;

    @Column(name = "original_filename", nullable = false, length = 255)
    private String originalFilename;

    @Column(name = "file_size", nullable = false)
    private Long fileSize;

    @Enumerated(EnumType.STRING)
    @Column(name = "competency_status", nullable = false, length = 30)
    private CompetencyStatus competencyStatus = CompetencyStatus.PENDING;

    @Column(name = "lecturer_remarks", columnDefinition = "TEXT")
    private String lecturerRemarks;

    @Column(name = "submitted_at", nullable = false)
    private LocalDateTime submittedAt;

    @Column(name = "graded_at")
    private LocalDateTime gradedAt;

    public PracticalSubmission() {
    }

    public PracticalSubmission(Long id, PracticalTask task, User student, String filePath,
                               String originalFilename, Long fileSize, CompetencyStatus competencyStatus,
                               String lecturerRemarks, LocalDateTime submittedAt, LocalDateTime gradedAt) {
        this.id = id;
        this.task = task;
        this.student = student;
        this.filePath = filePath;
        this.originalFilename = originalFilename;
        this.fileSize = fileSize;
        this.competencyStatus = competencyStatus != null ? competencyStatus : CompetencyStatus.PENDING;
        this.lecturerRemarks = lecturerRemarks;
        this.submittedAt = submittedAt;
        this.gradedAt = gradedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.submittedAt == null) {
            this.submittedAt = LocalDateTime.now();
        }
    }

    public String getFormattedSize() {
        if (fileSize == null) return "0 KB";
        if (fileSize < 1024) return fileSize + " B";
        if (fileSize < 1024 * 1024) return (fileSize / 1024) + " KB";
        return String.format("%.1f MB", fileSize / (1024.0 * 1024.0));
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PracticalTask getTask() { return task; }
    public void setTask(PracticalTask task) { this.task = task; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public String getFilePath() { return filePath; }
    public void setFilePath(String filePath) { this.filePath = filePath; }

    public String getOriginalFilename() { return originalFilename; }
    public void setOriginalFilename(String originalFilename) { this.originalFilename = originalFilename; }

    public Long getFileSize() { return fileSize; }
    public void setFileSize(Long fileSize) { this.fileSize = fileSize; }

    public CompetencyStatus getCompetencyStatus() { return competencyStatus; }
    public void setCompetencyStatus(CompetencyStatus competencyStatus) { this.competencyStatus = competencyStatus; }

    public String getLecturerRemarks() { return lecturerRemarks; }
    public void setLecturerRemarks(String lecturerRemarks) { this.lecturerRemarks = lecturerRemarks; }

    public LocalDateTime getSubmittedAt() { return submittedAt; }
    public void setSubmittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; }

    public LocalDateTime getGradedAt() { return gradedAt; }
    public void setGradedAt(LocalDateTime gradedAt) { this.gradedAt = gradedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private PracticalTask task;
        private User student;
        private String filePath;
        private String originalFilename;
        private Long fileSize;
        private CompetencyStatus competencyStatus = CompetencyStatus.PENDING;
        private String lecturerRemarks;
        private LocalDateTime submittedAt;
        private LocalDateTime gradedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder task(PracticalTask task) { this.task = task; return this; }
        public Builder student(User student) { this.student = student; return this; }
        public Builder filePath(String filePath) { this.filePath = filePath; return this; }
        public Builder originalFilename(String originalFilename) { this.originalFilename = originalFilename; return this; }
        public Builder fileSize(Long fileSize) { this.fileSize = fileSize; return this; }
        public Builder competencyStatus(CompetencyStatus competencyStatus) { this.competencyStatus = competencyStatus; return this; }
        public Builder lecturerRemarks(String lecturerRemarks) { this.lecturerRemarks = lecturerRemarks; return this; }
        public Builder submittedAt(LocalDateTime submittedAt) { this.submittedAt = submittedAt; return this; }
        public Builder gradedAt(LocalDateTime gradedAt) { this.gradedAt = gradedAt; return this; }
        public PracticalSubmission build() {
            return new PracticalSubmission(id, task, student, filePath, originalFilename, fileSize,
                    competencyStatus, lecturerRemarks, submittedAt, gradedAt);
        }
    }
}
