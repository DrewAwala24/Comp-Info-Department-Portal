package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.*;
import com.department.portal.repository.CourseRepository;
import com.department.portal.repository.NotificationRepository;
import com.department.portal.repository.UserRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional(readOnly = true)
public class NotificationService {

    private final NotificationRepository notificationRepository;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ApplicationEventPublisher eventPublisher;

    public NotificationService(NotificationRepository notificationRepository,
                               UserRepository userRepository,
                               CourseRepository courseRepository,
                               ApplicationEventPublisher eventPublisher) {
        this.notificationRepository = notificationRepository;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.eventPublisher = eventPublisher;
    }

    public long getUnreadCount(Long recipientId) {
        return notificationRepository.countByRecipientIdAndReadFalse(recipientId);
    }

    public List<Notification> getRecentNotifications(Long recipientId) {
        return notificationRepository.findTop5ByRecipientIdOrderByCreatedAtDesc(recipientId);
    }

    public List<Notification> getNotifications(Long recipientId, String filter) {
        if (filter == null || filter.equalsIgnoreCase("all")) {
            return notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        }
        return switch (filter.toLowerCase()) {
            case "unread" -> notificationRepository.findByRecipientIdAndReadFalseOrderByCreatedAtDesc(recipientId);
            case "timetable" -> notificationRepository.findByRecipientIdAndCategoryOrderByCreatedAtDesc(
                    recipientId, NotificationCategory.TIMETABLE);
            case "results" -> notificationRepository.findByRecipientIdAndCategoryOrderByCreatedAtDesc(
                    recipientId, NotificationCategory.RESULTS);
            case "department" -> notificationRepository.findByRecipientIdAndCategoryInOrderByCreatedAtDesc(
                    recipientId, List.of(NotificationCategory.ANNOUNCEMENT, NotificationCategory.DIRECT_MESSAGE));
            default -> notificationRepository.findByRecipientIdOrderByCreatedAtDesc(recipientId);
        };
    }

    @Transactional
    public String markAsReadAndGetRedirect(Long notificationId, Long currentUserId) {
        Notification notification = notificationRepository.findById(notificationId)
                .orElseThrow(() -> new IllegalArgumentException("Notification not found."));

        if (!notification.getRecipient().getId().equals(currentUserId)) {
            throw new AccessDeniedException("You cannot access another user's notification.");
        }

        if (!notification.isRead()) {
            notification.setRead(true);
            notificationRepository.save(notification);
        }

        String url = notification.getActionUrl();
        return (url != null && !url.isBlank() && url.startsWith("/")) ? url : "/notifications";
    }

    @Transactional
    public int markAllAsRead(Long currentUserId) {
        return notificationRepository.markAllAsReadForRecipient(currentUserId);
    }

    public void sendDirectMessage(User sender,
                                  String scope,
                                  Long courseId,
                                  String studentUsername,
                                  String title,
                                  String message) {
        if (title == null || title.isBlank() || message == null || message.isBlank()) {
            throw new IllegalArgumentException("Title and message are required.");
        }

        Course targetCourse = null;
        User targetStudent = null;

        if ("ALL".equalsIgnoreCase(scope)) {
            if (sender.getRole() != Role.ADMIN) {
                throw new AccessDeniedException("Only the HOD (Admin) can message all students in the department.");
            }
        } else if ("COHORT".equalsIgnoreCase(scope)) {
            if (courseId == null) {
                throw new IllegalArgumentException("Please select a target TVET cohort.");
            }
            targetCourse = courseRepository.findById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Selected cohort was not found."));
        } else if ("STUDENT".equalsIgnoreCase(scope)) {
            if (studentUsername == null || studentUsername.isBlank()) {
                throw new IllegalArgumentException("Please enter the student's admission number / username.");
            }
            targetStudent = userRepository.findByUsername(studentUsername.trim())
                    .filter(u -> u.getRole() == Role.STUDENT)
                    .orElseThrow(() -> new IllegalArgumentException(
                            "No student found with admission number '" + studentUsername.trim() + "'."));
        } else {
            throw new IllegalArgumentException("Invalid message target scope.");
        }

        eventPublisher.publishEvent(new DepartmentNotificationEvent(
                NotificationCategory.DIRECT_MESSAGE,
                title.trim(),
                message.trim(),
                "/notifications",
                targetCourse,
                targetStudent,
                sender
        ));
    }
}
