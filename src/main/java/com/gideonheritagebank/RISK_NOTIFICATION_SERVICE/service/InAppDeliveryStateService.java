package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import org.springframework.cache.annotation.CacheEvict;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationDelivery;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationDeliveryStatus;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationDeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class InAppDeliveryStateService {

    private final NotificationDeliveryRepository deliveryRepository;

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_DELIVERY_HISTORY, allEntries = true)
    public Optional<ClaimedInAppDelivery> claim(
            UUID deliveryId,
            UUID expectedNotificationId,
            String workerId
    ) {
        NotificationDelivery delivery = deliveryRepository.findByIdForUpdate(deliveryId)
                .orElseThrow(() -> new IllegalStateException("In-app delivery does not exist."));

        if (delivery.getChannel() != NotificationChannel.IN_APP) {
            throw new IllegalStateException("Delivery is not an IN_APP delivery.");
        }

        if (expectedNotificationId != null
                && !expectedNotificationId.equals(delivery.getNotification().getId())) {
            throw new IllegalStateException("Delivery does not belong to the supplied notification.");
        }

        if (isTerminalOrProcessing(delivery.getStatus())) {
            return Optional.empty();
        }

        if (delivery.getStatus() != NotificationDeliveryStatus.PENDING
                && delivery.getStatus() != NotificationDeliveryStatus.RETRY_SCHEDULED) {
            return Optional.empty();
        }

        Instant now = Instant.now();
        if (delivery.getNextAttemptAt() != null && delivery.getNextAttemptAt().isAfter(now)) {
            return Optional.empty();
        }

        if (!delivery.hasAttemptsRemaining()) {
            delivery.markDeadLettered("Maximum in-app delivery attempts reached.");
            return Optional.empty();
        }

        delivery.markProcessing(workerId, now.plusSeconds(60));

        return Optional.of(new ClaimedInAppDelivery(
                delivery.getId(),
                delivery.getNotification().getUserId(),
                workerId,
                delivery.getAttemptCount(),
                delivery.getEncryptedContent(),
                NotificationResponse.from(delivery.getNotification())
        ));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_DELIVERY_HISTORY, allEntries = true)
    public void markSent(UUID deliveryId, String workerId) {
        NotificationDelivery delivery = findOwnedProcessingDelivery(deliveryId, workerId);
        delivery.markSent("SPRING_WEBSOCKET_SIMPLE_BROKER", deliveryId.toString());
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_DELIVERY_HISTORY, allEntries = true)
    public void scheduleRetry(UUID deliveryId, String workerId) {
        NotificationDelivery delivery = findOwnedProcessingDelivery(deliveryId, workerId);
        if (!delivery.hasAttemptsRemaining()) {
            delivery.markDeadLettered("In-app broker delivery failed after maximum attempts.");
            return;
        }
        delivery.scheduleRetry(
                Instant.now().plusSeconds(30),
                "In-app broker publication failed."
        );
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_DELIVERY_HISTORY, allEntries = true)
    public void recoverExpired(UUID deliveryId, Instant now) {
        NotificationDelivery delivery = deliveryRepository.findByIdForUpdate(deliveryId)
                .orElseThrow(() -> new IllegalStateException("In-app delivery was not found."));

        if (delivery.getChannel() != NotificationChannel.IN_APP
                || delivery.getStatus() != NotificationDeliveryStatus.PROCESSING
                || delivery.getLockedUntil() == null
                || delivery.getLockedUntil().isAfter(now)) {
            return;
        }

        delivery.recoverExpiredLease(
                now,
                now.plusSeconds(30),
                "In-app delivery worker lease expired."
        );
    }

    private NotificationDelivery findOwnedProcessingDelivery(UUID deliveryId, String workerId) {
        NotificationDelivery delivery = deliveryRepository.findByIdForUpdate(deliveryId)
                .orElseThrow(() -> new IllegalStateException("In-app delivery was not found."));

        if (delivery.getStatus() != NotificationDeliveryStatus.PROCESSING
                || workerId == null
                || !workerId.equals(delivery.getLockedBy())) {
            throw new IllegalStateException("In-app worker does not own this delivery.");
        }

        return delivery;
    }

    private boolean isTerminalOrProcessing(NotificationDeliveryStatus status) {
        return status == NotificationDeliveryStatus.SENT
                || status == NotificationDeliveryStatus.DELIVERED
                || status == NotificationDeliveryStatus.FAILED
                || status == NotificationDeliveryStatus.DEAD_LETTERED
                || status == NotificationDeliveryStatus.CANCELLED
                || status == NotificationDeliveryStatus.PROCESSING;
    }
}
