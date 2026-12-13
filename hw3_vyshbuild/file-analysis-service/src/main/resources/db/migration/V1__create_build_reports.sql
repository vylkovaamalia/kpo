CREATE TABLE build_reports (
    id UUID PRIMARY KEY,
    submission_id UUID NOT NULL UNIQUE,
    student_id VARCHAR(100) NOT NULL,
    assignment_id VARCHAR(100) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL,
    status VARCHAR(16) NOT NULL CHECK (status IN ('PASSED', 'FAILED', 'ERROR'))
);

CREATE INDEX idx_reports_assignment ON build_reports (assignment_id, created_at);

CREATE TABLE check_results (
    report_id UUID NOT NULL REFERENCES build_reports(id) ON DELETE CASCADE,
    position_index INTEGER NOT NULL CHECK (position_index >= 0),
    name VARCHAR(255) NOT NULL,
    passed BOOLEAN NOT NULL,
    message TEXT NOT NULL,
    PRIMARY KEY (report_id, position_index)
);
