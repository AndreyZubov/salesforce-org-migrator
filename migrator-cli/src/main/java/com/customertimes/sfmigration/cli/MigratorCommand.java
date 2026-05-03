package com.customertimes.sfmigration.cli;

import org.springframework.stereotype.Component;
import picocli.CommandLine.Command;

/** Root command that hosts all CLI subcommands. Held together by Picocli annotations. */
@Component
@Command(
        name = "migrator",
        mixinStandardHelpOptions = true,
        versionProvider = MigratorVersionProvider.class,
        description = "Migrate data between Salesforce orgs.",
        subcommands = {DescribeCommand.class})
public class MigratorCommand implements Runnable {

    @Override
    public void run() {
        // No-op: invoking the CLI without a subcommand prints usage via Picocli.
    }
}
