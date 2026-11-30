package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskDecision;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskLevel;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "risk_assessments",
        uniqueConstraints = @UniqueConstraint(
                name = "uq_risk_assessment_source_event",
                columnNames = {"source_service", "source_event_id"}
        ),
        indexes = {
                @Index(name = "idx_risk_assessment_user_created", columnList = "user_id, created_at"),
                @Index(name = "idx_risk_assessment_level_created", columnList = "risk_level, created_at")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskAssessment {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "account_id")
    private UUID accountId;

    @Column(name = "subject_id", nullable = false, length = 120)
    private String subjectId;

    @Column(name = "source_service", nullable = false, length = 100)
    private String sourceService;

    @Column(name = "source_event_id", nullable = false, length = 160)
    private String sourceEventId;

    @Column(name = "transaction_reference", length = 120)
    private String transactionReference;

    @Column(nullable = false)
    private int score;

    @Enumerated(EnumType.STRING)
    @Column(name = "risk_level", nullable = false, length = 20)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskDecision decision;

    @Column(columnDefinition = "TEXT")
    private String rationale;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Version
    @Column(nullable = false)
    private long version;

    public static RiskAssessment create(
            UUID userId,
            UUID accountId,
            String subjectId,
            String sourceService,
            String sourceEventId,
            String transactionReference,
            int score,
            RiskLevel riskLevel,
            RiskDecision decision,
            String rationale
    ) {
        if (subjectId == null || subjectId.isBlank()
                || sourceService == null || sourceService.isBlank()
                || sourceEventId == null || sourceEventId.isBlank()) {
            throw new IllegalArgumentException("Assessment subject and source event identifiers are required.");
        }

        RiskAssessment assessment = new RiskAssessment();
        assessment.userId = userId;
        assessment.accountId = accountId;
        assessment.subjectId = subjectId.trim();
        assessment.sourceService = sourceService.trim();
        assessment.sourceEventId = sourceEventId.trim();
        assessment.transactionReference = transactionReference;
        assessment.score = Math.clamp(score, 0, 100);
        assessment.riskLevel = Objects.requireNonNull(riskLevel);
        assessment.decision = Objects.requireNonNull(decision);
        assessment.rationale = rationale;
        return assessment;
    }
}
