package com.department.portal.repository;

import com.department.portal.model.UrgentAlert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface UrgentAlertRepository extends JpaRepository<UrgentAlert, Long> {

    @Query("SELECT a FROM UrgentAlert a WHERE (a.expiresAt IS NULL OR a.expiresAt > :now) ORDER BY a.createdAt DESC")
    List<UrgentAlert> findActiveAlerts(@Param("now") LocalDateTime now);

    @Query("SELECT a FROM UrgentAlert a WHERE (a.course IS NULL OR a.course.id = :courseId) " +
           "AND (a.expiresAt IS NULL OR a.expiresAt > :now) ORDER BY a.createdAt DESC")
    List<UrgentAlert> findActiveAlertsForCourse(@Param("courseId") Long courseId, @Param("now") LocalDateTime now);
}
