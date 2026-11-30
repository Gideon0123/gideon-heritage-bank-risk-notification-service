package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationTemplate;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationContentFormat;
import java.time.Instant;
import java.util.UUID;

public record NotificationTemplateResponse(
        UUID id,
        String templateKey,
        NotificationChannel channel,
        String locale,
        int version,
        boolean active,
        String subjectTemplate,
        String titleTemplate,
        String bodyTemplate,
        NotificationContentFormat contentFormat,
        String description,
        Instant createdAt,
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
