-- ============================================================
-- V5__Poe_And_Lab_Tickets.sql
-- Phase 2+: CDACC Portfolio of Evidence (PoE) & Lab Fault Tickets
-- ============================================================

-- Allow designating student class representatives for lab fault reporting
ALTER TABLE users
    ADD COLUMN IF NOT EXISTS is_class_rep BOOLEAN NOT NULL DEFAULT FALSE;

-- ─── CDACC PRACTICAL TASKS (PoE) ─────────────────────────
CREATE TABLE IF NOT EXISTS practical_tasks (
    id          BIGSERIAL    PRIMARY KEY,
    title       VARCHAR(200) NOT NULL,
    description TEXT,
    unit_id     BIGINT       NOT NULL REFERENCES units(id) ON DELETE CASCADE,
    created_by  BIGINT                REFERENCES users(id) ON DELETE SET NULL,
    due_date    DATE,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_practical_tasks_unit_id ON practical_tasks(unit_id);

-- ─── STUDENT PRACTICAL SUBMISSIONS (PoE) ─────────────────
CREATE TABLE IF NOT EXISTS practical_submissions (
    id                BIGSERIAL    PRIMARY KEY,
    task_id           BIGINT       NOT NULL REFERENCES practical_tasks(id) ON DELETE CASCADE,
    student_id        BIGINT       NOT NULL REFERENCES users(id)           ON DELETE CASCADE,
    file_path         VARCHAR(500) NOT NULL,
    original_filename VARCHAR(255) NOT NULL,
    file_size         BIGINT       NOT NULL,
    competency_status VARCHAR(30)  NOT NULL DEFAULT 'PENDING'
                                   CHECK (competency_status IN ('PENDING','COMPETENT','NOT_YET_COMPETENT')),
    lecturer_remarks  TEXT,
    submitted_at      TIMESTAMP    NOT NULL DEFAULT NOW(),
    graded_at         TIMESTAMP,
    CONSTRAINT uq_task_student UNIQUE (task_id, student_id)
);

CREATE INDEX IF NOT EXISTS idx_practical_sub_task_id    ON practical_submissions(task_id);
CREATE INDEX IF NOT EXISTS idx_practical_sub_student_id ON practical_submissions(student_id);

-- ─── COMPUTER LAB ISSUE TRACKER ──────────────────────────
CREATE TABLE IF NOT EXISTS lab_tickets (
    id               BIGSERIAL    PRIMARY KEY,
    venue            VARCHAR(80)  NOT NULL,
    title            VARCHAR(200) NOT NULL,
    description      TEXT         NOT NULL,
    status           VARCHAR(20)  NOT NULL DEFAULT 'OPEN'
                                  CHECK (status IN ('OPEN','IN_PROGRESS','RESOLVED')),
    reported_by      BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    resolution_notes TEXT,
    created_at       TIMESTAMP    NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_lab_tickets_status ON lab_tickets(status);
CREATE INDEX IF NOT EXISTS idx_lab_tickets_venue  ON lab_tickets(venue);
