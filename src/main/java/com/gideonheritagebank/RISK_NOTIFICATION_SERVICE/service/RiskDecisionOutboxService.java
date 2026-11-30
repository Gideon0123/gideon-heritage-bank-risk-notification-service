package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskDecisionOutbox;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskOutboxStatus;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskDecisionOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RiskDecisionOutboxService {

    private final RiskDecisionOutboxRepository repository;

    @Transactional
    public void markPublished(UUID outboxId, String workerId) {
        RiskDecisionOutbox outbox = find(outboxId);
        verifyOwnership(outbox, workerId);
        outbox.published();
    }

    @Transactional
    public void scheduleRetry(UUID outboxId, String workerId, Exception failure) {
        RiskDecisionOutbox outbox = find(outboxId);
        if (outbox.getStatus() != RiskOutboxStatus.PROCESSING
                || workerId == null
                || !workerId.equals(outbox.getLockedBy())) {
            return;
        }

        int exponent = Math.clamp(outbox.getAttemptCount() - 1, 0, 5);
        long delaySeconds = Math.clamp(15L * (1L << exponent), 5, 900);
        outbox.retry(Instant.now().plusSeconds(delaySeconds), safeMessage(failure));
    }

    @Transactional
    public void recoverExpired(int batchSize) {
        Instant now = Instant.now();
        for (RiskDecisionOutbox outbox : repository.claimExpired(now, batchSize)) {
            outbox.recover(now.plusSeconds(15));
        }
    }

    private RiskDecisionOutbox find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalStateException("Risk decision outbox record was not found."));
    }

    private void verifyOwnership(RiskDecisionOutbox outbox, String workerId) {
        if (outbox.getStatus() != RiskOutboxStatus.PROCESSING
                || workerId == null
                || !workerId.equals(outbox.getLockedBy())) {
            throw new IllegalStateException("Risk outbox worker does not own this record.");
        }
    }

    private String safeMessage(Exception failure) {
        return failure == null ? "Unknown risk outbox failure." : failure.getClass().getSimpleName();
    }
}
