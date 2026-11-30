-- Stage 8/9: configurable risk rules, risk assessments, signals and cases.

CREATE TABLE risk_rules (
    id UUID PRIMARY KEY,
    rule_key VARCHAR(100) NOT NULL,
    name VARCHAR(160) NOT NULL,
    description VARCHAR(1000),
    signal_type VARCHAR(50) NOT NULL,
    comparison_operator VARCHAR(40) NOT NULL,
    threshold NUMERIC(19,4),
    weight INTEGER NOT NULL,
    severity VARCHAR(20) NOT NULL,
    decision VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_risk_rule_key UNIQUE(rule_key),
    CONSTRAINT chk_risk_rule_weight CHECK(weight BETWEEN 1 AND 100),
    CONSTRAINT chk_risk_rule_operator CHECK(comparison_operator IN ('GREATER_THAN','GREATER_THAN_OR_EQUAL','LESS_THAN','LESS_THAN_OR_EQUAL','EQUAL','EXISTS')),
    CONSTRAINT chk_risk_rule_severity CHECK(severity IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    CONSTRAINT chk_risk_rule_decision CHECK(decision IN ('ALLOW','REVIEW','BLOCK')),
    CONSTRAINT chk_risk_rule_threshold CHECK(comparison_operator='EXISTS' OR threshold IS NOT NULL),
    CONSTRAINT chk_risk_rule_version CHECK(version >= 0)
);
CREATE INDEX idx_risk_rules_active_signal ON risk_rules(active, signal_type);

CREATE TABLE risk_assessments (
    id UUID PRIMARY KEY,
    user_id UUID,
    account_id UUID,
    subject_id VARCHAR(120) NOT NULL,
    source_service VARCHAR(100) NOT NULL,
    source_event_id VARCHAR(160) NOT NULL,
    transaction_reference VARCHAR(120),
    score INTEGER NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    decision VARCHAR(20) NOT NULL,
    rationale TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_risk_assessment_source_event UNIQUE(source_service, source_event_id),
    CONSTRAINT chk_risk_assessment_score CHECK(score BETWEEN 0 AND 100),
    CONSTRAINT chk_risk_assessment_level CHECK(risk_level IN ('LOW','MEDIUM','HIGH','CRITICAL')),
    CONSTRAINT chk_risk_assessment_decision CHECK(decision IN ('ALLOW','REVIEW','BLOCK')),
    CONSTRAINT chk_risk_assessment_version CHECK(version >= 0)
);
CREATE INDEX idx_risk_assessment_user_created ON risk_assessments(user_id, created_at DESC);
CREATE INDEX idx_risk_assessment_level_created ON risk_assessments(risk_level, created_at DESC);
CREATE INDEX idx_risk_assessment_account_created ON risk_assessments(account_id, created_at DESC);

CREATE TABLE risk_signals (
    id UUID PRIMARY KEY,
    assessment_id UUID NOT NULL,
    signal_type VARCHAR(50) NOT NULL,
    observed_value NUMERIC(19,4),
    triggered BOOLEAN NOT NULL,
    matched_rule_key VARCHAR(100),
    points_awarded INTEGER NOT NULL DEFAULT 0,
    details_json TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_risk_signal_assessment FOREIGN KEY(assessment_id) REFERENCES risk_assessments(id) ON DELETE CASCADE,
    CONSTRAINT chk_risk_signal_points CHECK(points_awarded BETWEEN 0 AND 100)
);
CREATE INDEX idx_risk_signal_assessment ON risk_signals(assessment_id, created_at);
CREATE INDEX idx_risk_signal_type_created ON risk_signals(signal_type, created_at DESC);

CREATE TABLE risk_cases (
    id UUID PRIMARY KEY,
    assessment_id UUID NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    assigned_to UUID,
    summary VARCHAR(500) NOT NULL,
    resolution_notes TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMPTZ,
    version BIGINT NOT NULL DEFAULT 0,
    CONSTRAINT uq_risk_case_assessment UNIQUE(assessment_id),
    CONSTRAINT fk_risk_case_assessment FOREIGN KEY(assessment_id) REFERENCES risk_assessments(id) ON DELETE RESTRICT,
    CONSTRAINT chk_risk_case_status CHECK(status IN ('OPEN','INVESTIGATING','ESCALATED','RESOLVED','CLOSED')),
    CONSTRAINT chk_risk_case_version CHECK(version >= 0)
);
CREATE INDEX idx_risk_case_status_created ON risk_cases(status, created_at DESC);
CREATE INDEX idx_risk_case_assignee ON risk_cases(assigned_to, status);

CREATE TABLE risk_case_notes (
    id UUID PRIMARY KEY,
    risk_case_id UUID NOT NULL,
    author_user_id UUID NOT NULL,
    note TEXT NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_risk_case_note_case FOREIGN KEY(risk_case_id) REFERENCES risk_cases(id) ON DELETE CASCADE,
    CONSTRAINT chk_risk_case_note_content CHECK(length(trim(note)) > 0)
);
CREATE INDEX idx_risk_case_note_case_created ON risk_case_notes(risk_case_id, created_at);

-- Conservative starter rules. Risk analysts can edit/disable these from the admin API.
INSERT INTO risk_rules(id,rule_key,name,description,signal_type,comparison_operator,threshold,weight,severity,decision,active)
VALUES
(gen_random_uuid(),'TXN_AMOUNT_HIGH','High transaction amount','Flags unusually high transaction amounts; value is in the same currency minor/major unit agreed by the producing service.','TRANSACTION_AMOUNT','GREATER_THAN',500000,35,'HIGH','REVIEW',TRUE),
(gen_random_uuid(),'LOGIN_FAILURE_BURST','Repeated failed login attempts','Flags a burst of failed login attempts for a customer or identity.','LOGIN_FAILURE','GREATER_THAN_OR_EQUAL',5,35,'HIGH','REVIEW',TRUE),
(gen_random_uuid(),'TXN_VELOCITY_HIGH','High transaction velocity','Flags multiple transactions in the velocity window supplied by the producer.','TRANSACTION_VELOCITY','GREATER_THAN_OR_EQUAL',5,40,'HIGH','REVIEW',TRUE),
(gen_random_uuid(),'IP_REPUTATION_HIGH','High-risk IP reputation','Flags IP reputation scores at or above 80 on a 0-100 scale.','IP_REPUTATION','GREATER_THAN_OR_EQUAL',80,50,'CRITICAL','BLOCK',TRUE),
(gen_random_uuid(),'NEW_DEVICE_DETECTED','New device detected','Requires review when the producer marks a device as new; EXISTS signals do not require a numeric value.','NEW_DEVICE','EXISTS',NULL,20,'MEDIUM','REVIEW',TRUE),
(gen_random_uuid(),'GEOLOCATION_CHANGE','Unusual geolocation change','Requires review when a location-change signal is present.','GEOLOCATION_CHANGE','EXISTS',NULL,25,'MEDIUM','REVIEW',TRUE),
(gen_random_uuid(),'NEW_BENEFICIARY','New beneficiary added','Requires review when a new beneficiary signal is present.','NEW_BENEFICIARY','EXISTS',NULL,20,'MEDIUM','REVIEW',TRUE);
