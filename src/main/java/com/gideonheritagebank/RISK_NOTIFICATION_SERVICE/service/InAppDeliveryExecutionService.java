package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class InAppDeliveryExecutionService {

    private static final String TITLE_BODY_SEPARATOR = "\n\n";

    private final InAppDeliveryStateService stateService;
    private final NotificationContentEncryptionService contentEncryptionService;
    private final SimpMessagingTemplate messagingTemplate;

    public void process(UUID deliveryId, UUID notificationId, String workerId) {
        var claimed = stateService.claim(deliveryId, notificationId, workerId);
        if (claimed.isEmpty()) {
            return;
        }

        ClaimedInAppDelivery delivery = claimed.get();
        try {
            String renderedContent = contentEncryptionService.decryptContent(delivery.encryptedContent());
            NotificationResponse notification = withRenderedContent(
                    delivery.notification(),
                    renderedContent
            );

            messagingTemplate.convertAndSendToUser(
                    delivery.userId().toString(),
                    "/queue/notifications",
                    notification
            );
            stateService.markSent(delivery.deliveryId(), workerId);

            log.debug(
                    "In-app notification dispatched to user destination. deliveryId={}, userId={}",
                    delivery.deliveryId(),
                    delivery.userId()
            );
        } catch (Exception exception) {
            log.error(
                    "In-app notification broker dispatch failed. deliveryId={}, exceptionType={}",
                    delivery.deliveryId(),
                    exception.getClass().getSimpleName()
            );
            stateService.scheduleRetry(delivery.deliveryId(), workerId);
        }
    }

    private NotificationResponse withRenderedContent(
            NotificationResponse original,
            String renderedContent
    ) {
        int separatorIndex = renderedContent.indexOf(TITLE_BODY_SEPARATOR);
        if (separatorIndex < 1) {
            return new NotificationResponse(
                    original.id(), original.notificationType(), original.category(),
                    original.title(), renderedContent, original.actionUrl(), original.metadataJson(),
                    original.createdAt(), original.expiresAt(), original.readAt(), original.archivedAt(),
                    original.read(), original.archived(), original.expired()
            );
        }

        String title = renderedContent.substring(0, separatorIndex);
        String body = renderedContent.substring(separatorIndex + TITLE_BODY_SEPARATOR.length());

        return new NotificationResponse(
                original.id(), original.notificationType(), original.category(),
                title, body, original.actionUrl(), original.metadataJson(),
                original.createdAt(), original.expiresAt(), original.readAt(), original.archivedAt(),
                original.read(), original.archived(), original.expired()
        );
    }
}
