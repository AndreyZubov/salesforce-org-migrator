package com.customertimes.sfmigration.engine;

import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.port.SObjectClient;
import java.util.Comparator;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Read-only operations against an org's schema. Wraps the {@link SObjectClient} port so the CLI
 * does not depend on it directly and so we can layer caching or filtering rules in a single place.
 */
@Service
public class DescribeService {

    private final SObjectClient client;

    public DescribeService(SObjectClient client) {
        this.client = client;
    }

    /**
     * Lists queryable SObjects in the given org, sorted by API name. Filters out objects that
     * cannot be queried since they are never useful as a migration source.
     */
    public List<SObjectClient.SObjectSummary> listQueryable(OrgRef org) {
        return client.describeGlobal(org).stream()
                .filter(SObjectClient.SObjectSummary::queryable)
                .sorted(Comparator.comparing(SObjectClient.SObjectSummary::name))
                .toList();
    }
}
