package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class NotificationWebSocketPublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationRepository notificationRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishUnreadCountChanged(
            NotificationUnreadCountChangedEvent event
    ) {
        publishUnreadCount(event.userId());
    }

    /*
     * The initial unread count is fetched through the authenticated REST
     * endpoint after the STOMP client subscribes. Sending it from
     * SessionConnectedEvent is racy because the client has not subscribed yet.
     *
     * This publisher therefore sends only post-commit count changes.
     */
    private void publishUnreadCount(UUID userId) {
        long count = notificationRepository.countUnreadNotifications(
                userId,
                Instant.now()
        );

        messagingTemplate.convertAndSendToUser(
                userId.toString(),
                "/queue/notifications/unread-count",
                count
        );
    }
}