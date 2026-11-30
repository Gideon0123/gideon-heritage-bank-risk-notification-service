package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums;

/**
 * Persisted notification delivery channels.
 * EMAIL and IN_APP are currently operational. PUSH is reserved for the
 * future device-token provider and must remain disabled until that provider
 * is implemented. SMS is retained only so legacy database rows can still
 * be deserialized; this service does not create or deliver SMS notifications.
 */
public enum NotificationChannel {

    EMAIL,
    IN_APP,
    PUSH,

    /** Legacy enum value retained for existing database rows; new SMS operations are rejected. */
    @Deprecated(since = "0.0.1", forRemoval = false)
    SMS
}