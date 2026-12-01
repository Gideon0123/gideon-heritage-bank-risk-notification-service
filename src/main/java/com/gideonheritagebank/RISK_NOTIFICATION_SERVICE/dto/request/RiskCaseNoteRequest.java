package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

@Schema(description = "RiskCaseNote request data transfer object.")
public record RiskCaseNoteRequest(

        @Schema(description = "Investigation note to append to the risk case.")
        @NotBlank
        @Size(max = 5000)
        String note
) {}
