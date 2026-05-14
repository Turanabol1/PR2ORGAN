-- =============================================================
-- Система обліку донорів органів
-- DDL-скрипт для створення схеми бази даних
-- =============================================================

-- Таблиця ролей користувачів
CREATE TABLE IF NOT EXISTS roles (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    name       TEXT    NOT NULL UNIQUE,
    description TEXT
);

-- Таблиця користувачів системи (аутентифікація/авторизація)
CREATE TABLE IF NOT EXISTS users (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    username      TEXT    NOT NULL UNIQUE,
    password_hash TEXT    NOT NULL,
    email         TEXT    NOT NULL UNIQUE,
    role_id       INTEGER NOT NULL,
    created_at    TEXT    NOT NULL DEFAULT (datetime('now')),
    is_active     INTEGER NOT NULL DEFAULT 1,
    CONSTRAINT fk_users_role FOREIGN KEY (role_id) REFERENCES roles(id)
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);
CREATE INDEX IF NOT EXISTS idx_users_email    ON users(email);

-- Таблиця медичних закладів
CREATE TABLE IF NOT EXISTS medical_institutions (
    id        INTEGER PRIMARY KEY AUTOINCREMENT,
    name      TEXT    NOT NULL UNIQUE,
    city      TEXT    NOT NULL,
    address   TEXT    NOT NULL,
    phone     TEXT,
    email     TEXT,
    is_active INTEGER NOT NULL DEFAULT 1
);

-- Таблиця донорів органів
CREATE TABLE IF NOT EXISTS donors (
    id                   INTEGER PRIMARY KEY AUTOINCREMENT,
    first_name           TEXT    NOT NULL,
    last_name            TEXT    NOT NULL,
    birth_date           TEXT    NOT NULL,
    gender               TEXT    NOT NULL CHECK (gender IN ('MALE', 'FEMALE')),
    blood_type           TEXT    NOT NULL CHECK (blood_type IN ('A+','A-','B+','B-','AB+','AB-','O+','O-')),
    phone                TEXT,
    email                TEXT,
    address              TEXT,
    institution_id       INTEGER,
    status               TEXT    NOT NULL DEFAULT 'ACTIVE'
                                 CHECK (status IN ('ACTIVE','DECEASED','INACTIVE')),
    registration_date    TEXT    NOT NULL DEFAULT (datetime('now')),
    notes                TEXT,
    CONSTRAINT fk_donors_institution FOREIGN KEY (institution_id)
        REFERENCES medical_institutions(id)
);

CREATE INDEX IF NOT EXISTS idx_donors_blood_type  ON donors(blood_type);
CREATE INDEX IF NOT EXISTS idx_donors_status      ON donors(status);
CREATE INDEX IF NOT EXISTS idx_donors_last_name   ON donors(last_name);

-- Таблиця типів органів
CREATE TABLE IF NOT EXISTS organ_types (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT    NOT NULL UNIQUE,
    description TEXT,
    is_paired   INTEGER NOT NULL DEFAULT 0
);

-- Таблиця донорства органів (зв'язок N:M між donors та organ_types)
CREATE TABLE IF NOT EXISTS donor_organs (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    donor_id        INTEGER NOT NULL,
    organ_type_id   INTEGER NOT NULL,
    donation_date   TEXT    NOT NULL DEFAULT (datetime('now')),
    status          TEXT    NOT NULL DEFAULT 'AVAILABLE'
                             CHECK (status IN ('AVAILABLE','TRANSPLANTED','EXPIRED','REJECTED')),
    notes           TEXT,
    CONSTRAINT fk_donor_organs_donor      FOREIGN KEY (donor_id)      REFERENCES donors(id),
    CONSTRAINT fk_donor_organs_organ_type FOREIGN KEY (organ_type_id) REFERENCES organ_types(id),
    CONSTRAINT uq_donor_organ UNIQUE (donor_id, organ_type_id)
);

CREATE INDEX IF NOT EXISTS idx_donor_organs_donor      ON donor_organs(donor_id);
CREATE INDEX IF NOT EXISTS idx_donor_organs_organ_type ON donor_organs(organ_type_id);
CREATE INDEX IF NOT EXISTS idx_donor_organs_status     ON donor_organs(status);

-- Тригер: при зміні статусу донора на DECEASED — відмічати всі органи як EXPIRED, якщо не TRANSPLANTED
CREATE TRIGGER IF NOT EXISTS trg_donor_deceased
AFTER UPDATE OF status ON donors
WHEN NEW.status = 'DECEASED'
BEGIN
    UPDATE donor_organs
       SET status = 'EXPIRED'
     WHERE donor_id = NEW.id
       AND status = 'AVAILABLE';
END;
