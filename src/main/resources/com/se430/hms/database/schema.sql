-- Hospital Management System schema (SQLite).
-- Money is stored as integer cents, dates as ISO-8601 text.

CREATE TABLE IF NOT EXISTS users (
    id              INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name       TEXT    NOT NULL,
    email           TEXT    NOT NULL UNIQUE,
    password_hash   TEXT    NOT NULL,
    role            TEXT    NOT NULL CHECK (role IN ('ADMIN', 'STAFF')),
    failed_attempts INTEGER NOT NULL DEFAULT 0,
    locked_until    TEXT
);

CREATE TABLE IF NOT EXISTS departments (
    id          INTEGER PRIMARY KEY AUTOINCREMENT,
    name        TEXT NOT NULL UNIQUE COLLATE NOCASE,
    description TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS patients (
    id            INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name     TEXT NOT NULL,
    national_id   TEXT NOT NULL UNIQUE,
    date_of_birth TEXT NOT NULL,
    gender        TEXT NOT NULL,
    phone         TEXT NOT NULL,
    blood_type    TEXT NOT NULL,
    address       TEXT NOT NULL DEFAULT ''
);

CREATE TABLE IF NOT EXISTS doctors (
    id                     INTEGER PRIMARY KEY AUTOINCREMENT,
    full_name              TEXT    NOT NULL,
    email                  TEXT    NOT NULL UNIQUE,
    phone                  TEXT    NOT NULL,
    department_id          INTEGER NOT NULL REFERENCES departments (id) ON DELETE RESTRICT,
    specialization         TEXT    NOT NULL,
    consultation_fee_cents INTEGER NOT NULL CHECK (consultation_fee_cents > 0)
);

CREATE TABLE IF NOT EXISTS appointments (
    id         INTEGER PRIMARY KEY AUTOINCREMENT,
    patient_id INTEGER NOT NULL REFERENCES patients (id) ON DELETE RESTRICT,
    doctor_id  INTEGER NOT NULL REFERENCES doctors (id) ON DELETE RESTRICT,
    start_time TEXT    NOT NULL,
    reason     TEXT    NOT NULL,
    status     TEXT    NOT NULL CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED'))
);

CREATE INDEX IF NOT EXISTS idx_appointments_doctor ON appointments (doctor_id, start_time);

CREATE INDEX IF NOT EXISTS idx_appointments_patient ON appointments (patient_id, start_time);

CREATE TABLE IF NOT EXISTS prescriptions (
    id             INTEGER PRIMARY KEY AUTOINCREMENT,
    appointment_id INTEGER NOT NULL REFERENCES appointments (id) ON DELETE RESTRICT,
    diagnosis      TEXT    NOT NULL,
    medication     TEXT    NOT NULL,
    dosage         TEXT    NOT NULL,
    duration_days  INTEGER NOT NULL CHECK (duration_days > 0),
    instructions   TEXT    NOT NULL DEFAULT '',
    issued_on      TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS invoices (
    id                       INTEGER PRIMARY KEY AUTOINCREMENT,
    appointment_id           INTEGER NOT NULL UNIQUE REFERENCES appointments (id) ON DELETE RESTRICT,
    consultation_fee_cents   INTEGER NOT NULL,
    additional_charges_cents INTEGER NOT NULL DEFAULT 0,
    discount_percent         INTEGER NOT NULL DEFAULT 0,
    total_cents              INTEGER NOT NULL CHECK (total_cents > 0),
    issued_on                TEXT    NOT NULL
);

CREATE TABLE IF NOT EXISTS payments (
    id           INTEGER PRIMARY KEY AUTOINCREMENT,
    invoice_id   INTEGER NOT NULL REFERENCES invoices (id) ON DELETE RESTRICT,
    amount_cents INTEGER NOT NULL CHECK (amount_cents > 0),
    method       TEXT    NOT NULL CHECK (method IN ('CASH', 'CARD', 'INSURANCE')),
    paid_at      TEXT    NOT NULL
);
