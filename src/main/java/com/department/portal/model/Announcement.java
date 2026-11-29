package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;

import java.time.LocalDateTime;

@Entity
@Table(name = "announcements")
public class Announcement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 200)
    @NotBlank(message = "Title is required")
    private String title;

    @Column(columnDefinition = "TEXT", nullable = false)
    @NotBlank(message = "Content is required")
    private String content;

    /** Null = global broadcast to all courses */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id")
    private Course targetCourse;

    /** The staff member who published the announcement */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "author_id")
    private User author;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    public Announcement() {
    }

    public Announcement(Long id, String title, String content, Course targetCourse, User author, LocalDateTime createdAt) {
        this.id = id;
        this.title = title;
        this.content = content;
        this.targetCourse = targetCourse;
        this.author = author;
        this.createdAt = createdAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.createdAt == null) {
            this.createdAt = LocalDateTime.now();
        }
    }

    /** True when the announcement is a global broadcast (not targeted at one course). */
    public boolean isGlobal() {
        return this.targetCourse == null;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }

    public Course getTargetCourse() { return targetCourse; }
    public void setTargetCourse(Course targetCourse) { this.targetCourse = targetCourse; }

    public User getAuthor() { return author; }
    public void setAuthor(User author) { this.author = author; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String title;
        private String content;
        private Course targetCourse;
        private User author;
        private LocalDateTime createdAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder title(String title) { this.title = title; return this; }
        public Builder content(String content) { this.content = content; return this; }
        public Builder targetCourse(Course targetCourse) { this.targetCourse = targetCourse; return this; }
        public Builder author(User author) { this.author = author; return this; }
        public Builder createdAt(LocalDateTime createdAt) { this.createdAt = createdAt; return this; }
        public Announcement build() {
            return new Announcement(id, title, content, targetCourse, author, createdAt);
        }
    }

    @Override
    public String toString() {
        return "Announcement{id=" + id + ", title='" + title + "', isGlobal=" + isGlobal() + '}';
    }
}
