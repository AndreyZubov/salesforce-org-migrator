package com.customertimes.sfmigration.auth;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.GeneralSecurityException;
import java.security.PrivateKey;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.util.Base64;

/**
 * Builds RFC 7523 JWT bearer assertions for the Salesforce OAuth flow.
 *
 * <p>Salesforce expects:
 *
 * <ul>
 *   <li>{@code iss} — the Connected App consumer key (clientId)
 *   <li>{@code sub} — the integration user's username
 *   <li>{@code aud} — the login URL ({@code https://login.salesforce.com} or {@code
 *       https://test.salesforce.com}, no path)
 *   <li>{@code exp} — at most three minutes in the future
 * </ul>
 *
 * <p>The header is fixed: {@code {"alg":"RS256","typ":"JWT"}}.
 */
class JwtAssertionFactory {

    private static final String HEADER_JSON = "{\"alg\":\"RS256\",\"typ\":\"JWT\"}";
    private static final String HEADER_B64 =
            base64Url(HEADER_JSON.getBytes(StandardCharsets.UTF_8));

    private final Clock clock;

    JwtAssertionFactory(Clock clock) {
        this.clock = clock;
    }

    String build(OrgCredentials creds, PrivateKey key) {
        Instant exp = Instant.now(clock).plusSeconds(180);
        String audience = URI.create(creds.loginUrl()).resolve("/").toString();
        if (audience.endsWith("/")) {
            audience = audience.substring(0, audience.length() - 1);
        }
        String claims =
                String.format(
                        "{\"iss\":\"%s\",\"sub\":\"%s\",\"aud\":\"%s\",\"exp\":%d}",
                        escape(creds.clientId()),
                        escape(creds.username()),
                        escape(audience),
                        exp.getEpochSecond());
        String payload = HEADER_B64 + "." + base64Url(claims.getBytes(StandardCharsets.UTF_8));
        byte[] signature = sign(payload.getBytes(StandardCharsets.UTF_8), key);
        return payload + "." + base64Url(signature);
    }

    private static byte[] sign(byte[] payload, PrivateKey key) {
        try {
            Signature signer = Signature.getInstance("SHA256withRSA");
            signer.initSign(key);
            signer.update(payload);
            return signer.sign();
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Failed to sign JWT assertion", e);
        }
    }

    private static String base64Url(byte[] bytes) {
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private static String escape(String value) {
        // JWT claim values are well-known and never contain quotes or backslashes
        // in this flow, but defend against accidental misconfiguration.
        return value.replace("\\", "\\\\").replace("\"", "\\\"");
    }
}
