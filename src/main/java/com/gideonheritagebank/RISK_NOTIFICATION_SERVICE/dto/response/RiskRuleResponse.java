package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskRule;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.*;import java.math.BigDecimal;import java.time.Instant;import java.util.UUID;

@Schema(description = "RiskRule response data transfer object.")
public record RiskRuleResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Stable unique key identifying the risk rule.")
        String ruleKey,

        @Schema(description = "Human-readable name of the risk rule.")
        String name,

        @Schema(description = "Human-readable description of the template or rule.")
        String description,

        @Schema(description = "Type of risk signal evaluated by the rule.")
        RiskSignalType signalType,

        @Schema(description = "Comparison operator applied to the observed signal value.")
        RiskRuleOperator operator,

        @Schema(description = "Numeric threshold used by the rule, where applicable.")
        BigDecimal threshold,

        @Schema(description = "Risk score weight assigned when the rule is triggered, from 1 to 100.")
        int weight,

        @Schema(description = "Risk level assigned when the rule is triggered.")
        RiskLevel severity,

        @Schema(description = "Decision associated with the rule.")
        RiskDecision decision,

        @Schema(description = "Whether the rule or template is currently active.")
        boolean active,

        @Schema(description = "UTC timestamp when the record was created.")
        Instant createdAt,

        @Schema(description = "UTC timestamp when the record was last updated.")
        Instant updatedAt
){
    public static RiskRuleResponse from(RiskRule rule){
        return new RiskRuleResponse(
                rule.getId(),
                rule.getRuleKey(),
                rule.getName(),
                rule.getDescription(),
                rule.getSignalType(),
                rule.getOperator(),
                rule.getThreshold(),
                rule.getWeight(),
                rule.getSeverity(),
                rule.getDecision(),
                rule.isActive(),
                rule.getCreatedAt(),
                rule.getUpdatedAt());
    }
}
