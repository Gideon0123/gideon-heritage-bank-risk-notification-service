package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskSignal;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskSignalType;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;

public record RiskSignalResponse(
        UUID id,
        RiskSignalType signalType,
        BigDecimal observedValue,
        boolean triggered,
        String matchedRuleKey,
        int pointsAwarded,
        String detailsJson,
        Instant createdAt
){
    public static RiskSignalResponse from(RiskSignal signal){

        return new RiskSignalResponse(
                signal.getId(),
                signal.getSignalType(),
                signal.getObservedValue(),
                signal.isTriggered(),
                signal.getMatchedRuleKey(),
                signal.getPointsAwarded(),
                signal.getDetailsJson(),
                signal.getCreatedAt()
        );
    }
}
