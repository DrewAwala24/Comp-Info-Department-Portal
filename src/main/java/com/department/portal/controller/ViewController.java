package com.department.portal.controller;

import com.department.portal.model.AlertType;
import com.department.portal.model.Role;
import com.department.portal.model.Timetable;
import com.department.portal.model.User;
import com.department.portal.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.time.DayOfWeek;
import java.time.LocalDate;
import java.util.List;

@Controller
public class ViewController {

    private final CourseService courseService;
    private final TimetableService timetableService;
    private final UserService userService;
    private final AnnouncementService announcementService;
    private final UnitService unitService;
    private final StudyMaterialService materialService;
    private final PracticalService practicalService;
    private final LabTicketService labTicketService;
    private final UrgentAlertService urgentAlertService;
    private final ComputerLabService computerLabService;

    public ViewController(CourseService courseService,
                          TimetableService timetableService,
                          UserService userService,
                          AnnouncementService announcementService,
                          UnitService unitService,
                          StudyMaterialService materialService,
                          PracticalService practicalService,
                          LabTicketService labTicketService,
                          UrgentAlertService urgentAlertService,
                          ComputerLabService computerLabService) {
        this.courseService = courseService;
        this.timetableService = timetableService;
        this.userService = userService;
        this.announcementService = announcementService;
        this.unitService = unitService;
        this.materialService = materialService;
        this.practicalService = practicalService;
        this.labTicketService = labTicketService;
        this.urgentAlertService = urgentAlertService;
        this.computerLabService = computerLabService;
    }

    @GetMapping("/")
    public String root() {
        return "redirect:/dashboard";
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/register")
    public String showRegistrationForm(Model model) {
        model.addAttribute("user", new User());
        model.addAttribute("courses", courseService.getAllCourses());
        return "register";
    }

    @PostMapping("/register")
    public String processRegistration(@ModelAttribute("user") User user) {
        try {
            userService.registerUser(user);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            return "redirect:/register?error=" + e.getMessage();
        }
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model, Principal principal) {
        if (principal == null) {
            return "redirect:/login";
        }

        User currentUser = userService.getUserByUsername(principal.getName()).orElse(null);
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activePage", "dashboard");

        DayOfWeek today = LocalDate.now().getDayOfWeek();
        model.addAttribute("today", today);
        model.addAttribute("weekDays", List.of(
                DayOfWeek.MONDAY, DayOfWeek.TUESDAY, DayOfWeek.WEDNESDAY,
                DayOfWeek.THURSDAY, DayOfWeek.FRIDAY, DayOfWeek.SATURDAY
        ));

        if (currentUser == null) {
            return "redirect:/login";
        }

        boolean canPostAlert = currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.LECTURER
                || currentUser.isClassRep();
        model.addAttribute("activeAlerts", urgentAlertService.getActiveAlertsForUser(currentUser));
        model.addAttribute("labStatuses", computerLabService.getAllLabsWithLiveStatus());
        model.addAttribute("canPostAlert", canPostAlert);
        model.addAttribute("alertTypes", AlertType.values());
        model.addAttribute("allCourses", courseService.getAllCourses());

        if (currentUser.getRole() == Role.STUDENT) {
            if (currentUser.getCourse() != null) {
                Long courseId = currentUser.getCourse().getId();
                List<Timetable> studentTimetable = timetableService.getTimetablesByCourseId(courseId);
                model.addAttribute("userCourse", currentUser.getCourse());
                model.addAttribute("timetables", studentTimetable);
                model.addAttribute("todayClasses", studentTimetable.stream()
                        .filter(t -> t.getDayOfWeek() == today).toList());
                model.addAttribute("announcements", announcementService.getAnnouncementsForCourse(courseId));
                model.addAttribute("materials", materialService.getMaterialsForCourse(courseId));
                model.addAttribute("practicalTasks", practicalService.getTasksForCourse(courseId));
                model.addAttribute("submissionMap", practicalService.getSubmissionMapForStudent(currentUser.getId()));
            } else {
                model.addAttribute("timetables", List.of());
                model.addAttribute("todayClasses", List.of());
                model.addAttribute("announcements", announcementService.getAllAnnouncements());
                model.addAttribute("materials", List.of());
                model.addAttribute("practicalTasks", List.of());
            }
        } else if (currentUser.getRole() == Role.LECTURER) {
            List<Timetable> lecturerTimetable = timetableService.getTimetableByLecturer(currentUser.getId());
            model.addAttribute("assignedUnits", unitService.getUnitsByLecturer(currentUser.getId()));
            model.addAttribute("timetables", lecturerTimetable);
            model.addAttribute("todayClasses", lecturerTimetable.stream()
                    .filter(t -> t.getDayOfWeek() == today).toList());
            model.addAttribute("announcements", announcementService.getAllAnnouncements());
            model.addAttribute("courses", courseService.getAllCourses());
            model.addAttribute("openLabTickets", labTicketService.countOpenTickets());
        } else {
            // ADMIN (HOD) View
            model.addAttribute("kpiStudents", userService.getUsersByRole(Role.STUDENT).size());
            model.addAttribute("kpiLecturers", userService.getUsersByRole(Role.LECTURER).size());
            model.addAttribute("kpiCourses", courseService.getAllCourses().size());
            model.addAttribute("kpiOpenTickets", labTicketService.countOpenTickets());
            model.addAttribute("courses", courseService.getAllCourses());
            model.addAttribute("timetables", timetableService.getAllTimetables());
            model.addAttribute("announcements", announcementService.getAllAnnouncements());
        }

        return "Dashboard";
    }
}
