package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationOutboxStatus;

import java.time.Instant;
import java.util.Map;

@Schema(description = "NotificationOutboxMonitoringSnapshot data transfer object.")
public record NotificationOutboxMonitoringSnapshot(

        @Schema(description = "Record counts grouped by outbox status.")
        Map<NotificationOutboxStatus, Long> statusCounts,

        @Schema(description = "Total number of records in the outbox.")
        long totalRecords,

        @Schema(description = "Number of pending records.")
        long pendingCount,

        @Schema(description = "Number of records currently processing.")
        long processingCount,

        @Schema(description = "Number of retry-scheduled records.")
        long retryScheduledCount,

        @Schema(description = "Number of published records.")
        long publishedCount,

        @Schema(description = "Number of dead-lettered records.")
        long deadLetteredCount,

        @Schema(description = "Creation time of the oldest pending record.")
        Instant oldestPendingCreatedAt,

        @Schema(description = "Age in seconds of the oldest pending record.")
        Long oldestPendingAgeSeconds,

        @Schema(description = "Creation time of the oldest retry-scheduled record.")
        Instant oldestRetryCreatedAt,

        @Schema(description = "Creation time of the oldest processing record.")
        Instant oldestProcessingCreatedAt,

        @Schema(description = "Creation time of the oldest dead-lettered record.")
        Instant oldestDeadLetterCreatedAt,

        @Schema(description = "Whether the outbox backlog has crossed its configured alert threshold.")
        boolean backlogAlert,

        @Schema(description = "UTC timestamp when the monitoring snapshot was calculated.")
        Instant checkedAt

) {
}