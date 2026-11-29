package com.department.portal.controller;

import com.department.portal.model.*;
import com.department.portal.service.CourseService;
import com.department.portal.service.StudyMaterialService;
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
import java.util.List;

@Controller
@RequestMapping("/materials")
public class StudyMaterialController {

    private final StudyMaterialService materialService;
    private final CourseService courseService;
    private final UnitService unitService;
    private final UserService userService;

    public StudyMaterialController(StudyMaterialService materialService,
                                   CourseService courseService,
                                   UnitService unitService,
                                   UserService userService) {
        this.materialService = materialService;
        this.courseService = courseService;
        this.unitService = unitService;
        this.userService = userService;
    }

    @GetMapping
    public String listMaterials(@RequestParam(value = "category", required = false) MaterialCategory category,
                                Model model, Principal principal) {
        User currentUser = userService.getUserByUsername(principal.getName()).orElse(null);
        model.addAttribute("currentUser", currentUser);

        List<StudyMaterial> materials;
        if (currentUser != null && currentUser.getRole() == Role.STUDENT && currentUser.getCourse() != null) {
            materials = (category != null)
                    ? materialService.getMaterialsForCourseAndCategory(currentUser.getCourse().getId(), category)
                    : materialService.getMaterialsForCourse(currentUser.getCourse().getId());
        } else {
            materials = materialService.getAllMaterials();
            if (category != null) {
                materials = materials.stream().filter(m -> m.getCategory() == category).toList();
            }
        }

        model.addAttribute("materials", materials);
        model.addAttribute("categories", MaterialCategory.values());
        model.addAttribute("selectedCategory", category);
        model.addAttribute("courses", courseService.getAllCourses());
        model.addAttribute("units", unitService.getAllUnits());
        model.addAttribute("activePage", "materials");
        return "materials/list";
    }

    @PostMapping("/upload")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String uploadMaterial(@RequestParam("title") String title,
                                 @RequestParam("category") MaterialCategory category,
                                 @RequestParam("courseId") Long courseId,
                                 @RequestParam(value = "unitId", required = false) Long unitId,
                                 @RequestParam("file") MultipartFile file,
                                 Principal principal,
                                 RedirectAttributes ra) {
        try {
            Course course = courseService.getCourseById(courseId)
                    .orElseThrow(() -> new IllegalArgumentException("Course not found."));
            Unit unit = unitId != null ? unitService.getUnitById(unitId).orElse(null) : null;
            User uploader = userService.getUserByUsername(principal.getName()).orElse(null);

            materialService.uploadMaterial(title, category, course, unit, uploader, file);
            ra.addFlashAttribute("successMsg", "Study material '" + title + "' uploaded.");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("errorMsg", e.getMessage());
        }
        return "redirect:/materials";
    }

    @GetMapping("/{id}/download")
    public ResponseEntity<Resource> downloadMaterial(@PathVariable Long id, Principal principal) {
        StudyMaterial material = materialService.getMaterialById(id)
                .orElseThrow(() -> new IllegalArgumentException("Material not found."));
        User currentUser = userService.getUserByUsername(principal.getName()).orElse(null);

        if (currentUser != null && currentUser.getRole() == Role.STUDENT) {
            if (currentUser.getCourse() == null
                    || !currentUser.getCourse().getId().equals(material.getCourse().getId())) {
                throw new AccessDeniedException("You can only download materials for your enrolled course.");
            }
        }

        Resource resource = materialService.loadMaterialFile(material);
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + material.getOriginalFilename() + "\"")
                .body(resource);
    }

    @PostMapping("/{id}/delete")
    @PreAuthorize("hasAnyRole('ADMIN', 'LECTURER')")
    public String deleteMaterial(@PathVariable Long id, RedirectAttributes ra) {
        materialService.deleteMaterial(id);
        ra.addFlashAttribute("successMsg", "Study material deleted.");
        return "redirect:/materials";
    }
}
