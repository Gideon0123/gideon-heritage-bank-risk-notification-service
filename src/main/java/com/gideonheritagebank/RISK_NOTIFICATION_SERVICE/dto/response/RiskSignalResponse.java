package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskSignal;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskSignalType;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;

@Schema(description = "RiskSignal response data transfer object.")
public record RiskSignalResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Type of risk signal evaluated by the rule.")
        RiskSignalType signalType,

        @Schema(description = "Numeric value observed for the risk signal.")
        BigDecimal observedValue,

        @Schema(description = "Whether the signal matched an active risk rule.")
        boolean triggered,

        @Schema(description = "Key of the risk rule matched by this signal.")
        String matchedRuleKey,

        @Schema(description = "Risk score points awarded for this signal.")
        int pointsAwarded,

        @Schema(description = "Optional JSON details describing the signal.")
        String detailsJson,

        @Schema(description = "UTC timestamp when the record was created.")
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
