package com.customertimes.sfmigration.core.port;

import com.customertimes.sfmigration.core.org.AccessToken;
import com.customertimes.sfmigration.core.org.OrgRef;

/**
 * Port for obtaining a valid access token for a configured org. Adapters are expected to cache
 * tokens until they expire and re-authenticate transparently.
 */
public interface AuthPort {

    /**
     * Returns a non-expired {@link AccessToken} for {@code org}. The implementation is responsible
     * for refreshing the token when needed.
     *
     * @throws AuthenticationException if the org is not configured or the OAuth exchange fails
     */
    AccessToken tokenFor(OrgRef org);

    /** Thrown when authentication against Salesforce fails for a known reason. */
    class AuthenticationException extends RuntimeException {
        public AuthenticationException(String message) {
            super(message);
        }

        public AuthenticationException(String message, Throwable cause) {
            super(message, cause);
        }
    }
}
