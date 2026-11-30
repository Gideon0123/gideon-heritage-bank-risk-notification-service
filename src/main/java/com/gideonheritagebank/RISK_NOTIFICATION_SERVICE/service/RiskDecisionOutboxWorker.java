package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskDecisionOutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.UUID;

@Component
@RequiredArgsConstructor
@Slf4j
public class RiskDecisionOutboxWorker {

    private static final long LEASE_SAFETY_MARGIN_SECONDS = 30;

    private final RiskDecisionOutboxRepository repository;
    private final RiskDecisionOutboxPublisher publisher;
    private final RiskDecisionOutboxService service;
    private final String workerId = "risk-outbox-worker-" + UUID.randomUUID();

    @Value("${risk.outbox.batch-size:20}")
    private int batchSize;

    @Value("${risk.outbox.lease-duration-seconds:60}")
    private long configuredLeaseSeconds;

    @Value("${risk.outbox.confirm-timeout-seconds:10}")
    private long confirmTimeoutSeconds;

    @Scheduled(fixedDelayString = "${risk.outbox.fixed-delay-millis:1000}")
    public void publishDue() {
        validateConfiguration();

        Instant now = Instant.now();
        long effectiveLeaseSeconds = Math.max(
                configuredLeaseSeconds,
                Math.addExact(
                        Math.multiplyExact((long) batchSize, confirmTimeoutSeconds),
                        LEASE_SAFETY_MARGIN_SECONDS
                )
        );

        var rows = repository.claimAvailable(
                workerId,
                now,
                now.plusSeconds(effectiveLeaseSeconds),
                batchSize
        );

        for (var row : rows) {
            try {
                publisher.publish(row);
                service.markPublished(row.getId(), workerId);
                log.info("Risk decision event published. outboxId={}, eventId={}",
                        row.getId(), row.getEventId());
            } catch (Exception exception) {
                log.error("Risk decision outbox publish failed. outboxId={}, exceptionType={}",
                        row.getId(), exception.getClass().getSimpleName());
                try {
                    service.scheduleRetry(row.getId(), workerId, exception);
                } catch (Exception retryException) {
                    log.error("Could not schedule risk decision outbox retry. outboxId={}, exceptionType={}",
                            row.getId(), retryException.getClass().getSimpleName());
                }
            }
        }
    }

    @Scheduled(fixedDelayString = "${risk.outbox.recovery-delay-millis:10000}")
    public void recoverExpired() {
        service.recoverExpired(50);
    }

    private void validateConfiguration() {
        if (batchSize < 1 || configuredLeaseSeconds < 1 || confirmTimeoutSeconds < 1) {
            throw new IllegalStateException("Risk outbox worker configuration must be positive.");
        }
    }
}
