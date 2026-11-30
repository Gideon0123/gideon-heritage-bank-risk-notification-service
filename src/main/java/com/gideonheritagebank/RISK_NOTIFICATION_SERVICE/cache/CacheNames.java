package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache;

/** Central registry for Redis cache regions owned by Risk Notification Service. */
public final class CacheNames {

    private CacheNames() {
    }

    public static final String NOTIFICATION_INBOX = "notification-inbox";
    public static final String NOTIFICATION_HISTORY = "notification-history";
    public static final String NOTIFICATION_UNREAD_COUNT = "notification-unread-count";
    public static final String NOTIFICATION_DELIVERY_HISTORY = "notification-delivery-history";
    public static final String NOTIFICATION_PREFERENCES = "notification-preferences";
    public static final String NOTIFICATION_TEMPLATES = "notification-templates";

    public static final String RISK_RULES = "risk-rules";
    public static final String RISK_ASSESSMENTS = "risk-assessments";
    public static final String RISK_CASES = "risk-cases";
}
