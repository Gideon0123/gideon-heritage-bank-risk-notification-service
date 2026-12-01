package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskSignalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

@Schema(description = "RiskSignalInput data transfer object.")
public record RiskSignalInput(

        @Schema(description = "Risk signal type.")
        @NotNull
        RiskSignalType type,

        @Schema(description = "Observed numeric value for the risk signal.")
        BigDecimal value,

        @Schema(description = "Optional JSON details describing the signal.")
        @Size(max = 2000)
        String detailsJson
) {}
