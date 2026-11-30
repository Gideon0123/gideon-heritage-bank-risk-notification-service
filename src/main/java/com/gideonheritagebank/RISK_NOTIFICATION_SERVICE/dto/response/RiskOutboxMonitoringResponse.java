package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import java.time.Instant;

public record RiskOutboxMonitoringResponse(
        long pending,
        long processing,
        long retryScheduled,
        long published,
        long deadLettered,
        Instant oldestPendingCreatedAt,
        Instant oldestDeadLetterCreatedAt,
        Instant generatedAt
){}
