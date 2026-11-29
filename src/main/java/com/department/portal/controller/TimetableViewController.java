package com.department.portal.controller;

import com.department.portal.model.LabVenue;
import com.department.portal.model.Role;
import com.department.portal.model.Timetable;
import com.department.portal.service.CourseService;
import com.department.portal.service.TimetableService;
import com.department.portal.service.UnitService;
import com.department.portal.service.UserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalTime;

@Controller
@RequestMapping("/timetables/manage")
@PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
public class TimetableViewController {

    private final TimetableService timetableService;
    private final CourseService courseService;
    private final UnitService unitService;
    private final UserService userService;

    public TimetableViewController(TimetableService timetableService,
                                   CourseService courseService,
                                   UnitService unitService,
                                   UserService userService) {
        this.timetableService = timetableService;
        this.courseService = courseService;
        this.unitService = unitService;
        this.userService = userService;
    }

    @GetMapping
    public String manageTimetables(Model model, Principal principal) {
        userService.getUserByUsername(principal.getName())
                .ifPresent(u -> model.addAttribute("currentUser", u));
        model.addAttribute("timetables", timetableService.getAllTimetables());
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("units", unitService.getAllUnits());
        model.addAttribute("lecturers", userService.getUsersByRole(Role.LECTURER));
        model.addAttribute("venues", LabVenue.values());
        model.addAttribute("days", new DayOfWeek[]{
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
        });
        model.addAttribute("activePage", "timetables");
        return "timetables/manage";
    }

    @PostMapping
    public String createTimetable(@RequestParam("courseId") Long courseId,
                                  @RequestParam("lecturerId") Long lecturerId,
                                  @RequestParam(value = "unitId", required = false) Long unitId,
                                  @RequestParam("dayOfWeek") DayOfWeek dayOfWeek,
                                  @RequestParam("startTime") LocalTime startTime,
                                  @RequestParam("endTime") LocalTime endTime,
                                  @RequestParam("venueHall") String venueHall,
                                  RedirectAttributes ra) {
        try {
            Timetable t = Timetable.builder()
                    .course(courseService.getCourseById(courseId)
                            .orElseThrow(() -> new IllegalArgumentException("Invalid course.")))
                    .lecturer(userService.getUserById(lecturerId)
                            .orElseThrow(() -> new IllegalArgumentException("Invalid lecturer.")))
                    .unit(unitId != null ? unitService.getUnitById(unitId).orElse(null) : null)
                    .dayOfWeek(dayOfWeek)
                    .startTime(startTime)
                    .endTime(endTime)
                    .venueHall(venueHall)
                    .build();

            timetableService.saveTimetable(t);
            ra.addFlashAttribute("successMsg", "Timetable session scheduled in " + venueHall + ".");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/timetables/manage";
    }

    @PostMapping("/{id}/delete")
    public String deleteTimetable(@PathVariable Long id, RedirectAttributes ra) {
        timetableService.deleteTimetable(id);
        ra.addFlashAttribute("successMsg", "Timetable entry removed.");
        return "redirect:/timetables/manage";
    }
}
