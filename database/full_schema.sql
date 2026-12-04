-- Full fresh-install schema based on the SiswaGigs ERD and data dictionary.
-- Run only against an empty database. This script does not drop existing tables.
-- Long text fields use VARCHAR(4000) for broad database compatibility.
-- USERS and PASSWORD_HASH retain the names used by the existing application.

CREATE TABLE USERS (
    user_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    full_name VARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    phone_number VARCHAR(20),
    role VARCHAR(20) NOT NULL,
    CONSTRAINT users_role_valid
        CHECK (role IN ('STUDENT', 'EMPLOYER', 'ADMIN'))
);

CREATE TABLE EMPLOYER (
    employer_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES USERS (user_id),
    company_name VARCHAR(100),
    company_description VARCHAR(4000),
    company_address VARCHAR(255),
    contact_number VARCHAR(20)
);

CREATE TABLE JOB (
    job_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employer_id INTEGER NOT NULL REFERENCES EMPLOYER (employer_id),
    job_title VARCHAR(100) NOT NULL,
    job_description VARCHAR(4000),
    job_location VARCHAR(255),
    job_type VARCHAR(50),
    hourly_rate DECIMAL(10, 2) NOT NULL,
    required_hours DECIMAL(6, 2),
    job_status VARCHAR(20) DEFAULT 'Open' NOT NULL,
    date_posted DATE DEFAULT CURRENT_DATE NOT NULL,
    application_deadline DATE
);

CREATE TABLE APPLICATION (
    application_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES USERS (user_id),
    job_id INTEGER NOT NULL REFERENCES JOB (job_id),
    application_date DATE DEFAULT CURRENT_DATE NOT NULL,
    application_status VARCHAR(20) DEFAULT 'Pending' NOT NULL,
    cover_letter VARCHAR(4000) NOT NULL,
    CONSTRAINT application_status_valid
        CHECK (application_status IN ('Pending', 'Hired', 'Rejected')),
    CONSTRAINT application_user_job_unique UNIQUE (user_id, job_id)
);

CREATE TABLE WAGE (
    wage_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    application_id INTEGER NOT NULL REFERENCES APPLICATION (application_id),
    hours_worked DECIMAL(6, 2) NOT NULL,
    hourly_rate DECIMAL(10, 2) NOT NULL,
    gross_pay DECIMAL(10, 2) NOT NULL,
    platform_fee DECIMAL(10, 2) NOT NULL,
    net_pay DECIMAL(10, 2) NOT NULL,
    payment_status VARCHAR(20) DEFAULT 'Pending' NOT NULL,
    payment_date DATE
);

CREATE TABLE SKILL (
    skill_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    skill_name VARCHAR(100) NOT NULL,
    skill_description VARCHAR(4000)
);

CREATE TABLE STUDENT_SKILL (
    student_skill_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES USERS (user_id),
    skill_id INTEGER NOT NULL REFERENCES SKILL (skill_id),
    skill_level VARCHAR(30),
    CONSTRAINT student_skill_user_skill_unique UNIQUE (user_id, skill_id)
);

CREATE TABLE JOB_SKILL (
    job_skill_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    job_id INTEGER NOT NULL REFERENCES JOB (job_id),
    skill_id INTEGER NOT NULL REFERENCES SKILL (skill_id),
    CONSTRAINT job_skill_job_skill_unique UNIQUE (job_id, skill_id)
);
