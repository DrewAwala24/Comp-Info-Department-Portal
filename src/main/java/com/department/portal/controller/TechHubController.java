package com.department.portal.controller;

import com.department.portal.model.OpportunityCategory;
import com.department.portal.model.User;
import com.department.portal.service.TechHubService;
import com.department.portal.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;

@Controller
@RequestMapping("/tech-hub")
public class TechHubController {

    private final TechHubService techHubService;
    private final UserService userService;

    public TechHubController(TechHubService techHubService, UserService userService) {
        this.techHubService = techHubService;
        this.userService = userService;
    }

    @GetMapping
    public String index(@RequestParam(value = "tab", defaultValue = "attachments") String tab,
                        Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activePage", "tech-hub");
        model.addAttribute("activeTab", tab);
        model.addAttribute("attachments", techHubService.getOpportunitiesByCategory(OpportunityCategory.INDUSTRIAL_ATTACHMENT));
        model.addAttribute("hackathons", techHubService.getOpportunitiesByCategory(OpportunityCategory.HACKATHON));
        model.addAttribute("workshops", techHubService.getOpportunitiesByCategory(OpportunityCategory.TECH_WORKSHOP));
        model.addAttribute("archives", techHubService.getAllArchives());
        model.addAttribute("categories", OpportunityCategory.values());
        return "tech-hub/index";
    }

    @PostMapping("/opportunities")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String createOpportunity(@RequestParam("title") String title,
                                    @RequestParam("category") OpportunityCategory category,
                                    @RequestParam("organization") String organization,
                                    @RequestParam(value = "description", required = false) String description,
                                    @RequestParam(value = "applicationLink", required = false) String applicationLink,
                                    @RequestParam(value = "deadline", required = false)
                                    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate deadline,
                                    Principal principal,
                                    RedirectAttributes ra) {
        User poster = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        techHubService.createOpportunity(title, category, organization, description, applicationLink, deadline, poster);
        ra.addFlashAttribute("successMsg", "Tech opportunity published.");
        String tab = category == OpportunityCategory.HACKATHON ? "hackathons" : "attachments";
        return "redirect:/tech-hub?tab=" + tab;
    }

    @PostMapping("/opportunities/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String deleteOpportunity(@PathVariable Long id, RedirectAttributes ra) {
        techHubService.deleteOpportunity(id);
        ra.addFlashAttribute("successMsg", "Opportunity removed.");
        return "redirect:/tech-hub";
    }

    @PostMapping("/archives")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String createArchive(@RequestParam("projectTitle") String projectTitle,
                                @RequestParam("studentNames") String studentNames,
                                @RequestParam(value = "cohortCode", required = false) String cohortCode,
                                @RequestParam(value = "tvetLevel", required = false) String tvetLevel,
                                @RequestParam(value = "techStack", required = false) String techStack,
                                @RequestParam(value = "abstractSummary", required = false) String abstractSummary,
                                @RequestParam(value = "githubOrDemoUrl", required = false) String githubOrDemoUrl,
                                @RequestParam("completionYear") int completionYear,
                                Principal principal,
                                RedirectAttributes ra) {
        User approver = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        techHubService.addProjectArchive(projectTitle, studentNames, cohortCode, tvetLevel,
                techStack, abstractSummary, githubOrDemoUrl, completionYear, approver);
        ra.addFlashAttribute("successMsg", "Capstone project added to Department Showcase.");
        return "redirect:/tech-hub?tab=archives";
    }

    @PostMapping("/archives/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String deleteArchive(@PathVariable Long id, RedirectAttributes ra) {
        techHubService.deleteArchive(id);
        ra.addFlashAttribute("successMsg", "Project archive entry removed.");
        return "redirect:/tech-hub?tab=archives";
    }
}
