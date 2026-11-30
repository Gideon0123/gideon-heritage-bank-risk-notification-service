package com.gideonheritagebank.RISK_NOTIFICATION_SERVICE.cache;

import java.util.Objects;
import java.util.UUID;

/** Centralized cache-key construction. User-owned records are always user-scoped. */
public final class CacheKeys {

    private CacheKeys() {
    }

    public static String user(UUID userId) {
        return "user:" + require(userId);
    }

    public static String userPage(UUID userId, int page, int size, String filters) {
        validatePage(page, size);
        return user(userId) + ":page:" + page + ":size:" + size
                + ":filters:" + normalize(filters);
    }

    public static String userResource(UUID userId, UUID resourceId) {
        return user(userId) + ":resource:" + require(resourceId);
    }

    public static String page(String resource, int page, int size, String filters) {
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("Cache resource name is required.");
        }
        validatePage(page, size);
        return resource + ":page:" + page + ":size:" + size
                + ":filters:" + normalize(filters);
    }

    public static String resource(String resource, UUID id) {
        if (resource == null || resource.isBlank()) {
            throw new IllegalArgumentException("Cache resource name is required.");
        }
        return resource + ":resource:" + require(id);
    }

    private static UUID require(UUID id) {
        return Objects.requireNonNull(id, "Cache key identifier must not be null.");
    }

    private static void validatePage(int page, int size) {
        if (page < 1 || size < 1) {
            throw new IllegalArgumentException("Invalid cache page or page size.");
        }
    }

    private static String normalize(String value) {
        return value == null || value.isBlank() ? "none" : value.trim();
    }
}
