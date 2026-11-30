package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;

public record RiskCaseAssignmentRequest(
        @NotNull
        UUID assignedTo
) {}