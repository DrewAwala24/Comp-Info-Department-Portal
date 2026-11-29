package com.department.portal.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "courses")
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 20)
    @NotBlank(message = "Course code is required")
    private String courseCode;

    @Column(name = "course_name", nullable = false, length = 150)
    @NotBlank(message = "Course name is required")
    private String courseName;

    @Column(columnDefinition = "TEXT")
    private String description;

    @Column(name = "year_of_study")
    @Min(value = 1, message = "Year of study must be at least 1")
    @Max(value = 6, message = "Year of study must be at most 6")
    private Integer yearOfStudy;

    @Column(length = 20)
    private String semester;

    @Enumerated(EnumType.STRING)
    @Column(name = "tvet_level", nullable = false, length = 30)
    @NotNull(message = "TVET level is required")
    private TvetLevel tvetLevel = TvetLevel.LEVEL_6_DIPLOMA;

    /** Intake cohort code, e.g., DCS-24S, ICT-25J */
    @Column(name = "intake_cohort", length = 40)
    private String intakeCohort;

    public Course() {
    }

    public Course(Long id, String courseCode, String courseName, String description,
                  Integer yearOfStudy, String semester, TvetLevel tvetLevel, String intakeCohort) {
        this.id = id;
        this.courseCode = courseCode;
        this.courseName = courseName;
        this.description = description;
        this.yearOfStudy = yearOfStudy;
        this.semester = semester;
        this.tvetLevel = tvetLevel != null ? tvetLevel : TvetLevel.LEVEL_6_DIPLOMA;
        this.intakeCohort = intakeCohort;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getCourseCode() { return courseCode; }
    public void setCourseCode(String courseCode) { this.courseCode = courseCode; }

    public String getCourseName() { return courseName; }
    public void setCourseName(String courseName) { this.courseName = courseName; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public Integer getYearOfStudy() { return yearOfStudy; }
    public void setYearOfStudy(Integer yearOfStudy) { this.yearOfStudy = yearOfStudy; }

    public String getSemester() { return semester; }
    public void setSemester(String semester) { this.semester = semester; }

    public TvetLevel getTvetLevel() { return tvetLevel; }
    public void setTvetLevel(TvetLevel tvetLevel) { this.tvetLevel = tvetLevel; }

    public String getIntakeCohort() { return intakeCohort; }
    public void setIntakeCohort(String intakeCohort) { this.intakeCohort = intakeCohort; }

    public static Builder builder() { return new Builder(); }

    public static class Builder {
        private Long id;
        private String courseCode;
        private String courseName;
        private String description;
        private Integer yearOfStudy;
        private String semester;
        private TvetLevel tvetLevel = TvetLevel.LEVEL_6_DIPLOMA;
        private String intakeCohort;

        public Builder id(Long id) { this.id = id; return this; }
        public Builder courseCode(String courseCode) { this.courseCode = courseCode; return this; }
        public Builder courseName(String courseName) { this.courseName = courseName; return this; }
        public Builder description(String description) { this.description = description; return this; }
        public Builder yearOfStudy(Integer yearOfStudy) { this.yearOfStudy = yearOfStudy; return this; }
        public Builder semester(String semester) { this.semester = semester; return this; }
        public Builder tvetLevel(TvetLevel tvetLevel) { this.tvetLevel = tvetLevel; return this; }
        public Builder intakeCohort(String intakeCohort) { this.intakeCohort = intakeCohort; return this; }
        public Course build() {
            return new Course(id, courseCode, courseName, description, yearOfStudy, semester, tvetLevel, intakeCohort);
        }
    }

    @Override
    public String toString() {
        return courseCode + " – " + courseName;
    }
}
