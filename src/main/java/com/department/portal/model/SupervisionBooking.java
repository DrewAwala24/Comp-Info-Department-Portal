package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;

@Entity
@Table(name = "supervision_bookings")
public class SupervisionBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "slot_id", nullable = false)
    @NotNull(message = "Consultation slot is required")
    private ConsultationSlot slot;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "student_id", nullable = false)
    @NotNull(message = "Student is required")
    private User student;

    @Column(name = "project_title", nullable = false, length = 200)
    @NotBlank(message = "Project title is required")
    private String projectTitle;

    @Enumerated(EnumType.STRING)
    @Column(name = "milestone_stage", nullable = false, length = 30)
    @NotNull(message = "Milestone stage is required")
    private MilestoneStage milestoneStage = MilestoneStage.PROPOSAL;

    @Column(name = "agenda_notes", columnDefinition = "TEXT")
    private String agendaNotes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status = BookingStatus.BOOKED;

    @Column(name = "booked_at", nullable = false, updatable = false)
    private LocalDateTime bookedAt;

    public SupervisionBooking() {
    }

    public SupervisionBooking(Long id, ConsultationSlot slot, User student, String projectTitle,
                              MilestoneStage milestoneStage, String agendaNotes,
                              BookingStatus status, LocalDateTime bookedAt) {
        this.id = id;
        this.slot = slot;
        this.student = student;
        this.projectTitle = projectTitle;
        this.milestoneStage = milestoneStage != null ? milestoneStage : MilestoneStage.PROPOSAL;
        this.agendaNotes = agendaNotes;
        this.status = status != null ? status : BookingStatus.BOOKED;
        this.bookedAt = bookedAt;
    }

    @PrePersist
    protected void onCreate() {
        if (this.bookedAt == null) {
            this.bookedAt = LocalDateTime.now();
        }
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public ConsultationSlot getSlot() { return slot; }
    public void setSlot(ConsultationSlot slot) { this.slot = slot; }

    public User getStudent() { return student; }
    public void setStudent(User student) { this.student = student; }

    public String getProjectTitle() { return projectTitle; }
    public void setProjectTitle(String projectTitle) { this.projectTitle = projectTitle; }

    public MilestoneStage getMilestoneStage() { return milestoneStage; }
    public void setMilestoneStage(MilestoneStage milestoneStage) { this.milestoneStage = milestoneStage; }

    public String getAgendaNotes() { return agendaNotes; }
    public void setAgendaNotes(String agendaNotes) { this.agendaNotes = agendaNotes; }

    public BookingStatus getStatus() { return status; }
    public void setStatus(BookingStatus status) { this.status = status; }

    public LocalDateTime getBookedAt() { return bookedAt; }
    public void setBookedAt(LocalDateTime bookedAt) { this.bookedAt = bookedAt; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private ConsultationSlot slot;
        private User student;
        private String projectTitle;
        private MilestoneStage milestoneStage = MilestoneStage.PROPOSAL;
        private String agendaNotes;
        private BookingStatus status = BookingStatus.BOOKED;
        private LocalDateTime bookedAt;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder slot(ConsultationSlot slot) { this.slot = slot; return this; }
        public Builder student(User student) { this.student = student; return this; }
        public Builder projectTitle(String projectTitle) { this.projectTitle = projectTitle; return this; }
        public Builder milestoneStage(MilestoneStage milestoneStage) { this.milestoneStage = milestoneStage; return this; }
        public Builder agendaNotes(String agendaNotes) { this.agendaNotes = agendaNotes; return this; }
        public Builder status(BookingStatus status) { this.status = status; return this; }
        public Builder bookedAt(LocalDateTime bookedAt) { this.bookedAt = bookedAt; return this; }
        public SupervisionBooking build() {
            return new SupervisionBooking(id, slot, student, projectTitle, milestoneStage,
                    agendaNotes, status, bookedAt);
        }
    }
}
