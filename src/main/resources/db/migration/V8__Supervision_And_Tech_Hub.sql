-- ============================================================
-- V8: Supervision Queue & Tech Hub
-- ============================================================

-- ── Consultation Slots ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS consultation_slots (
    id                    BIGSERIAL PRIMARY KEY,
    lecturer_id           BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    slot_date             DATE,
    day_of_week           VARCHAR(15),
    start_time            TIME        NOT NULL,
    end_time              TIME        NOT NULL,
    venue                 VARCHAR(100) NOT NULL,
    slot_duration_minutes INT         NOT NULL DEFAULT 15,
    is_active             BOOLEAN     NOT NULL DEFAULT TRUE,
    created_at            TIMESTAMP   NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_consult_slots_lecturer ON consultation_slots(lecturer_id);

-- ── Supervision Bookings ──────────────────────────────────────
CREATE TABLE IF NOT EXISTS supervision_bookings (
    id               BIGSERIAL PRIMARY KEY,
    slot_id          BIGINT      NOT NULL REFERENCES consultation_slots(id) ON DELETE CASCADE,
    student_id       BIGINT      NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    project_title    VARCHAR(200) NOT NULL,
    milestone_stage  VARCHAR(30)  NOT NULL
        CHECK (milestone_stage IN ('PROPOSAL','SYSTEM_DESIGN','PROTOTYPE','FINAL_DOCUMENTATION')),
    agenda_notes     TEXT,
    status           VARCHAR(20)  NOT NULL DEFAULT 'BOOKED'
        CHECK (status IN ('BOOKED','COMPLETED','CANCELLED')),
    booked_at        TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_supervision_slot    ON supervision_bookings(slot_id);
CREATE INDEX IF NOT EXISTS idx_supervision_student ON supervision_bookings(student_id);

-- ── Tech Opportunities ────────────────────────────────────────
CREATE TABLE IF NOT EXISTS tech_opportunities (
    id               BIGSERIAL PRIMARY KEY,
    title            VARCHAR(200) NOT NULL,
    category         VARCHAR(30)  NOT NULL
        CHECK (category IN ('INDUSTRIAL_ATTACHMENT','HACKATHON','TECH_WORKSHOP')),
    organization     VARCHAR(150) NOT NULL,
    description      TEXT,
    application_link VARCHAR(500),
    deadline         DATE,
    posted_by        BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

-- ── Project Archives ──────────────────────────────────────────
CREATE TABLE IF NOT EXISTS project_archives (
    id                BIGSERIAL PRIMARY KEY,
    project_title     VARCHAR(200) NOT NULL,
    student_names     TEXT         NOT NULL,
    cohort_code       VARCHAR(40),
    tvet_level        VARCHAR(30),
    tech_stack        VARCHAR(300),
    abstract_summary  TEXT,
    github_or_demo_url VARCHAR(500),
    completion_year   INT          NOT NULL,
    approved_by       BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at        TIMESTAMP    NOT NULL DEFAULT NOW()
);
