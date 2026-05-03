package com.customertimes.sfmigration.auth;

import com.customertimes.sfmigration.core.org.AccessToken;
import com.customertimes.sfmigration.core.org.InstanceUrl;
import com.customertimes.sfmigration.core.org.OrgRef;
import com.customertimes.sfmigration.core.port.AuthPort;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import java.nio.file.Path;
import java.security.PrivateKey;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.MediaType;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

/**
 * {@link AuthPort} backed by Salesforce's OAuth 2.0 JWT Bearer flow.
 *
 * <p>The provider keeps an in-memory cache of access tokens, refreshed when they expire. Salesforce
 * does not return {@code expires_in} for this grant, so we apply a conservative default — 1 hour,
 * well below the typical 2-hour session timeout — and force a refresh shortly before that.
 */
public class JwtBearerTokenProvider implements AuthPort {

    private static final Logger log = LoggerFactory.getLogger(JwtBearerTokenProvider.class);
    private static final Duration DEFAULT_TTL = Duration.ofHours(1);
    private static final Duration REFRESH_LEEWAY = Duration.ofMinutes(2);
    private static final String GRANT_TYPE = "urn:ietf:params:oauth:grant-type:jwt-bearer";

    private final Map<String, OrgCredentials> orgs;
    private final RestClient restClient;
    private final JwtAssertionFactory assertions;
    private final Clock clock;
    private final ObjectMapper objectMapper;
    private final Map<String, AccessToken> cache = new ConcurrentHashMap<>();

    public JwtBearerTokenProvider(
            MigratorOrgsProperties properties,
            RestClient.Builder restClientBuilder,
            Clock clock,
            ObjectMapper objectMapper) {
        this.orgs = indexByAlias(properties);
        this.restClient = restClientBuilder.build();
        this.assertions = new JwtAssertionFactory(clock);
        this.clock = clock;
        this.objectMapper = objectMapper;
    }

    @Override
    public AccessToken tokenFor(OrgRef org) {
        AccessToken cached = cache.get(org.alias());
        Instant now = Instant.now(clock);
        if (cached != null && !cached.isExpired(now.plus(REFRESH_LEEWAY))) {
            return cached;
        }
        AccessToken fresh = exchange(org);
        cache.put(org.alias(), fresh);
        return fresh;
    }

    private AccessToken exchange(OrgRef org) {
        OrgCredentials creds = orgs.get(org.alias());
        if (creds == null) {
            throw new AuthenticationException("Unknown org alias: " + org.alias());
        }

        PrivateKey key = PrivateKeyLoader.loadPkcs8(Path.of(creds.privateKeyPath()));
        String assertion = assertions.build(creds, key);

        MultiValueMap<String, String> form = new LinkedMultiValueMap<>();
        form.add("grant_type", GRANT_TYPE);
        form.add("assertion", assertion);

        String tokenUri = creds.loginUrl() + "/services/oauth2/token";
        log.debug("Requesting access token for org {} from {}", org.alias(), tokenUri);

        try {
            String body =
                    restClient
                            .post()
                            .uri(tokenUri)
                            .contentType(MediaType.APPLICATION_FORM_URLENCODED)
                            .body(form)
                            .retrieve()
                            .body(String.class);
            return parseTokenResponse(body);
        } catch (RestClientResponseException e) {
            // Salesforce returns JSON errors like
            // {"error":"invalid_client_id","error_description":"..."}
            throw new AuthenticationException(
                    "JWT bearer exchange failed for org "
                            + org.alias()
                            + ": "
                            + e.getStatusCode()
                            + " "
                            + e.getResponseBodyAsString(),
                    e);
        }
    }

    private AccessToken parseTokenResponse(String body) {
        if (body == null || body.isBlank()) {
            throw new AuthenticationException("Empty token response from Salesforce");
        }
        try {
            JsonNode node = objectMapper.readTree(body);
            String accessToken = node.path("access_token").asText(null);
            String instanceUrl = node.path("instance_url").asText(null);
            if (accessToken == null || instanceUrl == null) {
                throw new AuthenticationException(
                        "Token response missing access_token or instance_url: " + body);
            }
            Instant expiresAt = Instant.now(clock).plus(DEFAULT_TTL);
            return new AccessToken(accessToken, InstanceUrl.of(instanceUrl), expiresAt);
        } catch (com.fasterxml.jackson.core.JsonProcessingException e) {
            throw new AuthenticationException("Invalid token response JSON", e);
        }
    }

    private static Map<String, OrgCredentials> indexByAlias(MigratorOrgsProperties props) {
        Map<String, OrgCredentials> result = new HashMap<>();
        for (OrgCredentials org : props.orgs()) {
            if (result.put(org.alias(), org) != null) {
                throw new IllegalStateException("Duplicate org alias: " + org.alias());
            }
        }
        return Map.copyOf(result);
    }
}
