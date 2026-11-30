package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.controller;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseAssignmentRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseNoteRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseUpdateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.ApiResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskCaseNoteResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskCaseResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskCaseStatus;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.RiskCaseAssignmentService;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.RiskCaseManagementService;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.utils.TraceIdUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/risk/cases")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','RISK_ANALYST')")
@SecurityRequirement(name = "bearerAuth")
public class RiskCaseController {

    private final RiskCaseManagementService caseService;
    private final RiskCaseAssignmentService assignmentService;

    @GetMapping
    @Operation(summary = "Retrieve the risk investigation case queue.")
    public ResponseEntity<ApiResponse<PagedResponse<RiskCaseResponse>>> getCases(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) RiskCaseStatus status,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Risk cases retrieved.",
                        200,
                        caseService.getCases(page, size, status),
                        request.getRequestURI(), traceId(request)
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<RiskCaseResponse>> get(
            @PathVariable UUID id,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Risk case retrieved.",
                        200,
                        caseService.get(id),
                        request.getRequestURI(), traceId(request)
                )
        );
    }

    @PatchMapping("/{id}")
    public ResponseEntity<ApiResponse<RiskCaseResponse>> update(
            @PathVariable UUID id,
            @Valid @RequestBody RiskCaseUpdateRequest body,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Risk case updated.",
                        200,
                        caseService.update(id, body),
                        request.getRequestURI(),
                        traceId(request)
                )
        );
    }

    @PatchMapping("/{id}/assignment")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<RiskCaseResponse>> assign(
            @PathVariable UUID id,
            @Valid @RequestBody RiskCaseAssignmentRequest body,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Risk case assigned.",
                        200,
                        assignmentService.assign(id, body),
                        request.getRequestURI(),
                        traceId(request)
                )
        );
    }

    @PostMapping("/{id}/notes")
    public ResponseEntity<ApiResponse<RiskCaseNoteResponse>> addNote(
            @PathVariable UUID id,
            @Valid @RequestBody RiskCaseNoteRequest body,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        "Risk case note added.",
                        201,
                        caseService.addNote(id, body),
                        request.getRequestURI(),
                        traceId(request)
                )
        );
    }

    private String traceId(HttpServletRequest request) {

        String traceId = request.getHeader("X-Request-Id");

        return traceId == null || traceId.isBlank() ? TraceIdUtil.generate() : traceId;
    }
}
