package io.qase.commons.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * The config is dumped to the console and logs/log.txt when debug is on; the API token must not be.
 */
class QaseConfigTokenMaskingTest {

    @Test
    void toStringDoesNotContainTheToken() {
        QaseConfig config = new QaseConfig();
        config.testops.api.token = "super-secret-token-value";

        assertFalse(config.toString().contains("super-secret-token-value"));
    }

    @Test
    void toStringKeepsOtherSettings() {
        QaseConfig config = new QaseConfig();
        config.testops.api.token = "super-secret-token-value";
        config.testops.project = "DEMO";

        assertTrue(config.toString().contains("DEMO"));
    }

    @Test
    void toStringDoesNotChangeTheConfig() {
        QaseConfig config = new QaseConfig();
        config.testops.api.token = "super-secret-token-value";

        config.toString();

        assertEquals("super-secret-token-value", config.testops.api.token);
    }
}
