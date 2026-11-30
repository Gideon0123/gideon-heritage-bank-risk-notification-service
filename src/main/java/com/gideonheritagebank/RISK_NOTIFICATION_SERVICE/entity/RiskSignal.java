package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskSignalType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "risk_signals",
        indexes = @Index(name = "idx_risk_signal_assessment", columnList = "assessment_id")
)
@NoArgsConstructor(access=AccessLevel.PROTECTED)
public class RiskSignal {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_id",nullable = false)
    private RiskAssessment assessment;

    @Enumerated(EnumType.STRING)
    @Column(name = "signal_type", nullable = false, length = 50)
    private RiskSignalType signalType;

    @Column(name = "observed_value", precision = 19, scale = 4)
    private BigDecimal observedValue;

    @Column(nullable = false)
    private boolean triggered;

    @Column(name = "matched_rule_key", length = 100)
    private String matchedRuleKey;

    @Column(name = "points_awarded", nullable = false)
    private int pointsAwarded;

    @Column(name = "details_json", columnDefinition = "TEXT")
    private String detailsJson;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static RiskSignal create(
            RiskAssessment assessment,
            RiskSignalType type,
            BigDecimal value,
            boolean triggered,
            String ruleKey,
            int points,
            String details
    ){
        RiskSignal signal = new RiskSignal();
        signal.assessment = assessment;
        signal.signalType = type;
        signal.observedValue = value;
        signal.triggered = triggered;
        signal.matchedRuleKey = ruleKey;
        signal.pointsAwarded = points;
        signal.detailsJson = details;
        return signal;
    }
}
