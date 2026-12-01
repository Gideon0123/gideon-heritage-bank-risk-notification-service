package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.time.LocalTime;

@Schema(description = "NotificationPreferenceUpdate request data transfer object.")
public record NotificationPreferenceUpdateRequest(

        @Schema(description = "Whether the selected notification channel is enabled for this category.")
        @NotNull
        Boolean enabled,

        @Schema(description = "Whether quiet hours should defer delivery on this channel.")
        boolean quietHoursEnabled,

        @Schema(description = "Local time when quiet hours begin.")
        LocalTime quietHoursStart,

        @Schema(description = "Local time when quiet hours end.")
        LocalTime quietHoursEnd,

        @Schema(description = "IANA time-zone identifier used to interpret quiet hours.")
        @NotBlank
        @Size(max = 64)
        String timeZone
) {}