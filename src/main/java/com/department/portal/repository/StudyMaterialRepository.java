package com.department.portal.repository;

import com.department.portal.model.MaterialCategory;
import com.department.portal.model.StudyMaterial;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface StudyMaterialRepository extends JpaRepository<StudyMaterial, Long> {
    List<StudyMaterial> findAllByOrderByUploadedAtDesc();
    List<StudyMaterial> findByCourseIdOrderByUploadedAtDesc(Long courseId);
    List<StudyMaterial> findByCourseIdAndCategoryOrderByUploadedAtDesc(Long courseId, MaterialCategory category);
    List<StudyMaterial> findByUnitIdOrderByUploadedAtDesc(Long unitId);
}
