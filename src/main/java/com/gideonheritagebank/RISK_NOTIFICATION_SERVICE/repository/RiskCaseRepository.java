package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCase;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskCaseStatus;
import org.springframework.data.domain.Page;import org.springframework.data.domain.Pageable;import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;import java.util.UUID;

public interface RiskCaseRepository extends JpaRepository<RiskCase, UUID>{

    Page<RiskCase> findAllByOrderByCreatedAtDesc(Pageable pageable);

    Page<RiskCase> findAllByStatusOrderByCreatedAtDesc(RiskCaseStatus status,Pageable pageable);

    Optional<RiskCase> findByAssessmentId(UUID assessmentId);
}
