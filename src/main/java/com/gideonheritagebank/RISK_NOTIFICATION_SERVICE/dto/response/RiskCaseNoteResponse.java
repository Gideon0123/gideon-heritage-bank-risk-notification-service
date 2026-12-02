package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCaseNote;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "RiskCaseNote response data transfer object.")
public record RiskCaseNoteResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Identity Service user ID of the note author.")
        UUID authorUserId,

        @Schema(description = "Investigation note to append to the risk case.")
        String note,

        @Schema(description = "UTC timestamp when the record was created.")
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
