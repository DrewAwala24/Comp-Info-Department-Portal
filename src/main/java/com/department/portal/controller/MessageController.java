package com.department.portal.controller;

import com.department.portal.model.Role;
import com.department.portal.model.User;
import com.department.portal.service.CourseService;
import com.department.portal.service.NotificationService;
import com.department.portal.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.util.List;

@Controller
@RequestMapping("/messages")
@PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
public class MessageController {

    private final NotificationService notificationService;
    private final CourseService courseService;
    private final UserService userService;

    public MessageController(NotificationService notificationService,
                             CourseService courseService,
                             UserService userService) {
        this.notificationService = notificationService;
        this.courseService = courseService;
        this.userService = userService;
    }

    @GetMapping("/compose")
    public String showComposeForm(Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        List<User> students = userService.getUsersByRole(Role.STUDENT);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("students", students);
        model.addAttribute("activePage", "messages");
        return "messages/compose";
    }

    @PostMapping("/compose")
    public String sendMessage(@RequestParam("scope") String scope,
                              @RequestParam(value = "courseId", required = false) Long courseId,
                              @RequestParam(value = "studentUsername", required = false) String studentUsername,
                              @RequestParam("title") String title,
                              @RequestParam("message") String message,
                              Principal principal,
                              RedirectAttributes ra) {
        User sender = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found."));
        try {
            notificationService.sendDirectMessage(sender, scope, courseId, studentUsername, title, message);
            ra.addFlashAttribute("successMsg", "Departmental message dispatched to target student(s).");
        } catch (AccessDeniedException | IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/messages/compose";
    }
}
