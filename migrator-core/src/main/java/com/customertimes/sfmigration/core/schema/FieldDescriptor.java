package com.customertimes.sfmigration.core.schema;

import java.util.List;
import java.util.Objects;

/**
 * Subset of Salesforce field metadata that the migrator actually consumes.
 *
 * <p>{@code referenceTo} lists the SObject names this field can point to. For most lookup fields
 * this list contains a single entry; for polymorphic fields such as {@code Task.WhoId} it may
 * contain multiple ({@code Lead}, {@code Contact}).
 */
public record FieldDescriptor(
        String name,
        String type,
        boolean createable,
        boolean updateable,
        boolean nillable,
        boolean calculated,
        boolean externalId,
        boolean unique,
        List<String> referenceTo) {

    public FieldDescriptor {
        Objects.requireNonNull(name, "name must not be null");
        Objects.requireNonNull(type, "type must not be null");
        referenceTo = referenceTo == null ? List.of() : List.copyOf(referenceTo);
    }

    public boolean isReference() {
        return !referenceTo.isEmpty();
    }
}
