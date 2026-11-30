package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationResponse;

import java.util.UUID;

public record ClaimedInAppDelivery(
        UUID deliveryId,
        UUID userId,
        String workerId,
        int attemptNumber,
        String encryptedContent,
        NotificationResponse notification
) {
}
