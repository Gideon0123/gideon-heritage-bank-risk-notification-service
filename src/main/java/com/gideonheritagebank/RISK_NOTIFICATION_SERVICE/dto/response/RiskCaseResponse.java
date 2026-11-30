package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCase;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.*;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RiskCaseResponse(
        UUID id,
        UUID assessmentId,
        UUID userId,
        String subjectId,
        int score,
        RiskLevel riskLevel,
        RiskDecision decision,
        RiskCaseStatus status,
        UUID assignedTo,
        String summary,
        String resolutionNotes,
        Instant createdAt,
        Instant updatedAt,
        Instant resolvedAt,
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