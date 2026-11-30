package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationContentFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record NotificationTemplateCreateRequest(

        @NotBlank
        @Size(max = 120)
        String templateKey,

        @NotNull
        NotificationChannel channel,

        @NotBlank
        @Size(max = 20)
        String locale,

        @Size(max = 500)
        String subjectTemplate,

        @Size(max = 500)
        String titleTemplate,

        @NotBlank
        String bodyTemplate,

        @NotNull
        NotificationContentFormat contentFormat,

        @Size(max = 500)
        String description
) {}
