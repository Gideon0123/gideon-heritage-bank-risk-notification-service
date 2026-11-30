package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.AccessDeniedException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ConflictException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.DependencyUnavailableException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ResourceNotFoundException;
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
public class IdentityStaffDirectoryClient {

    private static final Set<String> ASSIGNABLE_STAFF_ROLES = Set.of(
            "ADMIN",
            "RISK_OFFICER"
    );

    private static final ParameterizedTypeReference<IdentityApiResponse<StaffProfileSummary>>
            PROFILE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {};

    private static final ParameterizedTypeReference<IdentityApiResponse<StaffLifecycleSummary>>
            LIFECYCLE_RESPONSE_TYPE = new ParameterizedTypeReference<>() {};

    @Value("${identity.service.base-url:http://localhost:8081}")
    private String identityServiceBaseUrl;

    @Value("${identity.service.connect-timeout:3s}")
    private Duration connectTimeout;

    @Value("${identity.service.read-timeout:5s}")
    private Duration readTimeout;

    /**
     * Verifies an assignee against Identity Service.
     * The operation fails closed: if Identity Service cannot verify the
     * assignee, the risk case must not be assigned.
     */
    public void requireActiveRiskStaff(UUID userId) {

        if (userId == null) {
            throw new IllegalArgumentException(
                    "Assignee user ID is required."
            );
        }

        JwtAuthenticationToken caller = requireAdminJwt();

        try {
            RestClient identityClient = buildIdentityClient();

            String authorization = "Bearer " + caller.getToken().getTokenValue();

            IdentityApiResponse<StaffProfileSummary> profileResponse =
                    identityClient.get()
                            .uri(
                                    "/api/v1/identity/admin/staff-profiles/user/{userId}",
                                    userId
                            )
                            .header(HttpHeaders.AUTHORIZATION, authorization)
                            .retrieve()
                            .body(PROFILE_RESPONSE_TYPE);

            IdentityApiResponse<StaffLifecycleSummary> lifecycleResponse =
                    identityClient.get()
                            .uri(
                                    "/api/v1/identity/admin/staff/{userId}/lifecycle/status",
                                    userId
                            )
                            .header(HttpHeaders.AUTHORIZATION, authorization)
                            .retrieve()
                            .body(LIFECYCLE_RESPONSE_TYPE);

            validateResponses(userId, profileResponse, lifecycleResponse);

        } catch (HttpClientErrorException.NotFound exception) {

            throw new ResourceNotFoundException(
                    "The specified assignee does not have a staff identity/profile in Identity Service."
            );

        } catch (
                HttpClientErrorException.Unauthorized | HttpClientErrorException.Forbidden exception
        ) {

            throw new DependencyUnavailableException(
                    "Identity Service rejected the staff verification request. " +
                            "Check the caller's permissions and token.",
                    exception
            );

        } catch (RestClientException exception) {

            throw new DependencyUnavailableException(
                    "Identity Service is unavailable. The risk case was not assigned because " +
                            "the assignee could not be verified.",
                    exception
            );
        }
    }

    private RestClient buildIdentityClient() {

        SimpleClientHttpRequestFactory requestFactory = new SimpleClientHttpRequestFactory();

        requestFactory.setConnectTimeout(connectTimeout);
        requestFactory.setReadTimeout(readTimeout);

        return RestClient.builder()
                .baseUrl(identityServiceBaseUrl)
                .requestFactory(requestFactory)
                .build();
    }

    private void validateResponses(
            UUID requestedUserId,
            IdentityApiResponse<StaffProfileSummary> profileResponse,
            IdentityApiResponse<StaffLifecycleSummary> lifecycleResponse
    ) {

        if (profileResponse == null
                || !profileResponse.success()
                || profileResponse.data() == null
                || lifecycleResponse == null
                || !lifecycleResponse.success()
                || lifecycleResponse.data() == null) {

            throw new DependencyUnavailableException(
                    "Identity Service returned incomplete staff verification data."
            );
        }

        StaffProfileSummary profile = profileResponse.data();
        StaffLifecycleSummary lifecycle = lifecycleResponse.data();

        if (!requestedUserId.equals(profile.userId())
                || !requestedUserId.equals(lifecycle.userId())) {

            throw new DependencyUnavailableException(
                    "Identity Service returned staff information for a different user."
            );
        }

        if (!"ACTIVE".equalsIgnoreCase(profile.employmentStatus())
                || !"ACTIVE".equalsIgnoreCase(lifecycle.employmentStatus())
                || !"ACTIVE".equalsIgnoreCase(lifecycle.identityStatus())
                || !lifecycle.enabled()
                || !lifecycle.emailVerified()
                || !lifecycle.accountNonLocked()
                || lifecycle.suspended()
                || lifecycle.identityClosed()) {

            throw new ConflictException(
                    "Only enabled, unlocked staff with ACTIVE identity and employment status " +
                            "can be assigned to risk cases."
            );
        }

        if (profile.staffRole() == null
                || !ASSIGNABLE_STAFF_ROLES.contains(
                profile.staffRole().toUpperCase(Locale.ROOT)
        )) {

            throw new ConflictException(
                    "The selected staff member does not hold an" +
                            " authorized risk-case assignment role."
            );
        }
    }

    private JwtAuthenticationToken requireAdminJwt() {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();

        if (!(authentication instanceof JwtAuthenticationToken jwtAuthentication)
                || !jwtAuthentication.isAuthenticated()) {

            throw new AccessDeniedException(
                    "An authenticated administrator token is required."
            );
        }

        boolean isAdmin = jwtAuthentication.getAuthorities()
                .stream()
                .anyMatch(authority ->
                        "ROLE_ADMIN".equals(authority.getAuthority())
                );

        if (!isAdmin) {
            throw new AccessDeniedException(
                    "Only an administrator can assign a risk case."
            );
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
