-- V6: Student Notification Center & Departmental Messaging
-- Adds email notification preference to users and creates the notifications table.

ALTER TABLE users
    ADD COLUMN IF NOT EXISTS notify_email BOOLEAN NOT NULL DEFAULT TRUE;

CREATE TABLE IF NOT EXISTS notifications (
    id           BIGSERIAL    PRIMARY KEY,
    recipient_id BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    sender_id    BIGINT       REFERENCES users(id) ON DELETE SET NULL,
    category     VARCHAR(30)  NOT NULL,
    title        VARCHAR(150) NOT NULL,
    message      TEXT         NOT NULL,
    action_url   VARCHAR(255),
    is_read      BOOLEAN      NOT NULL DEFAULT FALSE,
    created_at   TIMESTAMP    NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_read_created
    ON notifications (recipient_id, is_read, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_notifications_recipient_category
    ON notifications (recipient_id, category, created_at DESC);
