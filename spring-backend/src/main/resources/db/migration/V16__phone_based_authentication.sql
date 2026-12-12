-- Phone is the primary credential for new accounts; email remains optional.
-- Existing email accounts retain their current addresses and can keep signing in.
ALTER TABLE users ALTER COLUMN email DROP NOT NULL;
ALTER TABLE users ADD COLUMN phone_number VARCHAR(30);

ALTER TABLE users
    ADD CONSTRAINT chk_users_phone_or_email
        CHECK (phone_number IS NOT NULL OR email IS NOT NULL),
    ADD CONSTRAINT chk_users_phone_format
        CHECK (phone_number IS NULL OR phone_number ~ '^[+][1-9][0-9]{7,14}$');

CREATE UNIQUE INDEX uq_users_phone_number ON users (phone_number) WHERE phone_number IS NOT NULL;
