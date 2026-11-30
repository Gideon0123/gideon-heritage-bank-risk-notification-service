package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.controller;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.*;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.RiskOutboxMonitoringService;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.utils.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/risk/admin/operations/outbox")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class RiskOutboxAdminController{

    private final RiskOutboxMonitoringService service;

    @GetMapping public ResponseEntity<ApiResponse<RiskOutboxMonitoringResponse>> snapshot(
            HttpServletRequest request
    ){
        String id = request.getHeader("X-Request-Id");
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Risk decision outbox monitoring snapshot retrieved.",
                        200,
                        service.snapshot(),
                        request.getRequestURI(),
                        id == null || id.isBlank() ? TraceIdUtil.generate() : id
                )
        );
    }
}
