package com.department.portal.repository;

import com.department.portal.model.ProjectArchive;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ProjectArchiveRepository extends JpaRepository<ProjectArchive, Long> {
    List<ProjectArchive> findAllByOrderByCompletionYearDescCreatedAtDesc();
    List<ProjectArchive> findByCohortCodeIgnoreCaseOrderByCompletionYearDesc(String cohortCode);
}
