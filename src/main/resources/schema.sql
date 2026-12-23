CREATE UNIQUE INDEX IF NOT EXISTS organizer_profile_email_lower_unique
    ON organizer_profile (lower(email));
