package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationTemplate;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationContentFormat;
import io.swagger.v3.oas.annotations.media.Schema;

import java.time.Instant;
import java.util.UUID;

@Schema(description = "NotificationTemplate response data transfer object.")
public record NotificationTemplateResponse(

        @Schema(description = "Unique identifier of the resource.")
        UUID id,

        @Schema(description = "Stable logical key identifying the notification template.")
        String templateKey,

        @Schema(description = "Notification delivery channel. EMAIL and IN_APP are currently supported.")
        NotificationChannel channel,

        @Schema(description = "Locale identifier.")
        String locale,

        @Schema(description = "Version number of the notification template.")
        int version,

        @Schema(description = "Whether the rule or template is currently active.")
        boolean active,

        @Schema(description = "Email subject template. Required for EMAIL templates.")
        String subjectTemplate,

        @Schema(description = "Notification title template.")
        String titleTemplate,

        @Schema(description = "Notification body template.")
        String bodyTemplate,

        @Schema(description = "Content format used to render the body.")
        NotificationContentFormat contentFormat,

        @Schema(description = "Human-readable description of the template or rule.")
        String description,

        @Schema(description = "UTC timestamp when the record was created.")
        Instant createdAt,

        @Schema(description = "UTC timestamp when the record was last updated.")
        Instant updatedAt
) {
    public static NotificationTemplateResponse from(NotificationTemplate template) {

        return new NotificationTemplateResponse(
                template.getId(),
                template.getTemplateKey(),
                template.getChannel(),
                template.getLocale(),
                template.getVersion(),
                template.isActive(),
                template.getSubjectTemplate(),
                template.getTitleTemplate(),
                template.getBodyTemplate(),
                template.getContentFormat(),
                template.getDescription(),
                template.getCreatedAt(),
                template.getUpdatedAt()
        );
    }
}
