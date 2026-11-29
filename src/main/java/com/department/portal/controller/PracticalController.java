package com.department.portal.controller;

import com.department.portal.model.*;
import com.department.portal.service.PracticalService;
import com.department.portal.service.UnitService;
import com.department.portal.service.UserService;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.security.Principal;
import java.time.LocalDate;
import java.util.List;

@Controller
@RequestMapping("/practicals")
public class PracticalController {

    private final PracticalService practicalService;
    private final UnitService unitService;
    private final UserService userService;

    public PracticalController(PracticalService practicalService,
                               UnitService unitService,
                               UserService userService) {
        this.practicalService = practicalService;
        this.unitService = unitService;
        this.userService = userService;
    }

    @GetMapping
    public String listPracticals(@RequestParam(value = "taskId", required = false) Long selectedTaskId,
                                 Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName())
                .orElseThrow(() -> new IllegalArgumentException("User not found"));
        model.addAttribute("currentUser", currentUser);
        model.addAttribute("activePage", "practicals");

        List<PracticalTask> tasks;
        if (currentUser.getRole() == Role.STUDENT) {
            tasks = currentUser.getCourse() != null
                    ? practicalService.getTasksForCourse(currentUser.getCourse().getId())
                    : List.of();
            model.addAttribute("submissionMap", practicalService.getSubmissionMapForStudent(currentUser.getId()));
        } else if (currentUser.getRole() == Role.LECTURER) {
            tasks = practicalService.getAllTasks();
            model.addAttribute("units", unitService.getAllUnits());
        } else {
            tasks = practicalService.getAllTasks();
            model.addAttribute("units", unitService.getAllUnits());
        }

        model.addAttribute("tasks", tasks);
        model.addAttribute("statuses", CompetencyStatus.values());

        if (selectedTaskId != null && currentUser.getRole() != Role.STUDENT) {
            practicalService.getTaskById(selectedTaskId).ifPresent(t -> {
                model.addAttribute("selectedTask", t);
                model.addAttribute("submissions", practicalService.getSubmissionsForTask(selectedTaskId));
            });
        }

        return "practicals/index";
    }

    @PostMapping("/tasks")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String createTask(@RequestParam("title") String title,
                             @RequestParam(value = "description", required = false) String description,
                             @RequestParam("unitId") Long unitId,
                             @RequestParam(value = "dueDate", required = false) LocalDate dueDate,
                             Principal principal,
                             RedirectAttributes ra) {
        Unit unit = unitService.getUnitById(unitId)
                .orElseThrow(() -> new IllegalArgumentException("Unit not found."));
        User creator = userService.getUserByUsername(principal.getName()).orElse(null);

        practicalService.createTask(title, description, unit, creator, dueDate);
        ra.addFlashAttribute("successMsg", "Practical PoE task '" + title + "' created.");
        return "redirect:/practicals";
    }

    @PostMapping("/tasks/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String deleteTask(@PathVariable Long id, RedirectAttributes ra) {
        practicalService.deleteTask(id);
        ra.addFlashAttribute("successMsg", "Practical task deleted.");
        return "redirect:/practicals";
    }

    @PostMapping("/tasks/{id}/submit")
    @PreAuthorize("hasRole('STUDENT')")
    public String submitEvidence(@PathVariable Long id,
                                 @RequestParam("file") MultipartFile file,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            PracticalTask task = practicalService.getTaskById(id)
                    .orElseThrow(() -> new IllegalArgumentException("Practical task not found."));
            User student = userService.getUserByUsername(principal.getName())
                    .orElseThrow(() -> new IllegalArgumentException("User not found."));

            practicalService.submitEvidence(task, student, file);
            ra.addFlashAttribute("successMsg", "Evidence uploaded for '" + task.getTitle() + "'.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/practicals";
    }

    @PostMapping("/submissions/{id}/grade")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String gradeSubmission(@PathVariable Long id,
                                  @RequestParam("taskId") Long taskId,
                                  @RequestParam("status") CompetencyStatus status,
                                  @RequestParam(value = "remarks", required = false) String remarks,
                                  RedirectAttributes ra) {
        practicalService.gradeSubmission(id, status, remarks);
        ra.addFlashAttribute("successMsg", "Assessment graded as " + status.getDisplayName() + ".");
        return "redirect:/practicals?taskId=" + taskId;
    }

    @GetMapping("/submissions/{id}/download")
    public ResponseEntity<Resource> downloadSubmission(@PathVariable Long id, Principal principal) {
        PracticalSubmission sub = practicalService.getSubmissionById(id)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
        User currentUser = userService.getUserByUsername(principal.getName()).orElse(null);

        if (currentUser != null && currentUser.getRole() == Role.STUDENT
                && !sub.getStudent().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You can only download your own PoE evidence.");
        }

        Resource resource = practicalService.loadSubmissionFile(sub);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + sub.getOriginalFilename() + "\"")
                .body(resource);
    }
}
