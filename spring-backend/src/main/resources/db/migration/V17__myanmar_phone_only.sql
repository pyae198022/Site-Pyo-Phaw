-- Only Myanmar mobile numbers are allowed on users.phone_number.
-- Format after app normalization: +959 + 8–9 digits (e.g. +959123456789).

-- Clear non-Myanmar phones when the account still has an email login.
UPDATE users
SET phone_number = NULL
WHERE phone_number IS NOT NULL
  AND phone_number !~ '^\+959[0-9]{8,9}$'
  AND email IS NOT NULL;

-- Remaining non-Myanmar phones (no email) will fail the CHECK below on purpose.

ALTER TABLE users DROP CONSTRAINT chk_users_phone_format;
ALTER TABLE users
    ADD CONSTRAINT chk_users_phone_format
        CHECK (phone_number IS NULL OR phone_number ~ '^\+959[0-9]{8,9}$');
