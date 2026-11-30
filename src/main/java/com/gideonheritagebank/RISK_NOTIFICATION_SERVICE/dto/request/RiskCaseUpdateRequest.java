package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskCaseStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record RiskCaseUpdateRequest(
        @NotNull
        RiskCaseStatus status,

        @Size(max = 4000)
        String notes
) {}
