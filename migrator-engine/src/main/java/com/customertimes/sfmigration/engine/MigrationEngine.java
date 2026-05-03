package com.customertimes.sfmigration.engine;

import com.customertimes.sfmigration.core.plan.MigrationPlan;

/**
 * Top-level orchestrator that turns a {@link MigrationPlan} into work against the source and target
 * orgs. The interface is intentionally narrow so the implementation can grow milestone by milestone
 * without breaking callers.
 *
 * <p>Implementation lands in M2 (single-object migration) and M3 (multi-object with topological
 * sort).
 */
public interface MigrationEngine {

    /**
     * Executes the plan end-to-end. Implementations are expected to be idempotent: a re-run with
     * the same plan and the same staging database must not duplicate records in the target org.
     */
    MigrationResult run(MigrationPlan plan);

    /** Aggregate outcome of a migration run. */
    record MigrationResult(int recordsMigrated, int errors) {}
}
