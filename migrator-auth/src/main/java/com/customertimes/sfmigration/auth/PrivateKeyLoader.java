package com.customertimes.sfmigration.auth;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.security.KeyFactory;
import java.security.NoSuchAlgorithmException;
import java.security.PrivateKey;
import java.security.spec.InvalidKeySpecException;
import java.security.spec.PKCS8EncodedKeySpec;
import java.util.Base64;

/** Loads a PEM-encoded PKCS#8 RSA private key from disk into a {@link PrivateKey}. */
final class PrivateKeyLoader {

    private static final String BEGIN = "-----BEGIN PRIVATE KEY-----";
    private static final String END = "-----END PRIVATE KEY-----";

    private PrivateKeyLoader() {}

    static PrivateKey loadPkcs8(Path path) {
        try {
            String pem = Files.readString(path);
            String stripped = pem.replace(BEGIN, "").replace(END, "").replaceAll("\\s+", "");
            byte[] der = Base64.getDecoder().decode(stripped);
            PKCS8EncodedKeySpec spec = new PKCS8EncodedKeySpec(der);
            return KeyFactory.getInstance("RSA").generatePrivate(spec);
        } catch (IOException e) {
            throw new UncheckedIOException("Failed to read private key: " + path, e);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new IllegalStateException("Failed to parse private key: " + path, e);
        }
    }
}
