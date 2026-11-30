package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.controller;

import io.swagger.v3.oas.annotations.Operation;

import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.*;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service.NotificationOutboxMonitoringService;import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.utils.TraceIdUtil;import jakarta.servlet.http.HttpServletRequest;import lombok.RequiredArgsConstructor;import org.springframework.http.ResponseEntity;import org.springframework.security.access.prepost.PreAuthorize;import org.springframework.web.bind.annotation.*;

@Tag(
        name = "Notification Outbox Operations",
        description = "Inspect notification outbox processing and delivery operations."
)
@RestController
@SecurityRequirement(name = "bearerAuth")
@RequestMapping("/api/v1/notifications/admin/operations/outbox")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class NotificationOutboxAdminController{

    private final NotificationOutboxMonitoringService service;

    @Operation(summary = "Retrieve an operational notification outbox monitoring snapshot.")
    @ApiResponses(value = {
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "200",
                    description = "Operation completed successfully."
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "400",
                    description = "The request is invalid or failed validation.",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "401",
                    description = "Authentication is required or the supplied access token is invalid.",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "403",
                    description = "The authenticated identity is not permitted to perform this operation.",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "404",
                    description = "The requested resource was not found.",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "409",
                    description = "The request conflicts with the current or existing resource state.",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "410",
                    description = "The requested workflow or resource token has expired.",
                    content = @io.swagger.v3.oas.annotations.media.Content(
                            schema = @io.swagger.v3.oas.annotations.media.Schema(implementation = ApiResponse.class)
                    )
            ),
            @io.swagger.v3.oas.annotations.responses.ApiResponse(
                    responseCode = "500",
                    description = "An unexpected server error occurred."
            )
    })
    @GetMapping
    public ResponseEntity<ApiResponse<NotificationOutboxMonitoringSnapshot>> snapshot(
            HttpServletRequest r
    ){String id=r.getHeader("X-Request-Id");

        return ResponseEntity.ok(

                ApiResponse.success(
                        "Notification outbox monitoring snapshot retrieved.",
                        200,service.getSnapshot(),
                        r.getRequestURI(),
                        id == null || id.isBlank() ? TraceIdUtil.generate() : id));
    }
}
