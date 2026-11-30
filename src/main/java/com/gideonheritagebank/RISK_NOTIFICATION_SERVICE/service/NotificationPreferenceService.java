package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.NotificationPreferenceUpdateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationPreferenceResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.CurrentUser;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationPreference;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationCategory;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationPreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationPreferenceService {

    private final NotificationPreferenceRepository repository;
    private final CurrentUserService currentUserService;

    public List<NotificationPreferenceResponse> getMine() {
        CurrentUser user = currentUserService.getCurrentUser();

        return repository.findAllByUserId(user.getId())
                .stream()
                .map(NotificationPreferenceResponse::from)
                .toList();
    }

    @Transactional
    public NotificationPreferenceResponse upsert(
            NotificationCategory category,
            NotificationChannel channel,
            NotificationPreferenceUpdateRequest request
    ) {
        validateChannel(channel, request.enabled());

        CurrentUser user = currentUserService.getCurrentUser();

        NotificationPreference preference = repository
                .findByUserIdAndCategoryAndChannel(user.getId(), category, channel)
                .orElseGet(() -> NotificationPreference.create(user.getId(), category, channel));

        preference.updateEnabled(request.enabled());

        preference.updateQuietHours(
                request.quietHoursEnabled(),
                request.quietHoursStart(),
                request.quietHoursEnd(),
                request.timeZone()
        );

        return NotificationPreferenceResponse.from(repository.save(preference));
    }

    @Transactional
    public List<NotificationPreferenceResponse> initializeDefaults() {
        CurrentUser user = currentUserService.getCurrentUser();

        for (NotificationCategory category : NotificationCategory.values()) {
            for (NotificationChannel channel : List.of(
                    NotificationChannel.EMAIL,
                    NotificationChannel.IN_APP,
                    NotificationChannel.PUSH
            )) {
                var existing = repository.findByUserIdAndCategoryAndChannel(
                        user.getId(), category, channel
                );

                if (existing.isEmpty()) {
                    repository.save(
                            NotificationPreference.create(user.getId(), category, channel)
                    );
                    continue;
                }

                // Correct old preferences where PUSH was accidentally
                // initialized as enabled. Do not reset other user choices.
                NotificationPreference preference = existing.get();

                if (channel == NotificationChannel.PUSH && preference.isEnabled()) {
                    preference.updateEnabled(false);
                    repository.save(preference);
                }
            }
        }

        return getMine();
    }

    private void validateChannel(
            NotificationChannel channel,
            boolean enabled
    ) {
        if (channel == NotificationChannel.SMS) {
            throw new IllegalArgumentException(
                    "SMS notifications are not supported. Use EMAIL or IN_APP."
            );
        }

        if (channel == NotificationChannel.PUSH && enabled) {
            throw new IllegalArgumentException(
                    "PUSH notifications cannot be enabled yet because device registration and " +
                            "push delivery are not implemented."
            );
        }
    }
}
