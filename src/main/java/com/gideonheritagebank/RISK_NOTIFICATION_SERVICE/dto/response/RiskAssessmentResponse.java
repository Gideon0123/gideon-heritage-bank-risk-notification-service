package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskAssessment;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.*;import java.time.Instant;import java.util.List;import java.util.UUID;
public record RiskAssessmentResponse(
        UUID id,
        UUID userId,
        UUID accountId,
        String subjectId,
        String sourceService,
        String sourceEventId,
        String transactionReference,
        int score,
        RiskLevel riskLevel,
        RiskDecision decision,
        String rationale,
        Instant createdAt,
        List<RiskSignalResponse> signals,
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
