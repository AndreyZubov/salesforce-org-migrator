package com.customertimes.sfmigration.sfdc;

import com.customertimes.sfmigration.core.org.AccessToken;
import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.port.AuthPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.io.IOException;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestClient;

/**
 * Bulk API 2.0 client skeleton. Implements the create/upload/close/status lifecycle for ingest
 * jobs; the full export-query lifecycle and high-level orchestration belong in {@code
 * migrator-engine}.
 *
 * <p>Currently exposes only what M1 needs to validate connectivity. The methods return raw {@link
 * JsonNode} responses on purpose — the engine will own the higher-level domain types as they
 * crystallise.
 */
public class BulkApiClient {

    private static final String JOBS_INGEST = SalesforceApiVersion.DATA_PATH + "/jobs/ingest";

    private final AuthPort auth;
    private final RestClient restClient;
    private final ObjectMapper objectMapper;

    public BulkApiClient(
            AuthPort auth, RestClient.Builder restClientBuilder, ObjectMapper objectMapper) {
        this.auth = auth;
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
    }

    /**
     * Creates an ingest job. {@code operation} is one of {@code insert}, {@code update}, {@code
     * upsert}, {@code delete}; {@code externalIdFieldName} is required for {@code upsert} and
     * ignored otherwise.
     */
    public JsonNode createIngestJob(
            OrgRef org, String sobject, String operation, String externalIdFieldName) {
        String json =
                "{\"object\":\""
                        + sobject
                        + "\",\"operation\":\""
                        + operation
                        + "\",\"contentType\":\"CSV\","
                        + "\"lineEnding\":\"LF\""
                        + (externalIdFieldName == null
                                ? ""
                                : ",\"externalIdFieldName\":\"" + externalIdFieldName + "\"")
                        + "}";
        AccessToken token = auth.tokenFor(org);
        String body =
                restClient
                        .post()
                        .uri(token.instanceUrl().uri() + JOBS_INGEST)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body(json)
                        .retrieve()
                        .body(String.class);
        return readTree(body);
    }

    /** Uploads CSV content for an ingest job. */
    public void uploadCsv(OrgRef org, String jobId, String csv) {
        AccessToken token = auth.tokenFor(org);
        restClient
                .put()
                .uri(token.instanceUrl().uri() + JOBS_INGEST + "/" + jobId + "/batches")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.value())
                .contentType(MediaType.parseMediaType("text/csv"))
                .accept(MediaType.APPLICATION_JSON)
                .body(csv)
                .retrieve()
                .toBodilessEntity();
    }

    /** Closes the job to start processing on the server side. */
    public JsonNode closeIngestJob(OrgRef org, String jobId) {
        AccessToken token = auth.tokenFor(org);
        String body =
                restClient
                        .patch()
                        .uri(token.instanceUrl().uri() + JOBS_INGEST + "/" + jobId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.value())
                        .contentType(MediaType.APPLICATION_JSON)
                        .accept(MediaType.APPLICATION_JSON)
                        .body("{\"state\":\"UploadComplete\"}")
                        .retrieve()
                        .body(String.class);
        return readTree(body);
    }

    /** Returns the current status payload of an ingest job. */
    public JsonNode jobStatus(OrgRef org, String jobId) {
        AccessToken token = auth.tokenFor(org);
        String body =
                restClient
                        .get()
                        .uri(token.instanceUrl().uri() + JOBS_INGEST + "/" + jobId)
                        .header(HttpHeaders.AUTHORIZATION, "Bearer " + token.value())
                        .accept(MediaType.APPLICATION_JSON)
                        .retrieve()
                        .body(String.class);
        return readTree(body);
    }

    private JsonNode readTree(String body) {
        try {
            return objectMapper.readTree(body);
        } catch (IOException e) {
            throw new IllegalStateException("Invalid JSON from Salesforce Bulk API", e);
        }
    }
}
