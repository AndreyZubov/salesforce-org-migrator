package com.customertimes.sfmigration.sfdc;

import com.customertimes.sfmigration.core.port.AuthPort;
import com.customertimes.sfmigration.core.port.SObjectClient;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.client.RestClient;

/** Wires the Salesforce REST and Bulk API adapters as Spring beans. */
@Configuration(proxyBeanMethods = false)
public class SfdcAutoConfiguration {

    @Bean
    SObjectClient sObjectClient(
            AuthPort auth, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        return new SalesforceRestClient(auth, restClientBuilder, objectMapper);
    }

    @Bean
    BulkApiClient bulkApiClient(
            AuthPort auth, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        return new BulkApiClient(auth, restClientBuilder, objectMapper);
    }
}
