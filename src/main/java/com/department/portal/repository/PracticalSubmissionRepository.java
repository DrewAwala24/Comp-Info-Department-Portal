package com.department.portal.repository;

import com.department.portal.model.PracticalSubmission;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PracticalSubmissionRepository extends JpaRepository<PracticalSubmission, Long> {
    List<PracticalSubmission> findByTaskIdOrderBySubmittedAtDesc(Long taskId);
    List<PracticalSubmission> findByStudentIdOrderBySubmittedAtDesc(Long studentId);
    Optional<PracticalSubmission> findByTaskIdAndStudentId(Long taskId, Long studentId);
}
