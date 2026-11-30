package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskDecisionOutbox;
import jakarta.persistence.EntityManager;
import jakarta.persistence.PersistenceContext;
import jakarta.persistence.Query;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Repository
public class RiskDecisionOutboxRepositoryImpl implements RiskDecisionOutboxRepositoryCustom {

    @PersistenceContext
    private EntityManager entityManager;

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public List<RiskDecisionOutbox> claimAvailable(
            String workerId,
            Instant now,
            Instant leaseExpiry,
            int batchSize
    ) {
        if (workerId == null || workerId.isBlank()) {
            throw new IllegalArgumentException("Risk outbox worker ID is required.");
        }
        if (now == null || leaseExpiry == null || !leaseExpiry.isAfter(now)) {
            throw new IllegalArgumentException("A valid risk outbox lease expiry is required.");
        }
        if (batchSize < 1) {
            throw new IllegalArgumentException("Risk outbox batch size must be positive.");
        }

        String sql = """
                SELECT *
                FROM risk_decision_outbox
                WHERE status IN ('PENDING', 'RETRY_SCHEDULED')
                  AND available_at <= :now
                  AND attempt_count < max_attempts
                ORDER BY available_at ASC, created_at ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
                """;

        Query query = entityManager.createNativeQuery(sql, RiskDecisionOutbox.class);
        query.setParameter("now", now);
        query.setParameter("batchSize", batchSize);

        List<RiskDecisionOutbox> records = query.getResultList();
        records.forEach(record -> record.claim(workerId, leaseExpiry));
        entityManager.flush();
        return records;
    }

    @Override
    @Transactional
    @SuppressWarnings("unchecked")
    public List<RiskDecisionOutbox> claimExpired(Instant now, int batchSize) {
        if (now == null || batchSize < 1) {
            throw new IllegalArgumentException("A valid time and positive batch size are required.");
        }

        String sql = """
                SELECT *
                FROM risk_decision_outbox
                WHERE status = 'PROCESSING'
                  AND locked_until <= :now
                ORDER BY locked_until ASC
                LIMIT :batchSize
                FOR UPDATE SKIP LOCKED
                """;

        Query query = entityManager.createNativeQuery(sql, RiskDecisionOutbox.class);
        query.setParameter("now", now);
        query.setParameter("batchSize", batchSize);
        return query.getResultList();
    }
}
