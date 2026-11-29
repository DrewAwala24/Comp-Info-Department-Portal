package com.department.portal.repository;

import com.department.portal.model.PracticalTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface PracticalTaskRepository extends JpaRepository<PracticalTask, Long> {
    List<PracticalTask> findAllByOrderByCreatedAtDesc();
    List<PracticalTask> findByUnitCourseIdOrderByCreatedAtDesc(Long courseId);
    List<PracticalTask> findByUnitLecturerIdOrderByCreatedAtDesc(Long lecturerId);
}
