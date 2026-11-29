package com.department.portal.controller;

import com.department.portal.model.IssueType;
import com.department.portal.model.Role;
import com.department.portal.model.TicketStatus;
import com.department.portal.model.User;
import com.department.portal.service.ComputerLabService;
import com.department.portal.service.LabTicketService;
import com.department.portal.service.UserService;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;

@Controller
@RequestMapping("/labs")
public class LabBoardController {

    private final ComputerLabService labService;
    private final LabTicketService ticketService;
    private final UserService userService;

    public LabBoardController(ComputerLabService labService,
                              LabTicketService ticketService,
                              UserService userService) {
        this.labService = labService;
        this.ticketService = ticketService;
        this.userService = userService;
    }

    @GetMapping
    public String labBoard(Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        boolean canReport = currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.LECTURER
                || currentUser.isClassRep();

        ZonedDateTime nowEat = ZonedDateTime.now(ComputerLabService.EAT_ZONE);

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("canReport", canReport);
        model.addAttribute("labStatuses", labService.getAllLabsWithLiveStatus());
        model.addAttribute("eatTimeFormatted", nowEat.format(DateTimeFormatter.ofPattern("EEE, HH:mm")) + " EAT");
        model.addAttribute("tickets", ticketService.getAllTickets());
        model.addAttribute("issueTypes", IssueType.values());
        model.addAttribute("statuses", TicketStatus.values());
        model.addAttribute("activePage", "labs");
        return "labs/board";
    }

    @PostMapping("/report")
    public String reportIssue(@RequestParam("venue") String venue,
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
        return "redirect:/labs";
    }

    @PostMapping("/ticket/{id}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String updateTicketStatus(@PathVariable Long id,
                                     @RequestParam("status") TicketStatus status,
                                     @RequestParam(value = "resolutionNotes", required = false) String resolutionNotes,
                                     RedirectAttributes ra) {
        ticketService.updateTicketStatus(id, status, resolutionNotes);
        ra.addFlashAttribute("successMsg", "Ticket status updated to " + status.getDisplayName() + ".");
        return "redirect:/labs";
    }
}
