package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.*;
import jakarta.validation.constraints.*;import java.math.BigDecimal;

@Schema(description = "RiskRuleCreate request data transfer object.")
public record RiskRuleCreateRequest(

        @Schema(description = "Stable unique key identifying the risk rule.")
        @NotBlank
        @Size(max=100)
        String ruleKey,

        @Schema(description = "Human-readable name of the risk rule.")
        @NotBlank
        @Size(max=160)
        String name,

        @Schema(description = "Human-readable description of the template or rule.")
        @Size(max=1000)
        String description,

        @Schema(description = "Type of risk signal evaluated by the rule.")
        @NotNull
        RiskSignalType signalType,

        @Schema(description = "Comparison operator applied to the observed signal value.")
        @NotNull
        RiskRuleOperator operator,

        @Schema(description = "Numeric threshold used by the rule, where applicable.")
        BigDecimal threshold,

        @Schema(description = "Risk score weight assigned when the rule is triggered, from 1 to 100.")
        @Min(1)
        @Max(100)
        int weight,

        @Schema(description = "Risk level assigned when the rule is triggered.")
        @NotNull
        RiskLevel severity,

        @Schema(description = "Decision associated with the rule.")
        @NotNull
        RiskDecision decision
) {}
