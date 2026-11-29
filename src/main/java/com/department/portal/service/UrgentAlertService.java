package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.*;
import com.department.portal.repository.UrgentAlertRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class UrgentAlertService {

    private final UrgentAlertRepository alertRepository;
    private final ApplicationEventPublisher eventPublisher;

    public UrgentAlertService(UrgentAlertRepository alertRepository,
                              ApplicationEventPublisher eventPublisher) {
        this.alertRepository = alertRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<UrgentAlert> getActiveAlertsForUser(User user) {
        LocalDateTime now = LocalDateTime.now();
        if (user != null && user.getRole() == Role.STUDENT && user.getCourse() != null) {
            return alertRepository.findActiveAlertsForCourse(user.getCourse().getId(), now);
        }
        return alertRepository.findActiveAlerts(now);
    }

    public List<UrgentAlert> getAllActiveAlerts() {
        return alertRepository.findActiveAlerts(LocalDateTime.now());
    }

    @Transactional
    public UrgentAlert createAlert(String title, String message, AlertType alertType,
                                   Course course, LocalDateTime expiresAt, User creator) {
        if (creator == null || (!creator.isClassRep()
                && creator.getRole() != Role.ADMIN
                && creator.getRole() != Role.LECTURER)) {
            throw new SecurityException("Only HOD, Lecturers, or designated Class Reps can post urgent alerts.");
        }

        // Class reps can only post for their own cohort if they belong to one
        Course targetCourse = course;
        if (creator.getRole() == Role.STUDENT && creator.isClassRep() && creator.getCourse() != null) {
            targetCourse = creator.getCourse();
        }

        LocalDateTime effectiveExpiry = expiresAt != null ? expiresAt : LocalDateTime.now().plusHours(24);

        UrgentAlert alert = UrgentAlert.builder()
                .title(title.trim())
                .message(message.trim())
                .alertType(alertType != null ? alertType : AlertType.URGENT_NOTICE)
                .course(targetCourse)
                .expiresAt(effectiveExpiry)
                .createdBy(creator)
                .build();

        UrgentAlert saved = alertRepository.save(alert);

        eventPublisher.publishEvent(new DepartmentNotificationEvent(
                NotificationCategory.ANNOUNCEMENT,
                "Urgent: " + saved.getTitle(),
                saved.getMessage(),
                "/dashboard",
                saved.getCourse(),
                null,
                creator
        ));

        return saved;
    }

    @Transactional
    public void deleteAlert(Long id, User requester) {
        UrgentAlert alert = alertRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Alert not found."));
        boolean isAdminOrLecturer = requester.getRole() == Role.ADMIN || requester.getRole() == Role.LECTURER;
        boolean isCreator = alert.getCreatedBy() != null && alert.getCreatedBy().getId().equals(requester.getId());
        if (!isAdminOrLecturer && !isCreator) {
            throw new SecurityException("You are not authorized to delete this alert.");
        }
        alertRepository.delete(alert);
    }
}
