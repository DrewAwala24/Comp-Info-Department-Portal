package com.department.portal.repository;

import com.department.portal.model.ConsultationSlot;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ConsultationSlotRepository extends JpaRepository<ConsultationSlot, Long> {
    List<ConsultationSlot> findByLecturerIdAndIsActiveTrueOrderByDayOfWeekAscStartTimeAsc(Long lecturerId);
    List<ConsultationSlot> findByIsActiveTrueOrderByDayOfWeekAscStartTimeAsc();
}
