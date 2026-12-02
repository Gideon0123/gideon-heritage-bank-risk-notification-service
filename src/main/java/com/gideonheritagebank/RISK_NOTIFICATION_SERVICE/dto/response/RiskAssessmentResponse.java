package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskAssessment;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.*;import java.time.Instant;import java.util.List;import java.util.UUID;
@Schema(description = "RiskAssessment response data transfer object.")
public record RiskAssessmentResponse(
        @Schema(description = "Unique identifier of the resource.")

        UUID id,
        @Schema(description = "User identifier supplied by the Identity Service.")

        UUID userId,
        @Schema(description = "Account identifier associated with the assessed activity, when applicable.")

        UUID accountId,
        @Schema(description = "Stable subject identifier used to correlate risk activity.")

        String subjectId,
        @Schema(description = "Name of the originating banking service.")

        String sourceService,
        @Schema(description = "Unique event identifier supplied by the originating service.")

        String sourceEventId,
        @Schema(description = "Optional transaction reference associated with the risk assessment.")

        String transactionReference,
        @Schema(description = "Calculated risk score.")

        int score,
        @Schema(description = "Calculated risk level.")

        RiskLevel riskLevel,
        @Schema(description = "Decision associated with the rule.")

        RiskDecision decision,
        @Schema(description = "Explanation of the risk assessment decision.")

        String rationale,
        @Schema(description = "UTC timestamp when the record was created.")

        Instant createdAt,
        @Schema(description = "Signals evaluated during the risk assessment.")

        List<RiskSignalResponse> signals,
        @Schema(description = "Risk case created for this assessment, if applicable.")

        UUID caseId
){
    public static RiskAssessmentResponse from(
            RiskAssessment assessment,
            List<RiskSignalResponse> signals,
            UUID caseId
    ){
        return new RiskAssessmentResponse(
                assessment.getId(),
                assessment.getUserId(),
                assessment.getAccountId(),
                assessment.getSubjectId(),
                assessment.getSourceService(),
                assessment.getSourceEventId(),
                assessment.getTransactionReference(),
                assessment.getScore(),
                assessment.getRiskLevel(),
                assessment.getDecision(),
                assessment.getRationale(),
                assessment.getCreatedAt(),
                signals,
                caseId
        );
    }
}
