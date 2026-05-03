package com.customertimes.sfmigration.sfdc;

import com.customertimes.sfmigration.core.org.AccessToken;
import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.port.AuthPort;
import com.customertimes.sfmigration.core.port.SObjectClient;
import com.customertimes.sfmigration.core.schema.FieldDescriptor;
import com.customertimes.sfmigration.core.schema.SObjectDescriptor;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

/**
 * REST adapter implementing {@link SObjectClient}. Uses the Salesforce Data API to introspect
 * schema. The full Bulk API 2.0 client (export/ingest jobs) lives in {@link BulkApiClient}.
 */
public class SalesforceRestClient implements SObjectClient {

    private final AuthPort auth;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public SalesforceRestClient(
            AuthPort auth, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.auth = auth;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    @Override
    public List<SObjectSummary> describeGlobal(OrgRef org) {
        String body = get(org, SalesforceApiVersion.DATA_PATH + "/sobjects");
        JsonNode root = readTree(body);
        JsonNode array = root.path("sobjects");
        List<SObjectSummary> result = new ArrayList<>(array.size());
        for (JsonNode node : array) {
            result.add(
                    new SObjectSummary(
                            node.path("name").asText(),
                            node.path("label").asText(),
                            node.path("queryable").asBoolean(false),
                            node.path("custom").asBoolean(false)));
        }
        return List.copyOf(result);
    }

    @Override
    public SObjectDescriptor describeSObject(OrgRef org, String sobjectName) {
        String body =
                get(org, SalesforceApiVersion.DATA_PATH + "/sobjects/" + sobjectName + "/describe");
        JsonNode root = readTree(body);

        List<FieldDescriptor> fields = new ArrayList<>();
        for (JsonNode f : root.path("fields")) {
            List<String> refs = new ArrayList<>();
            for (JsonNode r : f.path("referenceTo")) {
                refs.add(r.asText());
            }
            fields.add(
                    new FieldDescriptor(
                            f.path("name").asText(),
                            f.path("type").asText(),
                            f.path("createable").asBoolean(false),
                            f.path("updateable").asBoolean(false),
                            f.path("nillable").asBoolean(false),
                            f.path("calculated").asBoolean(false),
                            f.path("externalId").asBoolean(false),
                            f.path("unique").asBoolean(false),
                            refs));
        }
        return new SObjectDescriptor(
                root.path("name").asText(),
                root.path("label").asText(),
                root.path("queryable").asBoolean(false),
                root.path("createable").asBoolean(false),
                root.path("updateable").asBoolean(false),
                root.path("customSetting").asBoolean(false),
                fields);
    }

    private String get(OrgRef org, String path) {
        AccessToken token = auth.tokenFor(org);
        String url = token.instanceUrl().uri() + path;
        return restClient
                .get()
                .uri(url)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.value())
                .header(HttpHeaders.ACCEPT, "application/json")
                .retrieve()
                .body(String.class);
    }

    private JsonNode readTree(String body) {
        try {
            return objectMapper.readTree(body);
        } catch (IOException e) {
            throw new IllegalStateException("Invalid JSON from Salesforce REST API", e);
        }
    }
}
