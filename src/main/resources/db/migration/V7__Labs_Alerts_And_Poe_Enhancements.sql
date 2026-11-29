-- ============================================================
-- V7: Computer Labs, Urgent Alerts, PoE & LabTicket Enhancements
-- ============================================================

-- ── Computer Labs ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS computer_labs (
    id               BIGSERIAL PRIMARY KEY,
    name             VARCHAR(80)  NOT NULL UNIQUE,
    capacity         INT          NOT NULL DEFAULT 30,
    software_summary TEXT,
    is_active        BOOLEAN      NOT NULL DEFAULT TRUE
);

-- Seed the four departmental labs
INSERT INTO computer_labs (name, capacity, software_summary, is_active) VALUES
    ('Software Lab 1',           40, 'Windows 11, IntelliJ IDEA, VS Code, NetBeans, MySQL Workbench, Cisco Packet Tracer, MS Office', TRUE),
    ('Software Lab 2',           40, 'Windows 11, Eclipse IDE, Android Studio, Postman, XAMPP, LibreOffice, Python 3', TRUE),
    ('Hardware & Networking Lab', 30, 'Network cabling tools, Oscilloscopes, Multimeters, Cisco switches/routers (physical), Raspberry Pi kits', TRUE),
    ('Cisco Lab',                 25, 'Cisco IOS routers, Managed switches, Packet Tracer, GNS3, Wireshark, Linux terminals', TRUE)
ON CONFLICT (name) DO NOTHING;

-- ── Urgent Alerts ─────────────────────────────────────────────
CREATE TABLE IF NOT EXISTS urgent_alerts (
    id          BIGSERIAL PRIMARY KEY,
    course_id   BIGINT REFERENCES courses(id) ON DELETE CASCADE,
    title       VARCHAR(200) NOT NULL,
    message     TEXT         NOT NULL,
    alert_type  VARCHAR(30)  NOT NULL CHECK (alert_type IN ('LAB_CHANGE','CLASS_RESCHEDULED','URGENT_NOTICE')),
    expires_at  TIMESTAMP,
    created_by  BIGINT REFERENCES users(id) ON DELETE SET NULL,
    created_at  TIMESTAMP    NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_urgent_alerts_expires  ON urgent_alerts(expires_at);
CREATE INDEX IF NOT EXISTS idx_urgent_alerts_course   ON urgent_alerts(course_id);

-- ── LabTicket Enhancements ────────────────────────────────────
ALTER TABLE lab_tickets
    ADD COLUMN IF NOT EXISTS workstation_label VARCHAR(20),
    ADD COLUMN IF NOT EXISTS issue_type        VARCHAR(20) DEFAULT 'HARDWARE'
        CHECK (issue_type IN ('HARDWARE','SOFTWARE','NETWORK'));

-- ── PracticalTask Enhancements ────────────────────────────────
ALTER TABLE practical_tasks
    ADD COLUMN IF NOT EXISTS task_type    VARCHAR(30) NOT NULL DEFAULT 'LAB_SHEET'
        CHECK (task_type IN ('LAB_SHEET','NETWORK_TOPOLOGY','SOURCE_CODE','PROJECT_REPORT')),
    ADD COLUMN IF NOT EXISTS instructions TEXT;
