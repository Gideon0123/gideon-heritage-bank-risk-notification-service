package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskSignal;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;import java.util.UUID;
public interface RiskSignalRepository extends JpaRepository<RiskSignal, UUID>{

    List<RiskSignal> findAllByAssessmentIdOrderByCreatedAtAsc(UUID assessmentId);

}
