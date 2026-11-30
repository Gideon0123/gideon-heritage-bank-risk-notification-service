package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UuidGenerator;
import java.time.Instant;
import java.util.UUID;

@Getter
@Entity
@Table(
        name="risk_case_notes",
        indexes = {
                @Index(name="idx_risk_case_note_case_created",columnList="risk_case_id, created_at")
        }
)
@NoArgsConstructor(access=AccessLevel.PROTECTED)
public class RiskCaseNote {

    @Id
    @GeneratedValue
    @UuidGenerator
    private UUID id;

    @ManyToOne(fetch=FetchType.LAZY,optional=false)
    @JoinColumn(name="risk_case_id",nullable=false)
    private RiskCase riskCase;

    @Column(name="author_user_id",nullable=false)
    private UUID authorUserId;

    @Column(nullable=false,columnDefinition="TEXT")
    private String note;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    public static RiskCaseNote create(
            RiskCase c,
            UUID author,
            String note
    ){
        if(author == null || note == null || note.isBlank())
            throw new IllegalArgumentException("Author and note are required.");

        RiskCaseNote caseNote = new RiskCaseNote();
        caseNote.riskCase = c;
        caseNote.authorUserId = author;
        caseNote.note = note.trim();
        return caseNote;
    }
}
