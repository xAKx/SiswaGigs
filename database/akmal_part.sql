-- Requires USERS and JOB to exist first.

CREATE TABLE APPLICATION (
    application_id INTEGER GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    user_id INTEGER NOT NULL REFERENCES USERS (USER_ID),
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
