package com.customertimes.sfmigration.core.org;

import java.util.Objects;

/**
 * Identifier for a configured Salesforce org. Uses a stable, human-readable alias (e.g. {@code
 * source}, {@code target}) rather than the org's 18-character ID, so that configuration files
 * remain readable and orgs can be swapped without rewriting plans.
 */
public record OrgRef(String alias) {

    public OrgRef {
        Objects.requireNonNull(alias, "alias must not be null");
        if (alias.isBlank()) {
            throw new IllegalArgumentException("alias must not be blank");
        }
    }

    public static OrgRef of(String alias) {
        return new OrgRef(alias);
    }
}
