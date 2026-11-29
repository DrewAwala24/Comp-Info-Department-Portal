package com.department.portal.controller;

import com.department.portal.model.User;
import com.department.portal.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/profile")
public class ProfileController {

    private final UserService userService;

    public ProfileController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public String showProfile(Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activePage", "profile");
        return "profile";
    }

    @PostMapping
    public String updateProfile(@RequestParam("email") String email,
                                @RequestParam(value = "currentPassword", required = false) String currentPassword,
                                @RequestParam(value = "newPassword", required = false) String newPassword,
                                @RequestParam(value = "notifyEmail", defaultValue = "false") boolean notifyEmail,
                                Principal principal,
                                RedirectAttributes ra) {
        try {
            userService.updateProfile(principal.getName(), email, currentPassword, newPassword, notifyEmail);
            ra.addFlashAttribute("successMsg", "Profile updated successfully.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/profile";
    }
}
