package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationContentFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

@Schema(description = "NotificationTemplateCreate request data transfer object.")
public record NotificationTemplateCreateRequest(

        @Schema(description = "Stable logical key identifying the notification template.")
        @NotBlank
        @Size(max = 120)
        String templateKey,

        @Schema(description = "Notification delivery channel. EMAIL and IN_APP are currently supported.")
        @NotNull
        NotificationChannel channel,

        @Schema(description = "Locale identifier.")
        @NotBlank
        @Size(max = 20)
        String locale,

        @Schema(description = "Email subject template. Required for EMAIL templates.")
        @Size(max = 500)
        String subjectTemplate,

        @Schema(description = "Notification title template.")
        @Size(max = 500)
        String titleTemplate,

        @Schema(description = "Notification body template.")
        @NotBlank
        String bodyTemplate,

        @Schema(description = "Content format used to render the body.")
        @NotNull
        NotificationContentFormat contentFormat,

        @Schema(description = "Human-readable description of the template or rule.")
        @Size(max = 500)
        String description
) {}
