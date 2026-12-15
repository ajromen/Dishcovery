-- Hibernate does not expand existing PostgreSQL enum CHECK constraints on schema update.
-- This script runs after JPA schema creation and keeps existing report rows intact.
ALTER TABLE report DROP CONSTRAINT IF EXISTS report_report_type_check;
ALTER TABLE report ADD CONSTRAINT report_report_type_check
    CHECK (report_type IN ('USER', 'RECIPE', 'REVIEW_COMMENT', 'IMAGE'));

ALTER TABLE report DROP CONSTRAINT IF EXISTS report_review_status_check;
ALTER TABLE report ADD CONSTRAINT report_review_status_check
    CHECK (review_status IN ('NEW', 'ACCEPTED', 'REJECTED', 'WITHDRAWN'));
