package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationDeliveryStatus;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationDeliveryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class InAppDeliveryScheduler {

    private final NotificationDeliveryRepository deliveryRepository;
    private final InAppDeliveryExecutionService executionService;
    private final InAppDeliveryStateService stateService;
    private final String workerId = "in-app-scheduler-" + UUID.randomUUID();

    @Scheduled(fixedDelayString = "${notification.in-app.retry-fixed-delay-millis:5000}")
    public void retryDueDeliveries() {
        List<UUID> dueIds = deliveryRepository.findDueDeliveryIds(
                NotificationChannel.IN_APP,
                List.of(NotificationDeliveryStatus.PENDING, NotificationDeliveryStatus.RETRY_SCHEDULED),
                Instant.now(),
                PageRequest.of(0, 25)
        );

        dueIds.forEach(id -> executionService.process(id, null, workerId));
    }

    @Scheduled(fixedDelayString = "${notification.in-app.recovery-fixed-delay-millis:10000}")
    public void recoverExpiredLeases() {
        Instant now = Instant.now();
        List<UUID> expiredIds = deliveryRepository.findExpiredLeaseIds(
                NotificationChannel.IN_APP,
                NotificationDeliveryStatus.PROCESSING,
                now,
                PageRequest.of(0, 50)
        );

        expiredIds.forEach(id -> stateService.recoverExpired(id, now));
    }
}
