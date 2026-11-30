package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskSignalType;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record RiskSignalInput(

        @NotNull
        RiskSignalType type,
        BigDecimal value,
        @Size(max = 2000)
        String detailsJson
) {}
