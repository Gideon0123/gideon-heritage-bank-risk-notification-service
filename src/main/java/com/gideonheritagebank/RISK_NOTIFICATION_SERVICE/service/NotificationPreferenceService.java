package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.NotificationPreferenceUpdateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationPreferenceResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.CurrentUser;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationPreference;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationCategory;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationPreferenceRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationPreferenceService {

    private final NotificationPreferenceRepository repository;
    private final CurrentUserService currentUserService;

    @Cacheable(
            cacheNames = CacheNames.NOTIFICATION_PREFERENCES,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys).userPage" +
                    "(@currentUserService.getCurrentUser().id, #page, #size, 'preferences')"
    )
    public PagedResponse<NotificationPreferenceResponse> getMine(int page, int size) {
        validatePage(page, size);
        CurrentUser user = currentUserService.getCurrentUser();

        return PagedResponse.from(
                repository.findAllByUserId(
                                user.getId(),
                                PageRequest.of(
                                        page - 1,
                                        size,
                                        Sort.by(Sort.Order.asc("category"), Sort.Order.asc("channel"))
                                )
                        )
                        .map(NotificationPreferenceResponse::from)
        );
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_PREFERENCES, allEntries = true)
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
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_PREFERENCES, allEntries = true)
    public PagedResponse<NotificationPreferenceResponse> initializeDefaults(int page, int size) {
        validatePage(page, size);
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

        return getMine(page, size);
    }

    private void validatePage(int page, int size) {
        if (page < 1 || size < 1 || size > 100) {
            throw new IllegalArgumentException(
                    "Page must be at least 1 and size must be between 1 and 100."
            );
        }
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
