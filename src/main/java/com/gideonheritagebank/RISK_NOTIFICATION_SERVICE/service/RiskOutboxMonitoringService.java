package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskOutboxMonitoringResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskDecisionOutbox;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskOutboxStatus;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskDecisionOutboxRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiskOutboxMonitoringService{

    private final RiskDecisionOutboxRepository repository;

    public RiskOutboxMonitoringResponse snapshot(){

        return new RiskOutboxMonitoringResponse(
                count(RiskOutboxStatus.PENDING)
                ,count(RiskOutboxStatus.PROCESSING),
                count(RiskOutboxStatus.RETRY_SCHEDULED),
                count(RiskOutboxStatus.PUBLISHED),
                count(RiskOutboxStatus.DEAD_LETTERED),

                repository.findFirstByStatusOrderByCreatedAtAsc(
                                RiskOutboxStatus.PENDING
                        ).map(RiskDecisionOutbox::getCreatedAt).
                        orElse(null),

                repository.findFirstByStatusOrderByCreatedAtAsc(
                        RiskOutboxStatus.DEAD_LETTERED
                ).map(RiskDecisionOutbox::getCreatedAt).orElse(null),

                Instant.now()
        );

    }

    private long count(RiskOutboxStatus status){

        return repository.countByStatus(status);
    }
}
