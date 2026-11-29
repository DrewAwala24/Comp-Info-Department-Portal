package com.department.portal.service;

import com.department.portal.model.*;
import com.department.portal.repository.ConsultationSlotRepository;
import com.department.portal.repository.SupervisionBookingRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class SupervisionService {

    private final ConsultationSlotRepository slotRepository;
    private final SupervisionBookingRepository bookingRepository;

    public SupervisionService(ConsultationSlotRepository slotRepository,
                              SupervisionBookingRepository bookingRepository) {
        this.slotRepository = slotRepository;
        this.bookingRepository = bookingRepository;
    }

    public List<ConsultationSlot> getAllActiveSlots() {
        return slotRepository.findByIsActiveTrueOrderByDayOfWeekAscStartTimeAsc();
    }

    public List<ConsultationSlot> getSlotsByLecturer(Long lecturerId) {
        return slotRepository.findByLecturerIdAndIsActiveTrueOrderByDayOfWeekAscStartTimeAsc(lecturerId);
    }

    public List<SupervisionBooking> getBookingsForStudent(Long studentId) {
        return bookingRepository.findByStudentIdOrderByBookedAtDesc(studentId);
    }

    public List<SupervisionBooking> getBookingsForLecturer(Long lecturerId) {
        return bookingRepository.findBySlotLecturerIdOrderByBookedAtDesc(lecturerId);
    }

    public List<SupervisionBooking> getAllBookings() {
        return bookingRepository.findAll();
    }

    @Transactional
    public ConsultationSlot createSlot(User lecturer, LocalDate slotDate, String dayOfWeek,
                                       LocalTime startTime, LocalTime endTime,
                                       String venue, int durationMinutes) {
        if (startTime == null || endTime == null || !endTime.isAfter(startTime)) {
            throw new IllegalArgumentException("End time must be after start time.");
        }
        ConsultationSlot slot = ConsultationSlot.builder()
                .lecturer(lecturer)
                .slotDate(slotDate)
                .dayOfWeek(dayOfWeek != null && !dayOfWeek.isBlank() ? dayOfWeek.trim().toUpperCase() : null)
                .startTime(startTime)
                .endTime(endTime)
                .venue(venue.trim())
                .slotDurationMinutes(durationMinutes > 0 ? durationMinutes : 15)
                .isActive(true)
                .build();
        return slotRepository.save(slot);
    }

    @Transactional
    public void deactivateSlot(Long slotId, User requester) {
        ConsultationSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation slot not found."));
        if (requester.getRole() != Role.ADMIN
                && !slot.getLecturer().getId().equals(requester.getId())) {
            throw new SecurityException("Not authorized to remove this consultation slot.");
        }
        slot.setActive(false);
        slotRepository.save(slot);
    }

    @Transactional
    public SupervisionBooking bookSlot(Long slotId, User student, String projectTitle,
                                       MilestoneStage milestoneStage, String agendaNotes) {
        ConsultationSlot slot = slotRepository.findById(slotId)
                .orElseThrow(() -> new IllegalArgumentException("Consultation slot not found."));
        if (!slot.isActive()) {
            throw new IllegalStateException("This consultation slot is no longer active.");
        }
        if (bookingRepository.existsBySlotIdAndStudentIdAndStatus(slotId, student.getId(), BookingStatus.BOOKED)) {
            throw new IllegalStateException("You already have an active booking for this slot.");
        }

        SupervisionBooking booking = SupervisionBooking.builder()
                .slot(slot)
                .student(student)
                .projectTitle(projectTitle.trim())
                .milestoneStage(milestoneStage != null ? milestoneStage : MilestoneStage.PROPOSAL)
                .agendaNotes(agendaNotes != null ? agendaNotes.trim() : null)
                .status(BookingStatus.BOOKED)
                .build();
        return bookingRepository.save(booking);
    }

    @Transactional
    public void updateBookingStatus(Long bookingId, BookingStatus newStatus, User requester) {
        SupervisionBooking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException("Booking not found."));

        boolean isStudentOwner = booking.getStudent().getId().equals(requester.getId());
        boolean isSlotLecturer = booking.getSlot().getLecturer().getId().equals(requester.getId());
        boolean isAdmin = requester.getRole() == Role.ADMIN;

        if (newStatus == BookingStatus.CANCELLED) {
            if (!isStudentOwner && !isSlotLecturer && !isAdmin) {
                throw new SecurityException("Not authorized to cancel this booking.");
            }
        } else {
            if (!isSlotLecturer && !isAdmin) {
                throw new SecurityException("Only the supervising lecturer or HOD can mark a session completed.");
            }
        }

        booking.setStatus(newStatus);
        bookingRepository.save(booking);
    }
}
