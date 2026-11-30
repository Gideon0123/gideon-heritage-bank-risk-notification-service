package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;
import org.springframework.context.event.EventListener;
import org.springframework.web.socket.messaging.SessionConnectedEvent;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationWebSocketPublisher {

    private final SimpMessagingTemplate messagingTemplate;
    private final NotificationRepository notificationRepository;

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void publishUnreadCountChanged(
            NotificationUnreadCountChangedEvent event
    ) {
        publishUnreadCount(event.userId());
    }

    @EventListener
    public void onSessionConnected(
            SessionConnectedEvent event
    ) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(event.getMessage());

        if(accessor.getUser() instanceof JwtAuthenticationToken jwt) {

            try {
                publishUnreadCount(UUID.fromString(jwt.getToken().getSubject()));
            }
            catch (RuntimeException ex) {
                log.warn(
                        "Unable to publish initial unread notification count for " +
                                "authenticated WebSocket session."
                );
            }
        }
    }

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