package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.*;
import com.department.portal.repository.StudyMaterialRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class StudyMaterialService {

    private final StudyMaterialRepository materialRepository;
    private final FileStorageService fileStorageService;
    private final ApplicationEventPublisher eventPublisher;

    public StudyMaterialService(StudyMaterialRepository materialRepository,
                                FileStorageService fileStorageService,
                                ApplicationEventPublisher eventPublisher) {
        this.materialRepository = materialRepository;
        this.fileStorageService = fileStorageService;
        this.eventPublisher = eventPublisher;
    }

    public List<StudyMaterial> getAllMaterials() {
        return materialRepository.findAllByOrderByUploadedAtDesc();
    }

    public List<StudyMaterial> getMaterialsForCourse(Long courseId) {
        return materialRepository.findByCourseIdOrderByUploadedAtDesc(courseId);
    }

    public List<StudyMaterial> getMaterialsForCourseAndCategory(Long courseId, MaterialCategory category) {
        return materialRepository.findByCourseIdAndCategoryOrderByUploadedAtDesc(courseId, category);
    }

    public Optional<StudyMaterial> getMaterialById(Long id) {
        return materialRepository.findById(id);
    }

    @Transactional
    public StudyMaterial uploadMaterial(String title,
                                        MaterialCategory category,
                                        Course course,
                                        Unit unit,
                                        User uploader,
                                        MultipartFile file) {
        String storedPath = fileStorageService.store(file, "materials");
        StudyMaterial material = StudyMaterial.builder()
                .title(title.trim())
                .category(category)
                .course(course)
                .unit(unit)
                .uploadedBy(uploader)
                .filePath(storedPath)
                .originalFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "document")
                .fileSize(file.getSize())
                .build();
        StudyMaterial saved = materialRepository.save(material);

        String unitSuffix = saved.getUnit() != null ? " (" + saved.getUnit().getUnitCode() + ")" : "";
        String notifTitle = "New " + category.getDisplayName() + ": " + saved.getTitle();
        String message = String.format(
                "%s uploaded '%s'%s for %s.",
                uploader != null ? uploader.getFullName() : "Staff",
                saved.getTitle(),
                unitSuffix,
                course.getCourseCode());

        eventPublisher.publishEvent(new DepartmentNotificationEvent(
                NotificationCategory.ANNOUNCEMENT,
                notifTitle,
                message,
                "/materials",
                course,
                null,
                uploader
        ));

        return saved;
    }

    public Resource loadMaterialFile(StudyMaterial material) {
        return fileStorageService.loadAsResource(material.getFilePath());
    }

    @Transactional
    public void deleteMaterial(Long id) {
        materialRepository.findById(id).ifPresent(m -> {
            fileStorageService.deleteQuietly(m.getFilePath());
            materialRepository.delete(m);
        });
    }
}
