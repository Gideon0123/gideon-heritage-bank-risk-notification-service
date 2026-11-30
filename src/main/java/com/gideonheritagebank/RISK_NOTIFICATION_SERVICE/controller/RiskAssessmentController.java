package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.controller;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskAssessmentRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.ApiResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskAssessmentResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.RiskLevel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.RiskAssessmentService;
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
@RequestMapping("/api/v1/risk/assessments")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','RISK_ANALYST')")
@SecurityRequirement(name = "bearerAuth")
public class RiskAssessmentController {

    private final RiskAssessmentService assessmentService;

    @PostMapping
    @Operation(summary = "Assess risk signals and persist a risk decision.")
    public ResponseEntity<ApiResponse<RiskAssessmentResponse>> assess(
            @Valid @RequestBody RiskAssessmentRequest request,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(
                "Risk assessment completed.",
                201,
                assessmentService.assess(request),
                httpRequest.getRequestURI(),
                traceId(httpRequest)
        ));
    }

    @GetMapping
    @Operation(summary = "Retrieve paginated risk assessment history.")
    public ResponseEntity<ApiResponse<PagedResponse<RiskAssessmentResponse>>> getAssessments(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(required = false) RiskLevel level,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Risk assessments retrieved.",
                200,
                assessmentService.getAssessments(page, size, level),
                httpRequest.getRequestURI(),
                traceId(httpRequest)
        ));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Retrieve one risk assessment and its signals.")
    public ResponseEntity<ApiResponse<RiskAssessmentResponse>> getAssessment(
            @PathVariable UUID id,
            HttpServletRequest httpRequest
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Risk assessment retrieved.",
                200,
                assessmentService.getAssessment(id),
                httpRequest.getRequestURI(),
                traceId(httpRequest)
        ));
    }

    private String traceId(HttpServletRequest request) {
        String traceId = request.getHeader("X-Request-Id");
        return traceId == null || traceId.isBlank() ? TraceIdUtil.generate() : traceId;
    }
}
