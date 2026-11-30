package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums;

public enum IdempotencyState {
    NOT_FOUND,
    PROCESSING,
    FINGERPRINT_MISMATCH,
    COMPLETED
}
