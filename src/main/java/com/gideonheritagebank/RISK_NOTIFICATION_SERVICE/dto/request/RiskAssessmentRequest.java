package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import java.util.UUID;

@Schema(description = "RiskAssessment request data transfer object.")
public record RiskAssessmentRequest(
        @Schema(description = "User identifier supplied by the Identity Service.")

        UUID userId,

        @Schema(description = "Account identifier associated with the assessed activity, when applicable.")
        UUID accountId,

        @Schema(description = "Stable subject identifier used to correlate risk activity.")
        @NotBlank
        @Size(max = 120)
        String subjectId,

        @Schema(description = "Name of the originating banking service.")
        @NotBlank
        @Size(max = 100)
        String sourceService,

        @Schema(description = "Unique event identifier supplied by the originating service.")
        @NotBlank
        @Size(max = 160)
        String sourceEventId,

        @Schema(description = "Optional transaction reference associated with the risk assessment.")
        @Size(max = 120)
        String transactionReference,

        @Schema(description = "Signals evaluated during the risk assessment.")
        @NotEmpty
        List<@Valid RiskSignalInput> signals
) {}
