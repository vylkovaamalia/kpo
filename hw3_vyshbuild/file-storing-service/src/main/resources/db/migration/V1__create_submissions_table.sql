CREATE TABLE submissions (
                             id UUID PRIMARY KEY,

                             student_id VARCHAR(100) NOT NULL,
                             assignment_id VARCHAR(100) NOT NULL,
                             submitted_at TIMESTAMPTZ NOT NULL,

                             artifact_id UUID NOT NULL UNIQUE,
                             original_name VARCHAR(255) NOT NULL,
                             file_size BIGINT NOT NULL,
                             content_type VARCHAR(255),

                             CONSTRAINT chk_student_id
                                 CHECK (btrim(student_id) <> ''),

                             CONSTRAINT chk_assignment_id
                                 CHECK (btrim(assignment_id) <> ''),

                             CONSTRAINT chk_original_name
                                 CHECK (btrim(original_name) <> ''),

                             CONSTRAINT chk_file_size
                                 CHECK (file_size >= 0)
);

CREATE INDEX idx_submissions_assignment_id
    ON submissions (assignment_id);
