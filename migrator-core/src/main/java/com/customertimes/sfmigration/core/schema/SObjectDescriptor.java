package com.customertimes.sfmigration.core.schema;

import java.util.List;
import java.util.Objects;

/**
 * Subset of Salesforce SObject metadata that the migrator consumes. Returned by {@code
 * SObjectClient.describe} and used as input to topological sorting and field mapping.
 */
public record SObjectDescriptor(
        String name,
        String label,
        boolean queryable,
        boolean createable,
        boolean updateable,
        boolean customSetting,
        List<FieldDescriptor> fields) {

    public SObjectDescriptor {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(label, "label must not be null");
        fields = fields == null ? List.of() : List.copyOf(fields);
    }

    /** Returns lookup/master-detail target SObject names this object depends on. */
    public List<String> referenceTargets() {
        return fields.stream()
                .filter(FieldDescriptor::isReference)
                .flatMap(f -> f.referenceTo().stream())
                .filter(target -> !target.equals(name))
                .distinct()
                .toList();
    }
}
