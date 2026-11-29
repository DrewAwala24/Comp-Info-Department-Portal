package com.department.portal;

import com.department.portal.model.*;
import com.department.portal.repository.TimetableRepository;
import com.department.portal.service.TimetableService;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.time.DayOfWeek;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.when;

class DepartmentSystemApplicationTests {

    @Test
    void userBuilder_setsDefaultRoleToStudent() {
        User user = User.builder()
                .username("testuser")
                .fullName("Test User")
                .email("test@dept.ac.ke")
                .password("secret")
                .build();

        assertThat(user.getRole()).isEqualTo(Role.STUDENT);
        assertThat(user.isEnabled()).isTrue();
        assertThat(user.isClassRep()).isFalse();
    }

    @Test
    void timetableService_blocksVenueDoubleBooking() {
        TimetableRepository repo = Mockito.mock(TimetableRepository.class);
        TimetableService service = new TimetableService(repo);

        Course c1 = Course.builder().id(1L).courseCode("DCS241").courseName("DBMS").build();
        Course c2 = Course.builder().id(2L).courseCode("DICT241").courseName("Networking").build();
        User l1 = User.builder().id(10L).fullName("Lecturer A").build();
        User l2 = User.builder().id(11L).fullName("Lecturer B").build();

        Timetable existing = Timetable.builder()
                .id(100L).course(c1).lecturer(l1)
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(8, 0)).endTime(LocalTime.of(10, 0))
                .venueHall("Software Lab 1").build();

        when(repo.findByDayOfWeekOrderByStartTimeAsc(DayOfWeek.MONDAY)).thenReturn(List.of(existing));

        Timetable overlapping = Timetable.builder()
                .course(c2).lecturer(l2)
                .dayOfWeek(DayOfWeek.MONDAY)
                .startTime(LocalTime.of(9, 0)).endTime(LocalTime.of(11, 0))
                .venueHall("Software Lab 1").build();

        assertThatThrownBy(() -> service.validateNoConflicts(overlapping))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Venue conflict");
    }

    @Test
    void timetableService_blocksLecturerDoubleBooking() {
        TimetableRepository repo = Mockito.mock(TimetableRepository.class);
        TimetableService service = new TimetableService(repo);

        Course c1 = Course.builder().id(1L).courseCode("DCS241").build();
        Course c2 = Course.builder().id(2L).courseCode("DICT241").build();
        User l1 = User.builder().id(10L).fullName("Mr. Reuel").build();

        Timetable existing = Timetable.builder()
                .id(100L).course(c1).lecturer(l1)
                .dayOfWeek(DayOfWeek.TUESDAY)
                .startTime(LocalTime.of(10, 0)).endTime(LocalTime.of(12, 0))
                .venueHall("Cisco Lab").build();

        when(repo.findByDayOfWeekOrderByStartTimeAsc(DayOfWeek.TUESDAY)).thenReturn(List.of(existing));

        Timetable overlapping = Timetable.builder()
                .course(c2).lecturer(l1)
                .dayOfWeek(DayOfWeek.TUESDAY)
                .startTime(LocalTime.of(11, 0)).endTime(LocalTime.of(13, 0))
                .venueHall("Software Lab 2").build();

        assertThatThrownBy(() -> service.validateNoConflicts(overlapping))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Lecturer conflict");
    }

    @Test
    void timetableService_blocksCohortDoubleBooking() {
        TimetableRepository repo = Mockito.mock(TimetableRepository.class);
        TimetableService service = new TimetableService(repo);

        Course c1 = Course.builder().id(1L).courseCode("DCS241").build();
        User l1 = User.builder().id(10L).fullName("Lecturer A").build();
        User l2 = User.builder().id(11L).fullName("Lecturer B").build();

        Timetable existing = Timetable.builder()
                .id(100L).course(c1).lecturer(l1)
                .dayOfWeek(DayOfWeek.WEDNESDAY)
                .startTime(LocalTime.of(14, 0)).endTime(LocalTime.of(16, 0))
                .venueHall("Lecture Hall A").build();

        when(repo.findByDayOfWeekOrderByStartTimeAsc(DayOfWeek.WEDNESDAY)).thenReturn(List.of(existing));

        Timetable overlapping = Timetable.builder()
                .course(c1).lecturer(l2)
                .dayOfWeek(DayOfWeek.WEDNESDAY)
                .startTime(LocalTime.of(15, 0)).endTime(LocalTime.of(17, 0))
                .venueHall("Software Lab 1").build();

        assertThatThrownBy(() -> service.validateNoConflicts(overlapping))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Cohort conflict");
    }
}
