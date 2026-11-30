package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskRuleCreateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskRuleUpdateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskRuleResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskRule;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ConflictException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ResourceNotFoundException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskRuleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiskRuleManagementService {

    private final RiskRuleRepository repository;

    @Cacheable(
            cacheNames = CacheNames.RISK_RULES,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys)." +
                    "page('risk-rules', #page, #size, 'all')"
    )
    public PagedResponse<RiskRuleResponse> getAll(int page, int size) {

        validatePage(page, size);

        return PagedResponse.from(
                repository.findAllByOrderByCreatedAtDescIdDesc(
                                PageRequest.of(page - 1, size)
                        )
                        .map(RiskRuleResponse::from)
        );
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_RULES, allEntries = true)
    public RiskRuleResponse create(RiskRuleCreateRequest request) {
        if (repository.findByRuleKey(request.ruleKey()).isPresent()) {
            throw new ConflictException(
                    "A risk rule with this key already exists."
            );
        }

        RiskRule rule = RiskRule.create(
                request.ruleKey(),
                request.name(),
                request.description(),
                request.signalType(),
                request.operator(),
                request.threshold(),
                request.weight(),
                request.severity(),
                request.decision()
        );

        return RiskRuleResponse.from(repository.save(rule));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_RULES, allEntries = true)
    public RiskRuleResponse update(UUID id, RiskRuleUpdateRequest request) {
        RiskRule rule = find(id);

        rule.update(
                request.name(),
                request.description(),
                request.operator(),
                request.threshold(),
                request.weight(),
                request.severity(),
                request.decision()
        );

        return RiskRuleResponse.from(rule);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_RULES, allEntries = true)
    public RiskRuleResponse activate(UUID id) {
        RiskRule rule = find(id);
        rule.activate();
        return RiskRuleResponse.from(rule);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_RULES, allEntries = true)
    public RiskRuleResponse deactivate(UUID id) {
        RiskRule rule = find(id);
        rule.deactivate();
        return RiskRuleResponse.from(rule);
    }

    private void validatePage(int page, int size) {
        if (page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be at least 1 and size must be between 1 and 100."
            );
        }
    }

    private RiskRule find(UUID id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Risk rule was not found."
                ));
    }
}