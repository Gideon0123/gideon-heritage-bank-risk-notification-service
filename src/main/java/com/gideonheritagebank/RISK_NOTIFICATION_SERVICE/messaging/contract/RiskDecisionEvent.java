package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.messaging.contract;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskAssessmentResponse;
import java.time.Instant;
import java.util.UUID;

public record RiskDecisionEvent(

        int schemaVersion,
        UUID eventId,
        String eventType,
        Instant occurredAt,
        RiskAssessmentResponse assessment
) {

    public static RiskDecisionEvent create(RiskAssessmentResponse assessment) {

        return new RiskDecisionEvent(
                1, UUID.randomUUID(),
                "RISK_ASSESSMENT_COMPLETED",
                Instant.now(),
                assessment
        );
    }
}
