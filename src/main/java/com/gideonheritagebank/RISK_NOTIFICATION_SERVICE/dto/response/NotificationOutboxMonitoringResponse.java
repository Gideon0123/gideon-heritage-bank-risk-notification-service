package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import java.time.Instant;

import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;

@Schema(description = "NotificationOutboxMonitoring response data transfer object.")
public record NotificationOutboxMonitoringResponse(

        @Schema(description = "Total number of records in the outbox.")
        long totalRecords,

        @Schema(description = "Number of pending records.")
        long pending,

        @Schema(description = "Number of records currently being processed.")
        long processing,

        @Schema(description = "Number of records waiting for retry.")
        long retryScheduled,

        @Schema(description = "Number of successfully published records.")
        long published,

        @Schema(description = "Number of records moved to the dead-letter state.")
        long deadLettered,

        @Schema(description = "Creation time of the oldest pending record.")
        Instant oldestPendingCreatedAt,

        @Schema(description = "Creation time of the oldest retry-scheduled record.")
        Instant oldestRetryCreatedAt,

        @Schema(description = "Creation time of the oldest processing record.")
        Instant oldestProcessingCreatedAt,

        @Schema(description = "Creation time of the oldest dead-lettered record.")
        Instant oldestDeadLetterCreatedAt,

        @Schema(description = "UTC timestamp when the monitoring response was generated.")
        Instant generatedAt

) {
}