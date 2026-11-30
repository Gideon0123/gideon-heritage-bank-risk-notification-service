-- Stage 7: indexes used by notification inbox and delivery-history APIs.
CREATE INDEX IF NOT EXISTS idx_notification_deliveries_history
    ON notification_deliveries (created_at DESC, notification_id);

CREATE INDEX IF NOT EXISTS idx_notifications_user_active_created
    ON notifications (user_id, archived_at, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_notifications_user_unread_active
    ON notifications (user_id, read_at, expires_at)
    WHERE archived_at IS NULL AND read_at IS NULL;

CREATE INDEX IF NOT EXISTS idx_notification_preferences_user_category
    ON notification_preferences (user_id, category, channel);
