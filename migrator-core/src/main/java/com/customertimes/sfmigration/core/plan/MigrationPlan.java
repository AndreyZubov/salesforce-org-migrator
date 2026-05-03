package com.customertimes.sfmigration.core.plan;

import com.customertimes.sfmigration.core.org.OrgRef;
import java.util.List;
import java.util.Objects;

/** End-to-end description of a single migration: source org, target org, ordered objects. */
public record MigrationPlan(OrgRef source, OrgRef target, List<ObjectPlan> objects) {

    public MigrationPlan {
        Objects.requireNonNull(source, "source must not be null");
        Objects.requireNonNull(target, "target must not be null");
        objects = objects == null ? List.of() : List.copyOf(objects);
        if (source.equals(target)) {
            throw new IllegalArgumentException("source and target must differ");
        }
        if (objects.isEmpty()) {
            throw new IllegalArgumentException("plan must include at least one object");
        }
    }
}
