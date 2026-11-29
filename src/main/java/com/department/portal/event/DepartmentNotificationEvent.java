package com.department.portal.event;

import com.department.portal.model.Course;
import com.department.portal.model.NotificationCategory;
import com.department.portal.model.User;

/**
 * Domain event published whenever a departmental action should trigger
 * student in-app notifications and optional email alerts.
 */
public class DepartmentNotificationEvent {

    private final NotificationCategory category;
    private final String title;
    private final String message;
    private final String actionUrl;
    private final Course targetCourse;
    private final User targetStudent;
    private final User sender;

    public DepartmentNotificationEvent(NotificationCategory category,
                                       String title,
                                       String message,
                                       String actionUrl,
                                       Course targetCourse,
                                       User targetStudent,
                                       User sender) {
        this.category = category;
        this.title = title;
        this.message = message;
        this.actionUrl = actionUrl;
        this.targetCourse = targetCourse;
        this.targetStudent = targetStudent;
        this.sender = sender;
    }

    public NotificationCategory getCategory() { return category; }
    public String getTitle() { return title; }
    public String getMessage() { return message; }
    public String getActionUrl() { return actionUrl; }
    public Course getTargetCourse() { return targetCourse; }
    public User getTargetStudent() { return targetStudent; }
    public User getSender() { return sender; }
}
