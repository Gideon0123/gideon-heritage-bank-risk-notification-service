package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCaseNote;
import java.time.Instant;
import java.util.UUID;

public record RiskCaseNoteResponse(
        UUID id,
        UUID authorUserId,
        String note,
        Instant createdAt
){
    public static RiskCaseNoteResponse from(RiskCaseNote caseNote){
        return new RiskCaseNoteResponse(
                caseNote.getId(),
                caseNote.getAuthorUserId(),
                caseNote.getNote(),
                caseNote.getCreatedAt()
        );
    }
}
