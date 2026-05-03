package com.customertimes.sfmigration.core.plan;

import java.util.Objects;

/**
 * Per-SObject migration directive: which API name to migrate, optional SOQL filter for subset
 * migration, and the external-ID field used to make ingest idempotent.
 */
public record ObjectPlan(String sobject, String filter, String externalIdField) {

    public ObjectPlan {
        Objects.requireNonNull(sobject, "sobject must not be null");
        if (sobject.isBlank()) {
            throw new IllegalArgumentException("sobject must not be blank");
        }
    }

    public static ObjectPlan of(String sobject) {
        return new ObjectPlan(sobject, null, null);
    }
}
