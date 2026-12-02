package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCase;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Schema(description = "RiskCase response data transfer object.")
public record RiskCaseResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Identifier of the risk assessment that created the case.")
        UUID assessmentId,

        @Schema(description = "User identifier supplied by the Identity Service.")
        UUID userId,

        @Schema(description = "Stable subject identifier used to correlate risk activity.")
        String subjectId,

        @Schema(description = "Calculated risk score.")
        int score,

        @Schema(description = "Calculated risk level.")
        RiskLevel riskLevel,

        @Schema(description = "Decision associated with the rule.")
        RiskDecision decision,

        @Schema(description = "Requested risk case status.")
        RiskCaseStatus status,

        @Schema(description = "Identity Service user ID of the assigned staff member.")
        UUID assignedTo,

        @Schema(description = "Summary of the risk investigation.")
        String summary,

        @Schema(description = "Notes recorded when resolving the risk case.")
        String resolutionNotes,

        @Schema(description = "UTC timestamp when the record was created.")
        Instant createdAt,

        @Schema(description = "UTC timestamp when the record was last updated.")
        Instant updatedAt,

        @Schema(description = "UTC timestamp when the case was resolved.")
        Instant resolvedAt,

        @Schema(description = "Optional resolution or investigation notes.")
        List<RiskCaseNoteResponse> notes

){
    public static RiskCaseResponse from(
            RiskCase riskCase,
            List<RiskCaseNoteResponse> notes
    ){
        var assessment = riskCase.getAssessment();
        return new RiskCaseResponse(
                riskCase.getId(),
                assessment.getId(),
                assessment.getUserId(),
                assessment.getSubjectId(),
                assessment.getScore(),
                assessment.getRiskLevel(),
                assessment.getDecision(),
                riskCase.getStatus(),
                riskCase.getAssignedTo(),
                riskCase.getSummary(),
                riskCase.getResolutionNotes(),
                riskCase.getCreatedAt(),
                riskCase.getUpdatedAt(),
                riskCase.getResolvedAt(),
                notes
        );
    }
}