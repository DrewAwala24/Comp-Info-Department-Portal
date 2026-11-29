package com.department.portal.service;

import com.department.portal.model.ComputerLab;
import com.department.portal.model.Timetable;
import com.department.portal.repository.ComputerLabRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.time.ZoneId;
import java.time.ZonedDateTime;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class ComputerLabService {

    public static final ZoneId EAT_ZONE = ZoneId.of("Africa/Nairobi");

    private final ComputerLabRepository labRepository;
    private final TimetableService timetableService;

    public ComputerLabService(ComputerLabRepository labRepository, TimetableService timetableService) {
        this.labRepository = labRepository;
        this.timetableService = timetableService;
    }

    public List<ComputerLab> getAllActiveLabs() {
        return labRepository.findByIsActiveTrueOrderByNameAsc();
    }

    public List<LabStatusView> getAllLabsWithLiveStatus() {
        ZonedDateTime nowEat = ZonedDateTime.now(EAT_ZONE);
        DayOfWeek today = nowEat.getDayOfWeek();
        LocalTime currentTime = nowEat.toLocalTime();

        List<Timetable> todaysSessions = timetableService.getTimetableByDay(today);
        List<ComputerLab> labs = getAllActiveLabs();

        return labs.stream()
                .map(lab -> computeStatus(lab, todaysSessions, currentTime))
                .toList();
    }

    private LabStatusView computeStatus(ComputerLab lab, List<Timetable> todaysSessions, LocalTime now) {
        List<Timetable> labSessions = todaysSessions.stream()
                .filter(t -> t.getVenueHall() != null
                        && t.getVenueHall().trim().equalsIgnoreCase(lab.getName().trim()))
                .toList();

        Timetable activeSession = labSessions.stream()
                .filter(t -> !now.isBefore(t.getStartTime()) && now.isBefore(t.getEndTime()))
                .findFirst()
                .orElse(null);

        Timetable nextSession = labSessions.stream()
                .filter(t -> t.getStartTime().isAfter(now))
                .findFirst()
                .orElse(null);

        return new LabStatusView(lab, activeSession != null, activeSession, nextSession);
    }

    public record LabStatusView(
            ComputerLab lab,
            boolean inSession,
            Timetable activeSession,
            Timetable nextSession
    ) {
        public String getActiveUnitLabel() {
            if (activeSession == null) return "";
            if (activeSession.getUnit() != null) {
                return activeSession.getUnit().getUnitCode() + " – " + activeSession.getUnit().getUnitName();
            }
            return activeSession.getCourse() != null ? activeSession.getCourse().getCourseCode() : "Scheduled Session";
        }
    }
}
