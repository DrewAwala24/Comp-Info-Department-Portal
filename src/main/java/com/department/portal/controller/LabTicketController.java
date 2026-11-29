package com.department.portal.controller;

import com.department.portal.model.IssueType;
import com.department.portal.model.LabVenue;
import com.department.portal.model.Role;
import com.department.portal.model.TicketStatus;
import com.department.portal.model.User;
import com.department.portal.service.LabTicketService;
import com.department.portal.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;

@Controller
@RequestMapping("/labs/tickets")
public class LabTicketController {

    private final LabTicketService ticketService;
    private final UserService userService;

    public LabTicketController(LabTicketService ticketService, UserService userService) {
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @GetMapping
    public String listTickets(Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        boolean canReport = currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.LECTURER
                || currentUser.isClassRep();

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("canReport", canReport);
        model.addAttribute("tickets", ticketService.getAllTickets());
        model.addAttribute("venues", LabVenue.values());
        model.addAttribute("issueTypes", IssueType.values());
        model.addAttribute("statuses", TicketStatus.values());
        model.addAttribute("activePage", "lab-tickets");
        return "labs/tickets";
    }

    @PostMapping
    public String createTicket(@RequestParam("venue") String venue,
                               @RequestParam(value = "workstationLabel", required = false) String workstationLabel,
                               @RequestParam(value = "issueType", defaultValue = "HARDWARE") IssueType issueType,
                               @RequestParam("title") String title,
                               @RequestParam("description") String description,
                               Principal principal,
                               RedirectAttributes ra) {
        User reporter = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        if (reporter.getRole() == Role.STUDENT && !reporter.isClassRep()) {
            throw new AccessDeniedException("Only staff or designated Class Reps can report lab issues.");
        }

        ticketService.createTicket(venue, title, description, workstationLabel, issueType, reporter);
        ra.addFlashAttribute("successMsg", "Lab fault ticket logged for " + venue + ".");
        return "redirect:/labs/tickets";
    }

    @PostMapping("/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam("status") TicketStatus status,
                               @RequestParam(value = "resolutionNotes", required = false) String resolutionNotes,
                               RedirectAttributes ra) {
        ticketService.updateTicketStatus(id, status, resolutionNotes);
        ra.addFlashAttribute("successMsg", "Ticket status updated to " + status.getDisplayName() + ".");
        return "redirect:/labs/tickets";
    }
}
