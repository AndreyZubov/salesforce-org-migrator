package com.customertimes.sfmigration.auth;

import java.util.Objects;

/**
 * Credentials for a single Salesforce org used in the JWT Bearer OAuth flow.
 *
 * <p>The private key path points to a PEM-encoded RSA key uploaded to the matching Connected App.
 * The key never leaves the local filesystem; only the signed JWT assertion is sent to Salesforce.
 */
public record OrgCredentials(
        String alias, String loginUrl, String clientId, String username, String privateKeyPath) {

    public OrgCredentials {
        requireNonBlank(alias, "alias");
        requireNonBlank(loginUrl, "loginUrl");
        requireNonBlank(clientId, "clientId");
        requireNonBlank(username, "username");
        requireNonBlank(privateKeyPath, "privateKeyPath");
    }

    private static void requireNonBlank(String value, String field) {
        Objects.requireNonNull(value, field + " must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException(field + " must not be blank");
        }
    }
}
