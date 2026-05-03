package com.customertimes.sfmigration.sfdc;

/** Salesforce API version used for all REST and Bulk API calls. */
public final class SalesforceApiVersion {

    public static final String VERSION = "60.0";
    public static final String DATA_PATH = "/services/data/v" + VERSION;

    private SalesforceApiVersion() {}
}
