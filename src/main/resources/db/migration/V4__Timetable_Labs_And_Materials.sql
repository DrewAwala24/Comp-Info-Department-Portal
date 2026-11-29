-- ============================================================
-- V4__Timetable_Labs_And_Materials.sql
-- Phase 2: Standardized Lab Venues Index + Study Materials Repo
-- ============================================================

-- Fast lookup for timetable conflict detection
CREATE INDEX IF NOT EXISTS idx_timetables_day_venue
    ON timetables(day_of_week, venue_hall);

-- ─── STUDY MATERIALS & KNEC/CDACC PAST PAPERS ────────────
CREATE TABLE IF NOT EXISTS study_materials (
    id                BIGSERIAL    PRIMARY KEY,
    title             VARCHAR(200) NOT NULL,
    category          VARCHAR(40)  NOT NULL
                                   CHECK (category IN ('LECTURE_NOTES','LAB_MANUAL','KNEC_PAST_PAPER','CDACC_GUIDE')),
    file_path         VARCHAR(500) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    file_size         BIGINT       NOT NULL,
    course_id         BIGINT       NOT NULL REFERENCES courses(id) ON DELETE CASCADE,
    unit_id           BIGINT                REFERENCES units(id)   ON DELETE SET NULL,
    uploaded_by       BIGINT                REFERENCES users(id)   ON DELETE SET NULL,
    uploaded_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_materials_course_id   ON study_materials(course_id);
CREATE INDEX IF NOT EXISTS idx_materials_unit_id     ON study_materials(unit_id);
CREATE INDEX IF NOT EXISTS idx_materials_uploaded_at ON study_materials(uploaded_at DESC);
