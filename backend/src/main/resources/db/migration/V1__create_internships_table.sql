CREATE TABLE internships
(
    id              BIGSERIAL PRIMARY KEY,
    company         VARCHAR(150) NOT NULL,
    position        VARCHAR(200) NOT NULL,
    location        VARCHAR(150),
    application_url VARCHAR(500),
    status          VARCHAR(30) NOT NULL,
    deadline        DATE,
    applied_date    DATE,
    notes           TEXT,
    created_at      TIMESTAMP WITH TIME ZONE NOT NULL,
    updated_at      TIMESTAMP WITH TIME ZONE NOT NULL,

    CONSTRAINT chk_internship_status CHECK (
        status IN (
                   'SAVED',
                   'APPLIED',
                   'ASSESSMENT',
                   'INTERVIEW',
                   'OFFER',
                   'REJECTED',
                   'WITHDRAWN'
            )
        )
);