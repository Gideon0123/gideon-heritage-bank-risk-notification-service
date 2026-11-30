-- PUSH delivery is not available until device registration and a push provider exist.
-- Existing default rows were previously created as enabled; opt them out safely.

UPDATE notification_preferences
SET enabled = FALSE,
    updated_at = CURRENT_TIMESTAMP
WHERE channel = 'PUSH'
  AND enabled = TRUE;

ALTER TABLE notification_preferences
    ALTER COLUMN enabled SET DEFAULT FALSE;