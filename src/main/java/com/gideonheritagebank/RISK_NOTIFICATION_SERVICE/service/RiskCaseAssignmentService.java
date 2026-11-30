package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.RiskCaseAssignmentRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.RiskCaseResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.UUID;

/**
 * Coordinates the remote Identity verification before opening the local
 * database transaction that changes the risk case assignment.
 */
@Service
@RequiredArgsConstructor
public class RiskCaseAssignmentService {

    private final IdentityStaffDirectoryClient identityStaffDirectoryClient;
    private final RiskCaseManagementService riskCaseManagementService;

    public RiskCaseResponse assign(
            UUID riskCaseId,
            RiskCaseAssignmentRequest request
    ) {
        identityStaffDirectoryClient.requireActiveRiskStaff(request.assignedTo());

        return riskCaseManagementService.assignValidated(
                riskCaseId,
                request
        );
    }
}