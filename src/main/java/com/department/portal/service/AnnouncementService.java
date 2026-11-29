package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.Announcement;
import com.department.portal.model.NotificationCategory;
import com.department.portal.repository.AnnouncementRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class AnnouncementService {

    private static final Logger log = LoggerFactory.getLogger(AnnouncementService.class);

    private final AnnouncementRepository announcementRepository;
    private final ApplicationEventPublisher eventPublisher;

    public AnnouncementService(AnnouncementRepository announcementRepository,
                               ApplicationEventPublisher eventPublisher) {
        this.announcementRepository = announcementRepository;
        this.eventPublisher = eventPublisher;
    }

    public List<Announcement> getAllAnnouncements() {
        return announcementRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<Announcement> getAnnouncementsForCourse(Long courseId) {
        return announcementRepository.findByTargetCourse_IdOrTargetCourseIsNullOrderByCreatedAtDesc(courseId);
    }

    @Transactional
    public Announcement createAnnouncement(Announcement announcement) {
        if (announcement.getCreatedAt() == null) {
            announcement.setCreatedAt(LocalDateTime.now());
        }
        Announcement saved = announcementRepository.save(announcement);

        eventPublisher.publishEvent(new DepartmentNotificationEvent(
                NotificationCategory.ANNOUNCEMENT,
                "Announcement: " + saved.getTitle(),
                saved.getContent(),
                "/announcements",
                saved.getTargetCourse(),
                null,
                saved.getAuthor()
        ));

        log.info("Announcement '{}' created and notification event published.", saved.getTitle());
        return saved;
    }

    @Transactional
    public void deleteAnnouncement(Long id) {
        announcementRepository.deleteById(id);
    }
}
