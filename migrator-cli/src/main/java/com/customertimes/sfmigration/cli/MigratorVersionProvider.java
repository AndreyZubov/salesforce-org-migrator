package com.customertimes.sfmigration.cli;

import picocli.CommandLine.IVersionProvider;

/** Reports the package implementation version, falling back to a placeholder in dev. */
public class MigratorVersionProvider implements IVersionProvider {

    @Override
    public String[] getVersion() {
        Package pkg = MigratorVersionProvider.class.getPackage();
        String version = pkg == null ? null : pkg.getImplementationVersion();
        return new String[] {"migrator " + (version == null ? "dev" : version)};
    }
}
