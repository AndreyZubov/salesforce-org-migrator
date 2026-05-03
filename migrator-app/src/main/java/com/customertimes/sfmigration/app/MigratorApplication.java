package com.customertimes.sfmigration.app;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * Composition root for the Salesforce Org Migrator CLI. Boots Spring, wires every adapter and the
 * engine, and dispatches command-line arguments to Picocli via {@link CliRunner}.
 */
@SpringBootApplication(scanBasePackages = "com.customertimes.sfmigration")
public class MigratorApplication {

    public static void main(String[] args) {
        // Headless: never open a JDBC connection just to render a help screen.
        System.setProperty("java.awt.headless", "true");
        int exitCode =
                SpringApplication.exit(SpringApplication.run(MigratorApplication.class, args));
        System.exit(exitCode);
    }
}
