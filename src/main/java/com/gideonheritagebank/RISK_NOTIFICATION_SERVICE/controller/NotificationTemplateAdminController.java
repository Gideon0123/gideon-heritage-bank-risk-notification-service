package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.controller;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.NotificationTemplateCreateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.ApiResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationTemplateResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.NotificationTemplateManagementService;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.utils.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/notifications/admin/templates")
@RequiredArgsConstructor
@PreAuthorize("hasAnyRole('ADMIN','SUPER_ADMIN')")
public class NotificationTemplateAdminController {

    private final NotificationTemplateManagementService service;

    @GetMapping
    public ResponseEntity<ApiResponse<PagedResponse<NotificationTemplateResponse>>> getAll(
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "20") int size,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Notification templates retrieved.",
                        200,
                        service.getAll(page, size),
                        request.getRequestURI(),
                        trace(request)
                )
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> get(
            @PathVariable UUID id,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Notification template retrieved.",
                        200, service.get(id),
                        request.getRequestURI(),
                        trace(request)
                )
        );
    }

    @PostMapping
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> create(
            @Valid @RequestBody NotificationTemplateCreateRequest body,
            HttpServletRequest request
    ) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                ApiResponse.success(
                        "New notification template version created.",
                        201,
                        service.createVersion(body),
                        request.getRequestURI(),
                        trace(request)
                )
        );
    }

    @PatchMapping("/{id}/activate")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> activate(
            @PathVariable UUID id,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Notification template activated.",
                        200,
                        service.activate(id),
                        request.getRequestURI(),
                        trace(request)
                )
        );
    }

    @PatchMapping("/{id}/deactivate")
    public ResponseEntity<ApiResponse<NotificationTemplateResponse>> deactivate(
            @PathVariable UUID id,
            HttpServletRequest request
    ) {
        return ResponseEntity.ok(
                ApiResponse.success(
                        "Notification template deactivated.",
                        200,
                        service.deactivate(id),
                        request.getRequestURI(),
                        trace(request)
                )
        );
    }


    private String trace(HttpServletRequest request) {
        String traceId = request.getHeader("X-Request-Id");
        return traceId == null || traceId.isBlank() ? TraceIdUtil.generate() : traceId;
    }
}
