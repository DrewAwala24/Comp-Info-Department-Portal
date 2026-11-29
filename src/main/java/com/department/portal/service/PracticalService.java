package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.*;
import com.department.portal.repository.PracticalSubmissionRepository;
import com.department.portal.repository.PracticalTaskRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.core.io.Resource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class PracticalService {

    private final PracticalTaskRepository taskRepository;
    private final PracticalSubmissionRepository submissionRepository;
    private final FileStorageService fileStorageService;
    private final ApplicationEventPublisher eventPublisher;

    public PracticalService(PracticalTaskRepository taskRepository,
                            PracticalSubmissionRepository submissionRepository,
                            FileStorageService fileStorageService,
                            ApplicationEventPublisher eventPublisher) {
        this.taskRepository = taskRepository;
        this.submissionRepository = submissionRepository;
        this.fileStorageService = fileStorageService;
        this.eventPublisher = eventPublisher;
    }

    public List<PracticalTask> getAllTasks() {
        return taskRepository.findAllByOrderByCreatedAtDesc();
    }

    public List<PracticalTask> getTasksForCourse(Long courseId) {
        return taskRepository.findByUnitCourseIdOrderByCreatedAtDesc(courseId);
    }

    public List<PracticalTask> getTasksForLecturer(Long lecturerId) {
        return taskRepository.findByUnitLecturerIdOrderByCreatedAtDesc(lecturerId);
    }

    public Optional<PracticalTask> getTaskById(Long id) {
        return taskRepository.findById(id);
    }

    @Transactional
    public PracticalTask createTask(String title, String description, Unit unit, User creator, LocalDate dueDate) {
        PracticalTask task = PracticalTask.builder()
                .title(title.trim())
                .description(description)
                .unit(unit)
                .createdBy(creator)
                .dueDate(dueDate)
                .build();
        return taskRepository.save(task);
    }

    @Transactional
    public void deleteTask(Long id) {
        List<PracticalSubmission> subs = submissionRepository.findByTaskIdOrderBySubmittedAtDesc(id);
        for (PracticalSubmission sub : subs) {
            fileStorageService.deleteQuietly(sub.getFilePath());
        }
        taskRepository.deleteById(id);
    }

    public Map<Long, PracticalSubmission> getSubmissionMapForStudent(Long studentId) {
        return submissionRepository.findByStudentIdOrderBySubmittedAtDesc(studentId)
                .stream()
                .collect(Collectors.toMap(s -> s.getTask().getId(), Function.identity(), (a, b) -> a));
    }

    public List<PracticalSubmission> getSubmissionsForTask(Long taskId) {
        return submissionRepository.findByTaskIdOrderBySubmittedAtDesc(taskId);
    }

    public Optional<PracticalSubmission> getSubmissionById(Long id) {
        return submissionRepository.findById(id);
    }

    @Transactional
    public PracticalSubmission submitEvidence(PracticalTask task, User student, MultipartFile file) {
        String storedPath = fileStorageService.store(file, "poe");
        Optional<PracticalSubmission> existingOpt = submissionRepository.findByTaskIdAndStudentId(task.getId(), student.getId());

        PracticalSubmission submission;
        if (existingOpt.isPresent()) {
            submission = existingOpt.get();
            fileStorageService.deleteQuietly(submission.getFilePath());
            submission.setFilePath(storedPath);
            submission.setOriginalFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "evidence");
            submission.setFileSize(file.getSize());
            submission.setCompetencyStatus(CompetencyStatus.PENDING);
            submission.setSubmittedAt(LocalDateTime.now());
            submission.setGradedAt(null);
        } else {
            submission = PracticalSubmission.builder()
                    .task(task)
                    .student(student)
                    .filePath(storedPath)
                    .originalFilename(file.getOriginalFilename() != null ? file.getOriginalFilename() : "evidence")
                    .fileSize(file.getSize())
                    .competencyStatus(CompetencyStatus.PENDING)
                    .build();
        }
        return submissionRepository.save(submission);
    }

    @Transactional
    public void gradeSubmission(Long submissionId, CompetencyStatus status, String remarks) {
        PracticalSubmission sub = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new IllegalArgumentException("Submission not found."));
        sub.setCompetencyStatus(status);
        sub.setLecturerRemarks(remarks);
        sub.setGradedAt(LocalDateTime.now());
        submissionRepository.save(sub);

        if (status != CompetencyStatus.PENDING && sub.getStudent() != null && sub.getTask() != null) {
            String unitCode = sub.getTask().getUnit() != null ? sub.getTask().getUnit().getUnitCode() : "Unit";
            String title = "Results Released: " + sub.getTask().getTitle();
            // Do NOT expose raw grade/competency status in the email/notification body
            String message = String.format(
                    "Your practical assessment results for '%s' (%s) have been released. Log in to the portal to view your competency status and lecturer remarks.",
                    sub.getTask().getTitle(), unitCode);

            eventPublisher.publishEvent(new DepartmentNotificationEvent(
                    NotificationCategory.RESULTS,
                    title,
                    message,
                    "/practicals",
                    null,
                    sub.getStudent(),
                    sub.getTask().getUnit() != null ? sub.getTask().getUnit().getLecturer() : null
            ));
        }
    }

    public Resource loadSubmissionFile(PracticalSubmission submission) {
        return fileStorageService.loadAsResource(submission.getFilePath());
    }
}
