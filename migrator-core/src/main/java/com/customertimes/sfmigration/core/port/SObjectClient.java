package com.customertimes.sfmigration.core.port;

import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.schema.SObjectDescriptor;
import java.util.List;

/**
 * Port for talking to the Salesforce REST + Tooling APIs. Only the operations the core engine
 * actually uses are exposed here; lower-level transport details belong to the adapter.
 */
public interface SObjectClient {

    /**
     * Lists all SObjects available to the authenticated user in {@code org}, with minimal metadata.
     * Use {@link #describeSObject(OrgRef, String)} to fetch the full field-level descriptor.
     */
    List<SObjectSummary> describeGlobal(OrgRef org);

    /** Returns the full descriptor (including fields) for one SObject. */
    SObjectDescriptor describeSObject(OrgRef org, String sobjectName);

    /** Lightweight summary entry returned by {@link #describeGlobal(OrgRef)}. */
    record SObjectSummary(String name, String label, boolean queryable, boolean custom) {}
}
