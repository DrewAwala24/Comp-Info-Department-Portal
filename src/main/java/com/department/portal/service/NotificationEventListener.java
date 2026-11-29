package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.Notification;
import com.department.portal.model.Role;
import com.department.portal.model.User;
import com.department.portal.repository.NotificationRepository;
import com.department.portal.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.event.EventListener;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.util.Collections;
import java.util.List;

@Component
public class NotificationEventListener {

    private static final Logger log = LoggerFactory.getLogger(NotificationEventListener.class);

    private final UserRepository userRepository;
    private final NotificationRepository notificationRepository;
    private final EmailService emailService;

    /** When set (local Gmail testing), every alert email goes to this inbox only. */
    @Value("${app.mail.deliver-to:}")
    private String deliverTo;

    public NotificationEventListener(UserRepository userRepository,
                                     NotificationRepository notificationRepository,
                                     EmailService emailService) {
        this.userRepository = userRepository;
        this.notificationRepository = notificationRepository;
        this.emailService = emailService;
    }

    @Async
    @EventListener
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void handleDepartmentNotification(DepartmentNotificationEvent event) {
        List<User> recipients = resolveRecipients(event);
        if (recipients.isEmpty()) {
            log.debug("No active student recipients found for notification '{}'", event.getTitle());
            return;
        }

        String safeTitle = event.getTitle() != null && event.getTitle().length() > 150
                ? event.getTitle().substring(0, 147) + "..."
                : event.getTitle();

        List<Notification> notifications = recipients.stream()
                .map(student -> Notification.builder()
                        .recipient(student)
                        .sender(event.getSender())
                        .category(event.getCategory())
                        .title(safeTitle)
                        .message(event.getMessage())
                        .actionUrl(event.getActionUrl())
                        .read(false)
                        .build())
                .toList();

        notificationRepository.saveAll(notifications);

        String subject = "[Kitale Poly C&I] " + safeTitle;
        String emailBody = buildEmailBody(event);

        if (deliverTo != null && !deliverTo.isBlank()) {
            emailService.sendNotificationEmail(deliverTo.trim(), subject, emailBody);
            log.info("Email for '{}' routed to configured inbox {}", safeTitle, deliverTo.trim());
        } else {
            for (User student : recipients) {
                if (student.isNotifyEmail() && student.getEmail() != null && !student.getEmail().isBlank()) {
                    try {
                        emailService.sendNotificationEmail(student.getEmail(), subject, emailBody);
                    } catch (Exception ex) {
                        log.warn("Email dispatch failed for {}: {}", student.getEmail(), ex.getMessage());
                    }
                }
            }
        }

        log.info("Dispatched {} in-app notification(s) for category {} ('{}')",
                notifications.size(), event.getCategory(), safeTitle);
    }

    private List<User> resolveRecipients(DepartmentNotificationEvent event) {
        if (event.getTargetStudent() != null) {
            User student = event.getTargetStudent();
            return student.isEnabled() ? List.of(student) : Collections.emptyList();
        }
        if (event.getTargetCourse() != null) {
            return userRepository.findByCourseIdAndRoleAndEnabledTrue(
                    event.getTargetCourse().getId(), Role.STUDENT);
        }
        return userRepository.findByRoleAndEnabledTrue(Role.STUDENT);
    }

    private String buildEmailBody(DepartmentNotificationEvent event) {
        StringBuilder sb = new StringBuilder();
        sb.append(event.getTitle()).append("\n\n");
        sb.append(event.getMessage()).append("\n\n");
        if (event.getActionUrl() != null && !event.getActionUrl().isBlank()) {
            sb.append("Open in Portal: ").append(event.getActionUrl()).append("\n\n");
        }
        sb.append("--\nKitale National Polytechnic · Computing & Informatics Department");
        return sb.toString();
    }
}
