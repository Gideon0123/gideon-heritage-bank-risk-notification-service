package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.utils;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.IdempotencyRecord;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.IdempotencyState;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.IdempotencyStatus;
import org.springframework.stereotype.Component;

import java.util.Optional;

@Component
public class IdempotencyStateResolver {

    public IdempotencyState resolve(
            Optional<IdempotencyRecord> record,
            String fingerprint
    ) {
        if (record.isEmpty()) {
            return IdempotencyState.NOT_FOUND;
        }

        IdempotencyRecord existing = record.get();
        if (existing.getFingerprint() == null
                || !existing.getFingerprint().equals(fingerprint)) {
            return IdempotencyState.FINGERPRINT_MISMATCH;
        }

        if (existing.getStatus() == IdempotencyStatus.PROCESSING) {
            return IdempotencyState.PROCESSING;
        }

        if (existing.getStatus() == IdempotencyStatus.COMPLETED) {
            return IdempotencyState.COMPLETED;
        }

        return IdempotencyState.NOT_FOUND;
    }
}