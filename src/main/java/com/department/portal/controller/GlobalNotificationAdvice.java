package com.department.portal.controller;

import com.department.portal.model.Notification;
import com.department.portal.model.User;
import com.department.portal.service.NotificationService;
import com.department.portal.service.UserService;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ModelAttribute;

import java.security.Principal;
import java.util.Collections;
import java.util.List;

@ControllerAdvice
public class GlobalNotificationAdvice {

    private final NotificationService notificationService;
    private final UserService userService;

    public GlobalNotificationAdvice(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @ModelAttribute("unreadCount")
    public long unreadCount(Principal principal) {
        if (principal == null) return 0L;
        return userService.getUserByUsername(principal.getName())
                .map(u -> notificationService.getUnreadCount(u.getId()))
                .orElse(0L);
    }

    @ModelAttribute("recentNotifications")
    public List<Notification> recentNotifications(Principal principal) {
        if (principal == null) return Collections.emptyList();
        return userService.getUserByUsername(principal.getName())
                .map(u -> notificationService.getRecentNotifications(u.getId()))
                .orElse(Collections.emptyList());
    }
}
