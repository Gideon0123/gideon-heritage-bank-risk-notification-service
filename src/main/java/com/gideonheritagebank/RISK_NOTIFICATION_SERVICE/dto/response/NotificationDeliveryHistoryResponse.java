package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationDelivery;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationDeliveryStatus;
import java.time.Instant;
import java.util.UUID;

@Schema(description = "NotificationDeliveryHistory response data transfer object.")
public record NotificationDeliveryHistoryResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Identifier of the notification associated with this delivery or response.")
        UUID notificationId,

        @Schema(description = "Notification delivery channel. EMAIL and IN_APP are currently supported.")
        NotificationChannel channel,

        @Schema(description = "Requested risk case status.")
        NotificationDeliveryStatus status,

        @Schema(description = "Delivery provider used for the attempt.")
        String provider,

        @Schema(description = "Identifier returned by the delivery provider.")
        String providerMessageId,

        @Schema(description = "Number of delivery attempts performed.")
        int attemptCount,

        @Schema(description = "Maximum number of delivery attempts allowed.")
        int maxAttempts,

        @Schema(description = "UTC timestamp when the next retry is scheduled.")
        Instant nextAttemptAt,

        @Schema(description = "UTC timestamp of the most recent delivery attempt.")
        Instant lastAttemptAt,

        @Schema(description = "UTC timestamp when the provider accepted the delivery.")
        Instant sentAt,

        @Schema(description = "UTC timestamp when delivery was confirmed.")
        Instant deliveredAt,

        @Schema(description = "UTC timestamp when delivery permanently failed.")
        Instant failedAt,

        @Schema(description = "UTC timestamp when the record was created.")
        Instant createdAt,

        @Schema(description = "UTC timestamp when the record was last updated.")
        Instant updatedAt

) {
    public static NotificationDeliveryHistoryResponse from(NotificationDelivery delivery) {

        return new NotificationDeliveryHistoryResponse(
                delivery.getId(),
                delivery.getNotification().getId(),
                delivery.getChannel(),
                delivery.getStatus(),
                delivery.getProvider(),
                delivery.getProviderMessageId(),
                delivery.getAttemptCount(),
                delivery.getMaxAttempts(),
                delivery.getNextAttemptAt(),
                delivery.getLastAttemptAt(),
                delivery.getSentAt(),
                delivery.getDeliveredAt(),
                delivery.getFailedAt(),
                delivery.getCreatedAt(),
                delivery.getUpdatedAt()
        );
    }
}
