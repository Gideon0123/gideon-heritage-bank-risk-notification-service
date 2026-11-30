package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.ApiResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.utils.TraceIdUtil;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.ConstraintViolationException;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.Map;
import java.util.TreeMap;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ApiResponse<Void>> handleValidation(
            MethodArgumentNotValidException exception,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new TreeMap<>();

        exception.getBindingResult()
                .getFieldErrors()
                .forEach(error ->
                        errors.putIfAbsent(
                                error.getField(),
                                error.getDefaultMessage() != null
                                        ? error.getDefaultMessage() : "Invalid value"
                        )
                );

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                errors,
                request
        );
    }

    @ExceptionHandler(ConstraintViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleConstraintViolation(
            ConstraintViolationException exception,
            HttpServletRequest request
    ) {
        Map<String, String> errors = new TreeMap<>();

        exception.getConstraintViolations()
                .forEach(violation -> errors.putIfAbsent(
                                violation.getPropertyPath().toString(),
                                violation.getMessage()
                        )
                );

        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Request validation failed",
                errors,
                request
        );
    }

    @ExceptionHandler(DependencyUnavailableException.class)
    public ResponseEntity<ApiResponse<Void>> handleDependencyUnavailable(
            DependencyUnavailableException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.SERVICE_UNAVAILABLE,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalArgument(
            IllegalArgumentException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Invalid argument: " + exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(UnauthorizedException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnauthorized(
            UnauthorizedException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.UNAUTHORIZED,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<Void>> handleAccessDenied(
            AccessDeniedException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.FORBIDDEN,
                "Access denied: " + exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(BadRequest.class)
    public ResponseEntity<ApiResponse<Void>> handleBadRequest(
            BadRequest exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(IllegalStateException.class)
    public ResponseEntity<ApiResponse<Void>> handleIllegalState(
            IllegalStateException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(ConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleConflict(
            ConflictException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(NotificationOutboxPublishException.class)
    public ResponseEntity<ApiResponse<Void>> handleNotificationOutboxPublish(
            NotificationOutboxPublishException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                Map.of(),
                request
        );
    }


    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ApiResponse<Void>> handleUnreadableMessage(
            HttpMessageNotReadableException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Request body is missing, malformed, or contains an invalid value",
                Map.of(),
                request
        );
    }

    @ExceptionHandler(IdempotencyProcessingException.class)
    public ResponseEntity<ApiResponse<Void>> handleIdempotencyProcessing(
            IdempotencyProcessingException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                "Idempotency processing error: " + exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(MissingIdempotencyKeyException.class)
    public ResponseEntity<ApiResponse<Void>> handleMissingIdempotencyKey(
            MissingIdempotencyKeyException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.NOT_FOUND,
                "Missing idempotency key: " + exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(IdempotencyConflictException.class)
    public ResponseEntity<ApiResponse<Void>> handleIdempotencyConflict(
            IdempotencyConflictException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "Idempotency conflict: " + exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<Void>> handleResourceNotFound(
            ResourceNotFoundException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.NOT_FOUND,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<Void>> handleDataIntegrityViolation(
            DataIntegrityViolationException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.CONFLICT,
                "The request conflicts with existing data",
                Map.of(),
                request
        );
    }


    @ExceptionHandler(InvalidIdentityEventException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidIdentity(
            InvalidIdentityEventException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.FORBIDDEN,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    @ExceptionHandler(InvalidEmailDeliveryMessageException.class)
    public ResponseEntity<ApiResponse<Void>> handleInvalidEmailDeliveryMessage(
            InvalidEmailDeliveryMessageException exception,
            HttpServletRequest request
    ) {
        return errorResponse(
                HttpStatus.BAD_REQUEST,
                exception.getMessage(),
                Map.of(),
                request
        );
    }

    private ResponseEntity<ApiResponse<Void>> errorResponse(
            HttpStatus status,
            String message,
            Map<String, String> errors,
            HttpServletRequest request
    ) {
        String traceId = request.getHeader("X-Request-Id");

        if (traceId == null || traceId.isBlank()) {
            traceId = TraceIdUtil.generate();
        }

        ApiResponse<Void> body = ApiResponse.failure(
                message,
                status.value(),
                errors,
                request.getRequestURI(),
                traceId
        );

        return ResponseEntity.status(status).body(body);
    }
}