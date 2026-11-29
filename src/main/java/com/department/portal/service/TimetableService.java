package com.department.portal.service;

import com.department.portal.event.DepartmentNotificationEvent;
import com.department.portal.model.NotificationCategory;
import com.department.portal.model.Timetable;
import com.department.portal.repository.TimetableRepository;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.util.List;
import java.util.Optional;

@Service
@Transactional(readOnly = true)
public class TimetableService {

    private final TimetableRepository timetableRepository;
    private final ApplicationEventPublisher eventPublisher;

    public TimetableService(TimetableRepository timetableRepository,
                            ApplicationEventPublisher eventPublisher) {
        this.timetableRepository = timetableRepository;
        this.eventPublisher = eventPublisher;
    }

    @Transactional
    public Timetable saveTimetable(Timetable timetable) {
        boolean isNew = (timetable.getId() == null);
        validateNoConflicts(timetable);
        Timetable saved = timetableRepository.save(timetable);

        if (saved.getCourse() != null) {
            String unitLabel = saved.getUnit() != null
                    ? saved.getUnit().getUnitCode() + " – " + saved.getUnit().getUnitName()
                    : saved.getCourse().getCourseCode();
            String actionLabel = isNew ? "Published" : "Updated";
            String title = "Timetable " + actionLabel + ": " + unitLabel;
            String message = String.format(
                    "Session %s for %s on %s (%s–%s) at %s with %s.",
                    actionLabel.toLowerCase(),
                    unitLabel,
                    saved.getDayOfWeek(),
                    saved.getStartTime(),
                    saved.getEndTime(),
                    saved.getVenueHall(),
                    saved.getLecturer() != null ? saved.getLecturer().getFullName() : "Assigned Lecturer");

            eventPublisher.publishEvent(new DepartmentNotificationEvent(
                    NotificationCategory.TIMETABLE,
                    title,
                    message,
                    "/dashboard#timetable",
                    saved.getCourse(),
                    null,
                    null
            ));
        }

        return saved;
    }

    public void validateNoConflicts(Timetable candidate) {
        if (candidate.getStartTime() == null || candidate.getEndTime() == null) {
            throw new IllegalArgumentException("Start time and end time are required.");
        }
        if (!candidate.getEndTime().isAfter(candidate.getStartTime())) {
            throw new IllegalArgumentException("End time must be after start time.");
        }

        List<Timetable> sameDayEntries = timetableRepository.findByDayOfWeekOrderByStartTimeAsc(candidate.getDayOfWeek());
        for (Timetable existing : sameDayEntries) {
            if (candidate.getId() != null && candidate.getId().equals(existing.getId())) {
                continue;
            }
            boolean overlaps = existing.getStartTime().isBefore(candidate.getEndTime())
                    && candidate.getStartTime().isBefore(existing.getEndTime());
            if (!overlaps) {
                continue;
            }

            if (existing.getVenueHall().equalsIgnoreCase(candidate.getVenueHall().trim())) {
                throw new IllegalArgumentException(
                        "Venue conflict: " + candidate.getVenueHall() + " is already booked on "
                                + candidate.getDayOfWeek() + " (" + existing.getStartTime() + "–" + existing.getEndTime() + ").");
            }
            if (existing.getLecturer() != null && candidate.getLecturer() != null
                    && existing.getLecturer().getId().equals(candidate.getLecturer().getId())) {
                throw new IllegalArgumentException(
                        "Lecturer conflict: " + existing.getLecturer().getFullName() + " is already teaching on "
                                + candidate.getDayOfWeek() + " (" + existing.getStartTime() + "–" + existing.getEndTime() + ").");
            }
            if (existing.getCourse() != null && candidate.getCourse() != null
                    && existing.getCourse().getId().equals(candidate.getCourse().getId())) {
                throw new IllegalArgumentException(
                        "Cohort conflict: " + existing.getCourse().getCourseCode() + " already has a session on "
                                + candidate.getDayOfWeek() + " (" + existing.getStartTime() + "–" + existing.getEndTime() + ").");
            }
        }
    }

    public List<Timetable> getAllTimetables() {
        return timetableRepository.findAllByOrderByDayOfWeekAscStartTimeAsc();
    }

    public Optional<Timetable> getTimetableById(Long id) {
        return timetableRepository.findById(id);
    }

    public List<Timetable> getTimetableByLecturer(Long lecturerId) {
        return timetableRepository.findByLecturerIdOrderByDayOfWeekAscStartTimeAsc(lecturerId);
    }

    public List<Timetable> getTimetablesByCourseId(Long courseId) {
        return timetableRepository.findByCourseIdOrderByDayOfWeekAscStartTimeAsc(courseId);
    }

    public List<Timetable> getTimetableByCourse(Long courseId) {
        return timetableRepository.findByCourseIdOrderByDayOfWeekAscStartTimeAsc(courseId);
    }

    public List<Timetable> getTimetableByDay(DayOfWeek dayOfWeek) {
        return timetableRepository.findByDayOfWeekOrderByStartTimeAsc(dayOfWeek);
    }

    @Transactional
    public void deleteTimetable(Long id) {
        timetableRepository.deleteById(id);
    }
}
