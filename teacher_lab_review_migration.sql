-- Teacher code review fields for lab submissions. Run once on the application database.
ALTER TABLE lab_submission ADD COLUMN IF NOT EXISTS review_status VARCHAR(20) NOT NULL DEFAULT 'PENDING';
ALTER TABLE lab_submission ADD COLUMN IF NOT EXISTS teacher_feedback TEXT;
ALTER TABLE lab_submission ADD COLUMN IF NOT EXISTS reviewed_by BIGINT REFERENCES sys_user(user_id) ON DELETE SET NULL;
ALTER TABLE lab_submission ADD COLUMN IF NOT EXISTS reviewed_at TIMESTAMPTZ;
ALTER TABLE lab_submission DROP CONSTRAINT IF EXISTS ck_lab_submission_review_status;
ALTER TABLE lab_submission ADD CONSTRAINT ck_lab_submission_review_status CHECK (review_status IN ('PENDING','APPROVED','REVISION_REQUIRED'));
