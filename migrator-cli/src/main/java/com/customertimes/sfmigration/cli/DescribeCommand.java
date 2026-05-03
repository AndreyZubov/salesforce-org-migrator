package com.customertimes.sfmigration.cli;

import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.port.SObjectClient.SObjectSummary;
import com.customertimes.sfmigration.engine.DescribeService;
import java.util.List;
import java.util.concurrent.Callable;
import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;
import picocli.CommandLine.Option;

/**
 * {@code migrator describe --org &lt;alias&gt;} — lists queryable SObjects from the specified org.
 * Useful as a smoke test for OAuth and as the starting point for building a migration plan.
 */
@Component
@Command(
        name = "describe",
        mixinStandardHelpOptions = true,
        description = "List queryable SObjects from a configured Salesforce org.")
public class DescribeCommand implements Callable<Integer> {

    @Option(
            names = {"-o", "--org"},
            required = true,
            description = "Org alias as configured under migrator.orgs (e.g. source, target).")
    String orgAlias;

    @Option(
            names = {"--custom-only"},
            description = "Include only custom objects (those with names ending in __c).")
    boolean customOnly;

    private final DescribeService describeService;

    public DescribeCommand(DescribeService describeService) {
        this.describeService = describeService;
    }

    @Override
    public Integer call() {
        List<SObjectSummary> objects = describeService.listQueryable(OrgRef.of(orgAlias));
        if (customOnly) {
            objects = objects.stream().filter(SObjectSummary::custom).toList();
        }
        System.out.printf("%-50s  %-30s  %s%n", "API name", "Label", "Custom");
        System.out.println("-".repeat(95));
        for (SObjectSummary o : objects) {
            System.out.printf("%-50s  %-30s  %s%n", o.name(), truncate(o.label(), 30), o.custom());
        }
        System.out.printf("%n%d queryable SObjects.%n", objects.size());
        return 0;
    }

    private static String truncate(String value, int max) {
        if (value == null) return "";
        return value.length() <= max ? value : value.substring(0, max - 1) + "…";
    }
}
