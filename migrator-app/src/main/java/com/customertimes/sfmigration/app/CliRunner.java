package com.customertimes.sfmigration.app;

import com.customertimes.sfmigration.cli.MigratorCommand;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.ExitCodeGenerator;
import org.springframework.stereotype.Component;
import picocli.CommandLine;
import picocli.CommandLine.IFactory;

/**
 * Bridges Spring Boot's {@link ApplicationRunner} contract to Picocli. The factory is provided by
 * {@code picocli-spring-boot-starter} and resolves subcommand dependencies through the Spring
 * context, so commands can use constructor injection like any other bean.
 */
@Component
public class CliRunner implements ApplicationRunner, ExitCodeGenerator {

    private final MigratorCommand root;
    private final IFactory factory;
    private int exitCode;

    public CliRunner(MigratorCommand root, IFactory factory) {
        this.root = root;
        this.factory = factory;
    }

    @Override
    public void run(ApplicationArguments args) {
        exitCode = new CommandLine(root, factory).execute(args.getSourceArgs());
    }

    @Override
    public int getExitCode() {
        return exitCode;
    }
}
