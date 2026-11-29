package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "units")
public class Unit {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "unit_code", nullable = false, unique = true, length = 20)
    @NotBlank(message = "Unit code is required")
    private String unitCode;

    @Column(name = "unit_name", nullable = false, length = 150)
    @NotBlank(message = "Unit name is required")
    private String unitName;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "course_id", nullable = false)
    @NotNull(message = "Course is required")
    private Course course;

    /** Assigned lecturer (ROLE_LECTURER) */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "lecturer_id")
    private User lecturer;

    @Column(name = "theory_hours", nullable = false)
    @Min(value = 0, message = "Theory hours cannot be negative")
    private Integer theoryHours = 30;

    @Column(name = "practical_hours", nullable = false)
    @Min(value = 0, message = "Practical hours cannot be negative")
    private Integer practicalHours = 30;

    public Unit() {
    }

    public Unit(Long id, String unitCode, String unitName, Course course, User lecturer,
                Integer theoryHours, Integer practicalHours) {
        this.id = id;
        this.unitCode = unitCode;
        this.unitName = unitName;
        this.course = course;
        this.lecturer = lecturer;
        this.theoryHours = theoryHours != null ? theoryHours : 30;
        this.practicalHours = practicalHours != null ? practicalHours : 30;
    }

    public int getTotalHours() {
        int t = theoryHours != null ? theoryHours : 0;
        int p = practicalHours != null ? practicalHours : 0;
        return t + p;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getUnitCode() { return unitCode; }
    public void setUnitCode(String unitCode) { this.unitCode = unitCode; }

    public String getUnitName() { return unitName; }
    public void setUnitName(String unitName) { this.unitName = unitName; }

    public Course getCourse() { return course; }
    public void setCourse(Course course) { this.course = course; }

    public User getLecturer() { return lecturer; }
    public void setLecturer(User lecturer) { this.lecturer = lecturer; }

    public Integer getTheoryHours() { return theoryHours; }
    public void setTheoryHours(Integer theoryHours) { this.theoryHours = theoryHours; }

    public Integer getPracticalHours() { return practicalHours; }
    public void setPracticalHours(Integer practicalHours) { this.practicalHours = practicalHours; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String unitCode;
        private String unitName;
        private Course course;
        private User lecturer;
        private Integer theoryHours = 30;
        private Integer practicalHours = 30;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder unitCode(String unitCode) { this.unitCode = unitCode; return this; }
        public Builder unitName(String unitName) { this.unitName = unitName; return this; }
        public Builder course(Course course) { this.course = course; return this; }
        public Builder lecturer(User lecturer) { this.lecturer = lecturer; return this; }
        public Builder theoryHours(Integer theoryHours) { this.theoryHours = theoryHours; return this; }
        public Builder practicalHours(Integer practicalHours) { this.practicalHours = practicalHours; return this; }
        public Unit build() {
            return new Unit(id, unitCode, unitName, course, lecturer, theoryHours, practicalHours);
        }
    }

    @Override
    public String toString() {
        return unitCode + " – " + unitName;
    }
}
