package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationPreference;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationCategory;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import java.time.Instant;
import java.time.LocalTime;
import java.util.UUID;

@Schema(description = "NotificationPreference response data transfer object.")
public record NotificationPreferenceResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Notification category.")
        NotificationCategory category,

        @Schema(description = "Notification delivery channel. EMAIL and IN_APP are currently supported.")
        NotificationChannel channel,

        @Schema(description = "Whether the selected notification channel is enabled for this category.")
        boolean enabled,

        @Schema(description = "Whether quiet hours should defer delivery on this channel.")
        boolean quietHoursEnabled,

        @Schema(description = "Local time when quiet hours begin.")

        LocalTime quietHoursStart,

        @Schema(description = "Local time when quiet hours end.")
        LocalTime quietHoursEnd,

        @Schema(description = "IANA time-zone identifier used to interpret quiet hours.")
        String timeZone,

        @Schema(description = "UTC timestamp when the record was created.")
        Instant createdAt,

        @Schema(description = "UTC timestamp when the record was last updated.")
        Instant updatedAt
) {
    public static NotificationPreferenceResponse from(NotificationPreference preference) {

        return new NotificationPreferenceResponse(
                preference.getId(),
                preference.getCategory(),
                preference.getChannel(),
                preference.isEnabled(),
                preference.isQuietHoursEnabled(),
                preference.getQuietHoursStart(),
                preference.getQuietHoursEnd(),
                preference.getTimeZone(),
                preference.getCreatedAt(),
                preference.getUpdatedAt()
        );
    }
}