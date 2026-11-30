package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.config;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.enums.SecuritySchemeType;
import io.swagger.v3.oas.annotations.info.Info;
import io.swagger.v3.oas.annotations.security.SecurityScheme;
import org.springframework.context.annotation.Configuration;

@Configuration
@OpenAPIDefinition(
        info = @Info(
                title = "Gideon Heritage Bank - Risk Notification Service API",
                version = "1.0.0",
                description = """
                        REST API documentation for the Gideon Heritage Bank Risk Notification Service.

                        This service manages durable notifications, user notification preferences,
                        delivery history, versioned notification templates, configurable risk rules,
                        risk assessments, risk investigation cases and risk decision publication.

                        Authentication is performed using Identity Service JWT access tokens.
                        Protected endpoints require a valid Bearer token. Administrative operations
                        require the documented administrative roles.

                        State-changing REST operations require an Idempotency-Key request header.
                        Reuse the same key only when retrying the same logical request.
                        """
        )
)
@SecurityScheme(
        name = "bearerAuth",
        type = SecuritySchemeType.HTTP,
        scheme = "bearer",
        bearerFormat = "JWT",
        description = "Enter a valid Identity Service JWT access token."
)
public class OpenApiConfig {
}
