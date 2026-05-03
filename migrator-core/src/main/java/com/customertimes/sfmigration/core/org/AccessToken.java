package com.customertimes.sfmigration.core.org;

import java.time.Instant;
import java.util.Objects;

/**
 * Short-lived OAuth bearer token issued by Salesforce. Tokens are opaque to this code; we only care
 * about the value, the instance URL it is bound to, and when it expires.
 *
 * <p>The token value is intentionally not logged: see {@link #toString()} which masks it. Callers
 * who need to send the token must call {@link #value()}.
 */
public record AccessToken(String value, InstanceUrl instanceUrl, Instant expiresAt) {

    public AccessToken {
        Objects.requireNonNull(value, "value must not be null");
        Objects.requireNonNull(instanceUrl, "instanceUrl must not be null");
        Objects.requireNonNull(expiresAt, "expiresAt must not be null");
        if (value.isBlank()) {
            throw new IllegalArgumentException("token value must not be blank");
        }
    }

    public boolean isExpired(Instant now) {
        return !now.isBefore(expiresAt);
    }

    @Override
    public String toString() {
        return "AccessToken[instance=" + instanceUrl + ", expiresAt=" + expiresAt + ", value=***]";
    }
}
