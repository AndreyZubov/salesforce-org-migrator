package com.customertimes.sfmigration.core.port;

import java.util.Map;
import java.util.Optional;

/**
 * Port for translating source-org record IDs to target-org record IDs.
 *
 * <p>Backed by a durable store (Postgres in production) so that migrations can be resumed after a
 * restart without losing track of which records have already been inserted into the target.
 */
public interface IdMappingPort {

    /** Records the mapping {@code sourceId -> targetId} for one object type. */
    void record(String sobject, String sourceId, String targetId);

    /**
     * Bulk-inserts mappings for one object type. Implementations should perform a single round-trip
     * when possible. Existing mappings are overwritten.
     */
    void recordAll(String sobject, Map<String, String> sourceToTarget);

    /** Returns the previously-recorded target ID for {@code sourceId}, if any. */
    Optional<String> targetIdFor(String sobject, String sourceId);
}
