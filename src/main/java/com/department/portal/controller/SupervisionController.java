package com.department.portal.controller;

import com.department.portal.model.BookingStatus;
import com.department.portal.model.MilestoneStage;
import com.department.portal.model.Role;
import com.department.portal.model.User;
import com.department.portal.service.SupervisionService;
import com.department.portal.service.UserService;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.LocalTime;

@Controller
@RequestMapping("/supervision")
public class SupervisionController {

    private final SupervisionService supervisionService;
    private final UserService userService;

    public SupervisionController(SupervisionService supervisionService, UserService userService) {
        this.supervisionService = supervisionService;
        this.userService = userService;
    }

    @GetMapping
    public String index(Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activePage", "supervision");
        model.addAttribute("slots", supervisionService.getAllActiveSlots());
        model.addAttribute("milestones", MilestoneStage.values());
        model.addAttribute("daysOfWeek", DayOfWeek.values());

        if (currentUser.getRole() == Role.STUDENT) {
            model.addAttribute("myBookings", supervisionService.getBookingsForStudent(currentUser.getId()));
        } else if (currentUser.getRole() == Role.LECTURER) {
            model.addAttribute("mySlots", supervisionService.getSlotsByLecturer(currentUser.getId()));
            model.addAttribute("lecturerBookings", supervisionService.getBookingsForLecturer(currentUser.getId()));
        } else {
            model.addAttribute("lecturerBookings", supervisionService.getAllBookings());
        }

        return "supervision/index";
    }

    @PostMapping("/slots")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String createSlot(@RequestParam(value = "slotDate", required = false)
                             @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate slotDate,
                             @RequestParam(value = "dayOfWeek", required = false) String dayOfWeek,
                             @RequestParam("startTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime startTime,
                             @RequestParam("endTime") @DateTimeFormat(iso = DateTimeFormat.ISO.TIME) LocalTime endTime,
                             @RequestParam("venue") String venue,
                             @RequestParam(value = "slotDurationMinutes", defaultValue = "15") int duration,
                             Principal principal,
                             RedirectAttributes ra) {
        User lecturer = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            supervisionService.createSlot(lecturer, slotDate, dayOfWeek, startTime, endTime, venue, duration);
            ra.addFlashAttribute("successMsg", "Consultation slot published.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/supervision";
    }

    @PostMapping("/slots/{id}/deactivate")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String deactivateSlot(@PathVariable Long id, Principal principal, RedirectAttributes ra) {
        User requester = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            supervisionService.deactivateSlot(id, requester);
            ra.addFlashAttribute("successMsg", "Consultation slot removed.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/supervision";
    }

    @PostMapping("/book")
    public String bookSlot(@RequestParam("slotId") Long slotId,
                           @RequestParam("projectTitle") String projectTitle,
                           @RequestParam("milestoneStage") MilestoneStage milestoneStage,
                           @RequestParam(value = "agendaNotes", required = false) String agendaNotes,
                           Principal principal,
                           RedirectAttributes ra) {
        User student = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            supervisionService.bookSlot(slotId, student, projectTitle, milestoneStage, agendaNotes);
            ra.addFlashAttribute("successMsg", "Supervision slot booked successfully.");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/supervision";
    }

    @PostMapping("/bookings/{id}/status")
    public String updateBookingStatus(@PathVariable Long id,
                                      @RequestParam("status") BookingStatus status,
                                      Principal principal,
                                      RedirectAttributes ra) {
        User requester = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        try {
            supervisionService.updateBookingStatus(id, status, requester);
            ra.addFlashAttribute("successMsg", "Booking status updated to " + status.getLabel() + ".");
        } catch (Exception e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/supervision";
    }
}
