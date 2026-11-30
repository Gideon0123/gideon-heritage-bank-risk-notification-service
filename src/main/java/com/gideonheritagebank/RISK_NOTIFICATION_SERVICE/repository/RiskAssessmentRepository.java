package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskAssessment;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskLevel;
import org.springframework.data.domain.Page;import org.springframework.data.domain.Pageable;import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;import java.util.UUID;

public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment,UUID>{

    Optional<RiskAssessment> findBySourceServiceAndSourceEventId(
            String service,
            String eventId
    );

    Page<RiskAssessment> findAllByOrderByCreatedAtDesc(
            Pageable pageable
    );

    Page<RiskAssessment> findAllByRiskLevelOrderByCreatedAtDesc(
            RiskLevel level,
            Pageable pageable
    );
}

