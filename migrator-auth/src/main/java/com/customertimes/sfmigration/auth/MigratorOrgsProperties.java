package com.customertimes.sfmigration.auth;

import java.util.List;
import org.springframework.boot.context.properties.ConfigurationProperties;

/**
 * Top-level Salesforce-org configuration. Bound to {@code migrator.orgs} in {@code
 * application.yml}.
 */
@ConfigurationProperties(prefix = "migrator")
public record MigratorOrgsProperties(List<OrgCredentials> orgs) {

    public MigratorOrgsProperties {
        orgs = orgs == null ? List.of() : List.copyOf(orgs);
    }
}
