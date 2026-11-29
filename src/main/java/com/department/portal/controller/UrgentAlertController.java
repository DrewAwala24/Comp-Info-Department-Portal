package com.department.portal.controller;

import com.department.portal.model.AlertType;
import com.department.portal.model.Course;
import com.department.portal.model.User;
import com.department.portal.service.CourseService;
import com.department.portal.service.UrgentAlertService;
import com.department.portal.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDateTime;

@Controller
@RequestMapping("/alerts")
public class UrgentAlertController {

    private final UrgentAlertService alertService;
    private final CourseService courseService;
    private final UserService userService;

    public UrgentAlertController(UrgentAlertService alertService,
                                 CourseService courseService,
                                 UserService userService) {
        this.alertService = alertService;
        this.courseService = courseService;
        this.userService = userService;
    }

    @PostMapping
    public String createAlert(@RequestParam("title") String title,
                              @RequestParam("message") String message,
                              @RequestParam(value = "alertType", defaultValue = "URGENT_NOTICE") AlertType alertType,
                              @RequestParam(value = "courseId", required = false) Long courseId,
                              @RequestParam(value = "hoursValid", defaultValue = "24") int hoursValid,
                              Principal principal,
                              RedirectAttributes ra) {
        User creator = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Course course = null;
        if (courseId != null) {
            course = courseService.getCourseById(courseId).orElse(null);
        }

        int clampedHours = Math.max(1, Math.min(hoursValid, 168));
        LocalDateTime expiresAt = LocalDateTime.now().plusHours(clampedHours);

        try {
            alertService.createAlert(title, message, alertType, course, expiresAt, creator);
            ra.addFlashAttribute("successMsg", "Urgent alert broadcasted.");
        } catch (SecurityException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/dashboard";
    }

    @PostMapping("/{id}/delete")
    public String deleteAlert(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        User requester = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            alertService.deleteAlert(id, requester);
            ra.addFlashAttribute("successMsg", "Alert removed.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/dashboard";
    }
}
