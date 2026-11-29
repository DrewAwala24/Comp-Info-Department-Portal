package com.department.portal.controller;

import com.department.portal.model.User;
import com.department.portal.service.NotificationService;
import com.department.portal.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/notifications")
public class NotificationController {

    private final NotificationService notificationService;
    private final UserService userService;

    public NotificationController(NotificationService notificationService, UserService userService) {
        this.notificationService = notificationService;
        this.userService = userService;
    }

    @GetMapping
    public String listNotifications(@RequestParam(value = "filter", defaultValue = "all") String filter,
                                    Model model,
                                    Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("notifications", notificationService.getNotifications(currentUser.getId(), filter));
        model.addAttribute("activeFilter", filter.toLowerCase());
        model.addAttribute("activePage", "notifications");
        return "notifications";
    }

    @GetMapping("/{id}/open")
    public String openNotification(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        return handleMarkAsRead(id, principal, ra);
    }

    @PostMapping("/{id}/read")
    public String markAsRead(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        return handleMarkAsRead(id, principal, ra);
    }

    @PostMapping("/read-all")
    public String markAllAsRead(Principal principal,
                                @RequestHeader(value = "Referer", required = false) String referer,
                                RedirectAttributes ra) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        int count = notificationService.markAllAsRead(currentUser.getId());
        if (count > 0) {
            ra.addFlashAttribute("successMsg", count + " notification(s) marked as read.");
        }
        return "redirect:/notifications";
    }

    private String handleMarkAsRead(Long id, Principal principal, RedirectAttributes ra) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        try {
            String targetUrl = notificationService.markAsReadAndGetRedirect(id, currentUser.getId());
            return "redirect:" + targetUrl;
        } catch (AccessDeniedException e) {
            ra.addFlashAttribute("errorMsg", "You are not authorized to access that notification.");
            return "redirect:/notifications";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
            return "redirect:/notifications";
        }
    }
}
