/**
 * Domain model and ports for the Salesforce Org Migrator.
 *
 * <p>Code in this package and its subpackages must not depend on Spring, on the Salesforce
 * REST/Bulk API client, or on JPA/JDBC. Adapters that need to talk to external systems live in
 * {@code migrator-auth}, {@code migrator-sfdc} and {@code migrator-staging}; they implement the
 * ports declared here.
 */
package com.customertimes.sfmigration.core;
