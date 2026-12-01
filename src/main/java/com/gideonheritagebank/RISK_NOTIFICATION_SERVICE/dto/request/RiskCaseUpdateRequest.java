package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskCaseStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "RiskCaseUpdate request data transfer object.")
public record RiskCaseUpdateRequest(

        @Schema(description = "Requested risk case status.")
        @NotNull
        RiskCaseStatus status,

        @Schema(description = "Optional resolution or investigation notes.")
        @Size(max = 4000)
        String notes
) {}
