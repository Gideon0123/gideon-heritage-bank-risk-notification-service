package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.AccessDeniedException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ConflictException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.DependencyUnavailableException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.HttpHeaders;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;

import java.time.Duration;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Component
@RequiredArgsConstructor
public class IdentityStaffDirectoryClient {

    private static final Set<String> ASSIGNABLE_STAFF_ROLES = Set.of(
            "ADMIN",
            "RISK_OFFICER"
    );

    private static final ParameterizedTypeReference<IdentityApiResponse
            <StaffProfileSummary>> PROFILE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {};

    private static final ParameterizedTypeReference<IdentityApiResponse<StaffLifecycleSummary>>
            LIFECYCLE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {};

    private final RestClient.Builder restClientBuilder;

    @Value("${identity.service.base-url:http://localhost:8081}")
    private String identityServiceBaseUrl;

    @Value("${identity.service.connect-timeout:3s}")
    private Duration connectTimeout;

    @Value("${identity.service.read-timeout:5s}")
    private Duration readTimeout;

    /**
     * Verifies the assignee against Identity Service before a case assignment.
     * This method deliberately fails closed: if Identity Service cannot verify
     * the staff member, no assignment is allowed.
     */
    public void requireActiveRiskStaff(UUID userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "Assignee user ID is required."
            );
        }

        JwtAuthenticationToken caller = requireAdminJwt();

        IdentityApiResponse<StaffProfileSummary> profileResponse;
        IdentityApiResponse<StaffLifecycleSummary> lifecycleResponse;

        try {
            SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();

            requestFactory.setConnectTimeout(connectTimeout);
            requestFactory.setReadTimeout(readTimeout);

            RestClient identityClient = restClientBuilder
                    .baseUrl(identityServiceBaseUrl)
                    .requestFactory(requestFactory)
                    .build();

            String authorization = "Bearer " + caller.getToken().getTokenValue();

            profileResponse = identityClient.get()
                    .uri(
                            "/api/v1/identity/admin/staff-profiles/user/{userId}",
                            userId
                    )
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(PROFILE_RESPONSE_TYPE);

            lifecycleResponse = identityClient.get()
                    .uri(
                            "/api/v1/identity/admin/staff/{userId}/lifecycle/status",
                            userId
                    )
                    .header(HttpHeaders.AUTHORIZATION, authorization)
                    .retrieve()
                    .body(LIFECYCLE_RESPONSE_TYPE);

        } catch (HttpClientErrorException.NotFound exception) {
            throw new ResourceNotFoundException(
                    "The specified assignee does not have a staff identity/profile in Identity Service."
            );

        } catch (
                HttpClientErrorException.Unauthorized
                | HttpClientErrorException.Forbidden exception
        ) {
            throw new DependencyUnavailableException(
                    "Identity Service rejected the staff verification request. " +
                            "Ensure the caller has ADMIN access and the access token is valid.",
                    exception
            );

        } catch (RestClientException exception) {
            throw new DependencyUnavailableException(
                    "Identity Service is unavailable. The risk case was not assigned" +
                            " because the assignee could not be verified.",
                    exception
            );
        }

        if (profileResponse == null
                || !profileResponse.success()
                || profileResponse.data() == null
                || lifecycleResponse == null
                || !lifecycleResponse.success()
                || lifecycleResponse.data() == null) {

            throw new DependencyUnavailableException(
                    "Identity Service returned an incomplete staff verification response." +
                            " The risk case was not assigned."
            );
        }

        StaffProfileSummary profile = profileResponse.data();
        StaffLifecycleSummary lifecycle = lifecycleResponse.data();

        if (!userId.equals(profile.userId())
                || !userId.equals(lifecycle.userId())) {

            throw new DependencyUnavailableException(
                    "Identity Service returned staff data that does not match the requested user ID."
            );
        }

        // Employment and identity must both be active.
        // The account must be enabled, verified and unlocked.
        // Suspended and closed identities cannot receive assignments.
        if (!"ACTIVE".equalsIgnoreCase(profile.employmentStatus())
                || !"ACTIVE".equalsIgnoreCase(lifecycle.employmentStatus())
                || !"ACTIVE".equalsIgnoreCase(lifecycle.identityStatus())
                || !lifecycle.enabled()
                || !lifecycle.emailVerified()
                || !lifecycle.accountNonLocked()
                || lifecycle.suspended()
                || lifecycle.identityClosed()) {

            throw new ConflictException(
                    "Only enabled, unlocked staff with ACTIVE identity " +
                            "and employment status can be assigned to risk cases."
            );
        }

        if (profile.staffRole() == null || !ASSIGNABLE_STAFF_ROLES.contains(
                profile.staffRole().toUpperCase(Locale.ROOT)
        )) {

            throw new ConflictException(
                    "The selected staff member does not hold an authorized risk-case assignment role." +
                            " ADMIN or RISK_OFFICER is required."
            );
        }
    }

    private JwtAuthenticationToken requireAdminJwt() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)
                || !jwtAuthentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "An authenticated administrator token is required to verify a risk-case assignee."
            );
        }

        boolean isAdmin = jwtAuthentication.getAuthorities().stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority())
                );

        if (!isAdmin) {

            throw new AccessDeniedException("Only an administrator can assign a risk case.");
        }

        return jwtAuthentication;
    }

    public record IdentityApiResponse<T>(
            boolean success,
            int status,
            String message,
            T data
    ) {}

    public record StaffProfileSummary(
            UUID userId,
            String staffRole,
            String employmentStatus
    ) {}

    public record StaffLifecycleSummary(
            UUID userId,
            String identityStatus,
            String employmentStatus,
            boolean enabled,
            boolean emailVerified,
            boolean accountNonLocked,
            boolean suspended,
            boolean identityClosed
    ) {}
}
