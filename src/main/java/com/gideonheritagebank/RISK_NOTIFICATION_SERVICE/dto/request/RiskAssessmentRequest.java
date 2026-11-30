package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

public record RiskAssessmentRequest(
        UUID userId,

        UUID accountId,

        @NotBlank
        @Size(max = 120)
        String subjectId,

        @NotBlank
        @Size(max = 100)
        String sourceService,

        @NotBlank
        @Size(max = 160)
        String sourceEventId,

        @Size(max = 120)
        String transactionReference,

        @NotEmpty
        List<@Valid RiskSignalInput> signals
) {}
