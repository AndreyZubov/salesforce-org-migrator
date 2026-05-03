package com.customertimes.sfmigration.core.org;

import java.net.URI;
import java.util.Objects;

/**
 * Salesforce instance URL returned by the OAuth token endpoint. Different from the login URL:
 * callers must use this base for all subsequent REST and Bulk API calls.
 *
 * <p>Production Salesforce always returns {@code https} URLs. The value type only checks for a
 * non-blank scheme so that tests can point the URL at a local HTTP mock; the auth adapter is
 * responsible for refusing non-https URLs in real use.
 */
public record InstanceUrl(URI uri) {

    public InstanceUrl {
        Objects.requireNonNull(uri, "uri must not be null");
        String scheme = uri.getScheme();
        if (scheme == null || scheme.isBlank()) {
            throw new IllegalArgumentException("instance URL must include a scheme: " + uri);
        }
    }

    public static InstanceUrl of(String url) {
        return new InstanceUrl(URI.create(url));
    }
}
