package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskCaseStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.hibernate.annotations.UuidGenerator;

import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(
        name = "risk_cases",
        uniqueConstraints = @UniqueConstraint(name = "uq_risk_case_assessment", columnNames = "assessment_id"),
        indexes = {
                @Index(name = "idx_risk_case_status_created", columnList = "status, created_at"),
                @Index(name = "idx_risk_case_assignee", columnList = "assigned_to")
        }
)
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class RiskCase {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "assessment_id", nullable = false)
    private RiskAssessment assessment;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private RiskCaseStatus status = RiskCaseStatus.OPEN;

    @Column(name = "assigned_to")
    private UUID assignedTo;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(name = "resolution_notes", columnDefinition = "TEXT")
    private String resolutionNotes;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "resolved_at")
    private Instant resolvedAt;

    @Version
    @Column(nullable = false)
    private long version;

    public static RiskCase open(RiskAssessment assessment, String summary) {
        RiskCase riskCase = new RiskCase();
        riskCase.assessment = assessment;
        riskCase.summary = summary == null || summary.isBlank()
                ? "Risk assessment requires investigation." : summary;
        return riskCase;
    }

    public void assign(UUID userId) {
        if (status == RiskCaseStatus.CLOSED) {
            throw new IllegalStateException("A closed risk case cannot be assigned.");
        }
        if (userId == null) {
            throw new IllegalArgumentException("Assignee user ID is required.");
        }
        this.assignedTo = userId;
    }

    public void updateStatus(RiskCaseStatus nextStatus, String notes) {
        if (nextStatus == null) {
            throw new IllegalArgumentException("Case status is required.");
        }
        if (!isAllowedTransition(status, nextStatus)) {
            throw new IllegalStateException(
                    "Risk case cannot transition from " + status + " to " + nextStatus + "."
            );
        }

        this.status = nextStatus;
        if (notes != null && !notes.isBlank()) {
            this.resolutionNotes = notes.trim();
        }

        if (nextStatus == RiskCaseStatus.RESOLVED || nextStatus == RiskCaseStatus.CLOSED) {
            this.resolvedAt = Instant.now();
        } else {
            this.resolvedAt = null;
        }
    }

    private boolean isAllowedTransition(RiskCaseStatus current, RiskCaseStatus next) {
        if (current == next) {
            return true;
        }

        return switch (current) {
            case OPEN -> next == RiskCaseStatus.INVESTIGATING
                    || next == RiskCaseStatus.ESCALATED
                    || next == RiskCaseStatus.RESOLVED
                    || next == RiskCaseStatus.CLOSED;
            case INVESTIGATING -> next == RiskCaseStatus.ESCALATED
                    || next == RiskCaseStatus.RESOLVED
                    || next == RiskCaseStatus.CLOSED;
            case ESCALATED -> next == RiskCaseStatus.INVESTIGATING
                    || next == RiskCaseStatus.RESOLVED
                    || next == RiskCaseStatus.CLOSED;
            case RESOLVED -> next == RiskCaseStatus.CLOSED;
            case CLOSED -> false;
        };
    }
}
