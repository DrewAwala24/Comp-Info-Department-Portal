package com.department.portal.repository;

import com.department.portal.model.BookingStatus;
import com.department.portal.model.SupervisionBooking;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SupervisionBookingRepository extends JpaRepository<SupervisionBooking, Long> {
    List<SupervisionBooking> findBySlotIdOrderByBookedAtDesc(Long slotId);
    List<SupervisionBooking> findByStudentIdOrderByBookedAtDesc(Long studentId);
    List<SupervisionBooking> findBySlotLecturerIdOrderByBookedAtDesc(Long lecturerId);
    boolean existsBySlotIdAndStatusNot(Long slotId, BookingStatus status);
    boolean existsBySlotIdAndStudentIdAndStatus(Long slotId, Long studentId, BookingStatus status);
}
