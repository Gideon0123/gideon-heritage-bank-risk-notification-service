package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskAssessmentRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskSignalInput;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskAssessmentResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskSignalResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskAssessment;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCase;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskDecisionOutbox;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskRule;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskSignal;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskDecision;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskLevel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskRuleOperator;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ResourceNotFoundException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.messaging.contract.RiskDecisionEvent;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskAssessmentRepository;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskCaseRepository;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskDecisionOutboxRepository;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskRuleRepository;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskSignalRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiskAssessmentService {

    private final RiskAssessmentRepository assessmentRepository;
    private final RiskRuleRepository ruleRepository;
    private final RiskSignalRepository signalRepository;
    private final RiskCaseRepository caseRepository;
    private final RiskDecisionOutboxRepository outboxRepository;
    private final ObjectMapper objectMapper;

    @Value("${risk.outbox.exchange:bank.risk-decisions.exchange}")
    private String outboxExchange;

    @Value("${risk.outbox.routing-key:risk.assessment.completed}")
    private String outboxRoutingKey;

    @Value("${risk.outbox.max-attempts:8}")
    private int outboxMaxAttempts;

    @Transactional
    @CacheEvict(cacheNames = {CacheNames.RISK_ASSESSMENTS, CacheNames.RISK_CASES}, allEntries = true)
    public RiskAssessmentResponse assess(RiskAssessmentRequest request) {
        var existing = assessmentRepository.findBySourceServiceAndSourceEventId(
                request.sourceService(),
                request.sourceEventId()
        );

        if (existing.isPresent()) {
            return toResponse(existing.get());
        }

        List<RiskRule> activeRules = ruleRepository.findAllByActiveTrueOrderByWeightDesc();
        int score = 0;
        RiskDecision decision = RiskDecision.ALLOW;
        RiskLevel highestSeverity = RiskLevel.LOW;
        List<String> triggeredRuleKeys = new ArrayList<>();

        for (RiskSignalInput input : request.signals()) {
            RiskRule matchingRule = findMatchingRule(activeRules, input);
            if (matchingRule == null) {
                continue;
            }

            score = Math.min(100, score + matchingRule.getWeight());

            if (levelRank(matchingRule.getSeverity()) > levelRank(highestSeverity)) {
                highestSeverity = matchingRule.getSeverity();
            }

            if (decisionRank(matchingRule.getDecision()) > decisionRank(decision)) {
                decision = matchingRule.getDecision();
            }

            triggeredRuleKeys.add(matchingRule.getRuleKey());
        }

        RiskLevel scoreLevel = levelForScore(score);
        if (levelRank(scoreLevel) > levelRank(highestSeverity)) {
            highestSeverity = scoreLevel;
        }

        if (highestSeverity == RiskLevel.CRITICAL) {
            decision = RiskDecision.BLOCK;
        } else if ((highestSeverity == RiskLevel.HIGH || highestSeverity == RiskLevel.MEDIUM)
                && decision == RiskDecision.ALLOW) {
            decision = RiskDecision.REVIEW;
        }

        String rationale = triggeredRuleKeys.isEmpty()
                ? "No active risk rule was triggered."
                : "Triggered rules: " + String.join(", ", triggeredRuleKeys);

        RiskAssessment assessment = RiskAssessment.create(
                request.userId(),
                request.accountId(),
                request.subjectId(),
                request.sourceService(),
                request.sourceEventId(),
                request.transactionReference(),
                score,
                highestSeverity,
                decision,
                rationale
        );
        assessment = assessmentRepository.saveAndFlush(assessment);

        List<RiskSignal> persistedSignals = new ArrayList<>();
        for (RiskSignalInput input : request.signals()) {
            RiskRule matchingRule = findMatchingRule(activeRules, input);
            persistedSignals.add(RiskSignal.create(
                    assessment,
                    input.type(),
                    input.value(),
                    matchingRule != null,
                    matchingRule == null ? null : matchingRule.getRuleKey(),
                    matchingRule == null ? 0 : matchingRule.getWeight(),
                    input.detailsJson()
            ));
        }
        signalRepository.saveAllAndFlush(persistedSignals);

        UUID caseId = null;
        if (highestSeverity == RiskLevel.HIGH
                || highestSeverity == RiskLevel.CRITICAL
                || decision != RiskDecision.ALLOW) {
            RiskCase riskCase = caseRepository.save(RiskCase.open(assessment, rationale));
            caseId = riskCase.getId();
        }

        RiskAssessmentResponse response = RiskAssessmentResponse.from(
                assessment,
                persistedSignals.stream().map(RiskSignalResponse::from).toList(),
                caseId
        );

        createDecisionOutboxEvent(response, assessment.getId());
        return response;
    }

    @Cacheable(
            cacheNames = CacheNames.RISK_ASSESSMENTS,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys)" +
                    ".page('risk-assessments', #page, #size, #level)"
    )
    public PagedResponse<RiskAssessmentResponse> getAssessments(
            int page,
            int size,
            RiskLevel level
    ) {
        validatePage(page, size);

        Pageable pageable = PageRequest.of(
                page - 1,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<RiskAssessment> results = level == null
                ? assessmentRepository.findAllByOrderByCreatedAtDesc(pageable)
                : assessmentRepository.findAllByRiskLevelOrderByCreatedAtDesc(level, pageable);

        return PagedResponse.from(results.map(this::toResponse));
    }

    @Cacheable(
            cacheNames = CacheNames.RISK_ASSESSMENTS,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys)." +
                    "resource('risk-assessments', #id)"
    )
    public RiskAssessmentResponse getAssessment(UUID id) {
        RiskAssessment assessment = assessmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Risk assessment was not found."));
        return toResponse(assessment);
    }

    private RiskAssessmentResponse toResponse(RiskAssessment assessment) {
        List<RiskSignalResponse> signals = signalRepository
                .findAllByAssessmentIdOrderByCreatedAtAsc(assessment.getId())
                .stream()
                .map(RiskSignalResponse::from)
                .toList();

        UUID caseId = caseRepository.findByAssessmentId(assessment.getId())
                .map(RiskCase::getId)
                .orElse(null);

        return RiskAssessmentResponse.from(assessment, signals, caseId);
    }

    private RiskRule findMatchingRule(List<RiskRule> rules, RiskSignalInput input) {
        return rules.stream()
                .filter(rule -> rule.getSignalType() == input.type())
                .filter(rule -> matches(rule, input.value()))
                .findFirst()
                .orElse(null);
    }

    private boolean matches(RiskRule rule, BigDecimal value) {
        if (rule.getOperator() == RiskRuleOperator.EXISTS) {
            return true;
        }

        if (value == null || rule.getThreshold() == null) {
            return false;
        }

        int comparison = value.compareTo(rule.getThreshold());
        return switch (rule.getOperator()) {
            case GREATER_THAN -> comparison > 0;
            case GREATER_THAN_OR_EQUAL -> comparison >= 0;
            case LESS_THAN -> comparison < 0;
            case LESS_THAN_OR_EQUAL -> comparison <= 0;
            case EQUAL -> comparison == 0;
            case EXISTS -> true;
        };
    }

    private RiskLevel levelForScore(int score) {
        if (score >= 75) return RiskLevel.CRITICAL;
        if (score >= 50) return RiskLevel.HIGH;
        if (score >= 25) return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    private int levelRank(RiskLevel level) {
        return switch (level) {
            case LOW -> 0;
            case MEDIUM -> 1;
            case HIGH -> 2;
            case CRITICAL -> 3;
        };
    }

    private int decisionRank(RiskDecision decision) {
        return switch (decision) {
            case ALLOW -> 0;
            case REVIEW -> 1;
            case BLOCK -> 2;
        };
    }

    private void validatePage(int page, int size) {
        if (page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be >= 1 and size must be between 1 and 100.");
        }
    }

    private void createDecisionOutboxEvent(RiskAssessmentResponse response, UUID assessmentId) {
        RiskDecisionEvent event = RiskDecisionEvent.create(response);
        try {
            String payload = objectMapper.writeValueAsString(event);
            outboxRepository.save(RiskDecisionOutbox.create(
                    event.eventId(),
                    assessmentId,
                    outboxExchange,
                    outboxRoutingKey,
                    payload,
                    outboxMaxAttempts
            ));
        } catch (JsonProcessingException exception) {
            throw new IllegalStateException("Unable to serialize the risk decision event.", exception);
        }
    }
}
