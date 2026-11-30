package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.service;

import org.springframework.cache.annotation.Cacheable;
import org.springframework.cache.annotation.CacheEvict;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheNames;

import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.request.NotificationTemplateCreateRequest;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.NotificationTemplateResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.dto.response.PagedResponse;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.entity.NotificationTemplate;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.enums.NotificationChannel;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.exception.ResourceNotFoundException;
import com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.repository.NotificationTemplateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class NotificationTemplateManagementService {

    private static final int MAX_PAGE_SIZE = 100;
    private final NotificationTemplateRepository repository;

    @Cacheable(
            cacheNames = CacheNames.NOTIFICATION_TEMPLATES,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys)" +
                    ".page('templates', #page, #size, 'all')"
    )
    public PagedResponse<NotificationTemplateResponse> getAll(
            int page,
            int size
    ) {
        validatePage(page, size);

        return PagedResponse.from(
                repository.findAllByOrderByTemplateKeyAscChannelAscLocaleAscVersionDesc(
                                PageRequest.of(page - 1, size)
                        )
                        .map(NotificationTemplateResponse::from)
        );
    }

    @Cacheable(
            cacheNames = CacheNames.NOTIFICATION_TEMPLATES,
            key = "T(com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache.CacheKeys).resource('templates', #id)"
    )
    public NotificationTemplateResponse get(UUID id) {
        return NotificationTemplateResponse.from(find(id));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_TEMPLATES, allEntries = true)
    public NotificationTemplateResponse createVersion(
            NotificationTemplateCreateRequest request
    ) {
        if (request.channel() == NotificationChannel.SMS
                || request.channel() == NotificationChannel.PUSH) {
            throw new IllegalArgumentException(
                    "Templates can currently be created only for EMAIL and IN_APP channels. " +
                            "SMS and PUSH delivery are not implemented."
            );
        }

        if (request.channel() == NotificationChannel.EMAIL
                && (request.subjectTemplate() == null
                || request.subjectTemplate().isBlank())) {
            throw new IllegalArgumentException(
                    "Email templates require a subject template."
            );
        }

        int nextVersion = repository.findMaxVersion(
                request.templateKey(),
                request.channel(),
                request.locale()
        ) + 1;

        NotificationTemplate template = NotificationTemplate.create(
                request.templateKey(),
                request.channel(),
                request.locale(),
                nextVersion,
                request.subjectTemplate(),
                request.titleTemplate(),
                request.bodyTemplate(),
                request.contentFormat(),
                request.description()
        );

        return NotificationTemplateResponse.from(repository.save(template));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_TEMPLATES, allEntries = true)
    public NotificationTemplateResponse activate(UUID id) {
        NotificationTemplate template = find(id);

        repository.deactivateVersions(
                template.getTemplateKey(),
                template.getChannel(),
                template.getLocale()
        );

        template.activate();

        return NotificationTemplateResponse.from(repository.save(template));
    }

    @Transactional
    @CacheEvict(cacheNames = CacheNames.NOTIFICATION_TEMPLATES, allEntries = true)
    public NotificationTemplateResponse deactivate(UUID id) {
        NotificationTemplate template = find(id);

        template.deactivate();

        return NotificationTemplateResponse.from(repository.save(template));
    }

    private NotificationTemplate find(UUID id) {
        return repository.findById(id).orElseThrow(
                () -> new ResourceNotFoundException(
                        "Notification template was not found."
                )
        );
    }

    private void validatePage(int page, int size) {
        if (page < 1 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new IllegalArgumentException(
                    "Page must be at least 1 and size must be between 1 and "
                            + MAX_PAGE_SIZE + "."
            );
        }
    }
}