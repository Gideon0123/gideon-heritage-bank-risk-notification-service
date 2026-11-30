package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseAssignmentRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseNoteRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseUpdateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskCaseNoteResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskCaseResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCase;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.RiskCaseNote;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskCaseStatus;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ResourceNotFoundException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskCaseNoteRepository;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.RiskCaseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class RiskCaseManagementService {

    private final RiskCaseRepository caseRepository;
    private final RiskCaseNoteRepository noteRepository;
    private final CurrentUserService currentUserService;

    @Cacheable(
            cacheNames = CacheNames.RISK_CASES,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys)" +
                    ".page('risk-cases', #page, #size, #status)"
    )
    public PagedResponse<RiskCaseResponse> getCases(
            int page,
            int size,
            RiskCaseStatus status
    ) {
        validatePage(page, size);

        Pageable pageable = PageRequest.of(
                page - 1,
                size,
                Sort.by(Sort.Direction.DESC, "createdAt")
        );

        Page<RiskCase> result = status == null
                ? caseRepository.findAllByOrderByCreatedAtDesc(pageable)
                : caseRepository.findAllByStatusOrderByCreatedAtDesc(status, pageable);

        return PagedResponse.from(result.map(this::toResponse));
    }

    @Cacheable(
            cacheNames = CacheNames.RISK_CASES,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys).resource('risk-cases', #id)"
    )
    public RiskCaseResponse get(UUID id) {
        return toResponse(find(id));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_CASES, allEntries = true)
    public RiskCaseResponse update(UUID id, RiskCaseUpdateRequest request) {
        RiskCase riskCase = find(id);
        riskCase.updateStatus(request.status(), request.notes());
        return toResponse(riskCase);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_CASES, allEntries = true)
    public RiskCaseResponse assignValidated(
            UUID id,
            RiskCaseAssignmentRequest request
    ) {
        RiskCase riskCase = find(id);
        riskCase.assign(request.assignedTo());
        return toResponse(riskCase);
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.RISK_CASES, allEntries = true)
    public RiskCaseNoteResponse addNote(UUID id, RiskCaseNoteRequest request) {
        RiskCase riskCase = find(id);
        RiskCaseNote note = RiskCaseNote.create(
                riskCase,
                currentUserService.getCurrentUser().getId(),
                request.note()
        );
        return RiskCaseNoteResponse.from(noteRepository.saveAndFlush(note));
    }

    private RiskCaseResponse toResponse(RiskCase riskCase) {
        var notes = noteRepository.findAllByRiskCaseIdOrderByCreatedAtAsc(riskCase.getId())
                .stream()
                .map(RiskCaseNoteResponse::from)
                .toList();
        return RiskCaseResponse.from(riskCase, notes);
    }

    private RiskCase find(UUID id) {
        return caseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Risk case was not found."));
    }

    private void validatePage(int page, int size) {
        if (page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException("Page must be >= 1 and size must be between 1 and 100.");
        }
    }
}
