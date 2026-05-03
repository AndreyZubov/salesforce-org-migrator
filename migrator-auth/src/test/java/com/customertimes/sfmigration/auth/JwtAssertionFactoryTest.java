package com.customertimes.sfmigration.auth;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.PublicKey;
import java.security.Signature;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Base64;
import org.junit.jupiter.api.Test;

class JwtAssertionFactoryTest {

    private static final Instant FIXED_NOW = Instant.parse("2026-05-03T12:00:00Z");

    @Test
    void produces_valid_rs256_assertion() throws Exception {
        KeyPair keys = generateRsa();
        Clock fixed = Clock.fixed(FIXED_NOW, ZoneOffset.UTC);
        JwtAssertionFactory factory = new JwtAssertionFactory(fixed);

        OrgCredentials creds =
                new OrgCredentials(
                        "source",
                        "https://login.salesforce.com",
                        "consumer-key",
                        "user@example.com",
                        "ignored");

        String jwt = factory.build(creds, keys.getPrivate());

        String[] parts = jwt.split("\\.");
        assertThat(parts).hasSize(3);

        String header = decode(parts[0]);
        assertThat(header).contains("\"alg\":\"RS256\"").contains("\"typ\":\"JWT\"");

        String claims = decode(parts[1]);
        long expectedExp = FIXED_NOW.plusSeconds(180).getEpochSecond();
        assertThat(claims)
                .contains("\"iss\":\"consumer-key\"")
                .contains("\"sub\":\"user@example.com\"")
                .contains("\"aud\":\"https://login.salesforce.com\"")
                .contains("\"exp\":" + expectedExp);

        // Confirm the signature is genuine and was produced by the matching private key.
        byte[] signed = (parts[0] + "." + parts[1]).getBytes(StandardCharsets.UTF_8);
        byte[] signature = Base64.getUrlDecoder().decode(parts[2]);
        assertThat(verify(keys.getPublic(), signed, signature)).isTrue();
    }

    @Test
    void strips_trailing_slash_from_audience() throws Exception {
        KeyPair keys = generateRsa();
        JwtAssertionFactory factory =
                new JwtAssertionFactory(Clock.fixed(FIXED_NOW, ZoneOffset.UTC));

        OrgCredentials creds =
                new OrgCredentials(
                        "source",
                        "https://test.salesforce.com/",
                        "consumer-key",
                        "user@example.com",
                        "ignored");

        String jwt = factory.build(creds, keys.getPrivate());
        String claims = decode(jwt.split("\\.")[1]);
        assertThat(claims).contains("\"aud\":\"https://test.salesforce.com\"");
    }

    private static String decode(String b64Url) {
        return new String(Base64.getUrlDecoder().decode(b64Url), StandardCharsets.UTF_8);
    }

    private static KeyPair generateRsa() throws Exception {
        KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
        generator.initialize(2048);
        return generator.generateKeyPair();
    }

    private static boolean verify(PublicKey key, byte[] payload, byte[] signature)
            throws Exception {
        Signature verifier = Signature.getInstance("SHA256withRSA");
        verifier.initVerify(key);
        verifier.update(payload);
        return verifier.verify(signature);
    }
}
