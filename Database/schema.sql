-- Optional: the app runs this automatically on startup (CREATE ... IF NOT EXISTS).
-- Only run it by hand if you want to create the tables yourself, e.g. in pgAdmin's Query Tool on the BIRS database.

CREATE TABLE IF NOT EXISTS users (
    user_id   SERIAL PRIMARY KEY,
    username  VARCHAR(100) NOT NULL,
    password  VARCHAR(200) NOT NULL,
    full_name VARCHAR(150) NOT NULL,
    purok     VARCHAR(150) NOT NULL,
    role      VARCHAR(20)  NOT NULL CHECK (role IN ('resident','admin'))
);
CREATE UNIQUE INDEX IF NOT EXISTS users_username_ci ON users (LOWER(username));

CREATE TABLE IF NOT EXISTS incidents (
    seq           BIGSERIAL PRIMARY KEY,
    id            VARCHAR(30)  NOT NULL UNIQUE,
    kind          VARCHAR(20)  NOT NULL,
    category      VARCHAR(100) NOT NULL,
    title         VARCHAR(200) NOT NULL,
    reporter      VARCHAR(150) NOT NULL,
    reporter_user VARCHAR(100) NOT NULL,
    location      VARCHAR(200) NOT NULL,
    description   TEXT         NOT NULL,
    media         VARCHAR(255) NOT NULL DEFAULT '',
    filed_date    DATE         NOT NULL,
    status        VARCHAR(30)  NOT NULL,
    assigned_to   VARCHAR(150) NOT NULL DEFAULT 'Unassigned',
    verified      BOOLEAN      NOT NULL DEFAULT FALSE
);

-- If your database was created before urgency was removed from the app, drop the old column:
ALTER TABLE incidents DROP COLUMN IF EXISTS urgency;

CREATE TABLE IF NOT EXISTS incident_notes (
    note_id     BIGSERIAL PRIMARY KEY,
    incident_id VARCHAR(30)  NOT NULL REFERENCES incidents (id),
    note        TEXT         NOT NULL,
    noted_by    VARCHAR(150) NOT NULL,
    noted_at    TIMESTAMP
);

DO $$ BEGIN
    IF EXISTS (SELECT 1 FROM information_schema.columns WHERE table_schema = current_schema()
               AND table_name = 'incidents' AND column_name = 'note') THEN
        INSERT INTO incident_notes (incident_id, note, noted_by)
        SELECT id, note, 'Barangay Staff' FROM incidents WHERE note <> '' ORDER BY seq;
        ALTER TABLE incidents DROP COLUMN note;
    END IF;
END $$;

CREATE TABLE IF NOT EXISTS activity_log (
    log_id    BIGSERIAL PRIMARY KEY,
    title     VARCHAR(200) NOT NULL,
    detail    TEXT         NOT NULL,
    logged_at TIMESTAMP    NOT NULL
);

CREATE SEQUENCE IF NOT EXISTS case_seq START WITH 49;
