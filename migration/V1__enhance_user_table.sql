-- V2__enhance_user.sql
-- Safely enhance existing 'user' table with audit fields, constraints, and refresh token

-- 1. Add audit columns (idempotent)
ALTER TABLE user
    ADD COLUMN IF NOT EXISTS created_at TIMESTAMP
    DEFAULT CURRENT_TIMESTAMP NOT NULL,

    ADD COLUMN IF NOT EXISTS updated_at TIMESTAMP
    DEFAULT CURRENT_TIMESTAMP NOT NULL
    ON UPDATE CURRENT_TIMESTAMP;

-- 2. Ensure email has no NULLs or empty strings
UPDATE user
SET email = CONCAT('temp_user_', id, '@fix.local')
WHERE email IS NULL OR email = '' OR email = 'unknown';

-- 3. Remove duplicate emails (keep lowest ID)
DELETE t1 FROM user t1
INNER JOIN user t2
WHERE
    t1.id > t2.id
    AND t1.email = t2.email;

-- 4. Now safe: enforce NOT NULL + UNIQUE on email
ALTER TABLE user
    MODIFY email VARCHAR(255) NOT NULL;

ALTER TABLE user
    ADD CONSTRAINT IF NOT EXISTS uq_user_email UNIQUE (email);

-- 5. Fix refresh token column (if exists with wrong name/type)
ALTER TABLE user
    CHANGE COLUMN IF EXISTS refreshtoken refreshtoken VARCHAR(512) NULL;

-- 6. Add unique constraint on refresh token (optional but recommended)
ALTER TABLE user
    ADD CONSTRAINT IF NOT EXISTS uq_user_refreshtoken UNIQUE (refreshtoken);