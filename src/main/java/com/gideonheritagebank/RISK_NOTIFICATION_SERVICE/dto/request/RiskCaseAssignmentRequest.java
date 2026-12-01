package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

@Schema(description = "RiskCaseAssignment request data transfer object.")
public record RiskCaseAssignmentRequest(

        @Schema(description = "Identity Service user ID of the assigned staff member.")
        @NotNull
        UUID assignedTo
) {}