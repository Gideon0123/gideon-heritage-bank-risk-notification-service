package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCaseNote;
import org.springframework.data.jpa.repository.JpaRepository;import java.util.List;import java.util.UUID;

public interface RiskCaseNoteRepository extends JpaRepository<RiskCaseNote, UUID>{

    List<RiskCaseNote> findAllByRiskCaseIdOrderByCreatedAtAsc(UUID riskCaseId);

}
