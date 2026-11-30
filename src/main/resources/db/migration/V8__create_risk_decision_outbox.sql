-- Reliable publication of completed risk decisions to other banking services.
CREATE TABLE risk_decision_outbox (
 id UUID PRIMARY KEY, event_id UUID NOT NULL, assessment_id UUID NOT NULL,
 exchange_name VARCHAR(200) NOT NULL, routing_key VARCHAR(200) NOT NULL, payload TEXT NOT NULL,
 status VARCHAR(30) NOT NULL DEFAULT 'PENDING', attempt_count INTEGER NOT NULL DEFAULT 0,
 max_attempts INTEGER NOT NULL DEFAULT 8, available_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
 locked_until TIMESTAMPTZ, locked_by VARCHAR(150), published_at TIMESTAMPTZ, last_error TEXT,
 created_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, updated_at TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP, version BIGINT NOT NULL DEFAULT 0,
 CONSTRAINT uq_risk_decision_outbox_event UNIQUE(event_id),
 CONSTRAINT fk_risk_decision_outbox_assessment FOREIGN KEY(assessment_id) REFERENCES risk_assessments(id) ON DELETE RESTRICT,
 CONSTRAINT chk_risk_decision_outbox_status CHECK(status IN ('PENDING','PROCESSING','RETRY_SCHEDULED','PUBLISHED','DEAD_LETTERED')),
 CONSTRAINT chk_risk_decision_outbox_attempts CHECK(attempt_count>=0 AND max_attempts>=1 AND attempt_count<=max_attempts),
 CONSTRAINT chk_risk_decision_outbox_lease CHECK((status='PROCESSING' AND locked_until IS NOT NULL AND locked_by IS NOT NULL) OR (status<>'PROCESSING' AND locked_until IS NULL AND locked_by IS NULL)),
 CONSTRAINT chk_risk_decision_outbox_version CHECK(version>=0)
);
CREATE INDEX idx_risk_decision_outbox_available ON risk_decision_outbox(status,available_at,created_at);
CREATE INDEX idx_risk_decision_outbox_expired_lease ON risk_decision_outbox(locked_until) WHERE status='PROCESSING';
