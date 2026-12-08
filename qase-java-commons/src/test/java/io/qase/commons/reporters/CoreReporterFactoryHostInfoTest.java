package io.qase.commons.reporters;

import io.qase.commons.config.QaseConfig;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Host info runs `mvn --version` / `gradle --version`. It only feeds API request headers,
 * so a reporter that is switched off must not pay for it.
 */
class CoreReporterFactoryHostInfoTest {

    private static QaseConfig config(String mode, String fallback) {
        QaseConfig config = new QaseConfig();
        config.setMode(mode);
        config.setFallback(fallback);
        return config;
    }

    @Test
    void hostInfoIsSkippedWhenReporterIsOff() {
        assertFalse(CoreReporterFactory.needsHostInfo(config("off", "off")));
    }

    @Test
    void hostInfoIsCollectedInTestopsMode() {
        assertTrue(CoreReporterFactory.needsHostInfo(config("testops", "off")));
    }

    @Test
    void hostInfoIsCollectedWhenTestopsIsTheFallback() {
        assertTrue(CoreReporterFactory.needsHostInfo(config("report", "testops")));
    }

    @Test
    void hostInfoIsSkippedInReportOnlyMode() {
        assertFalse(CoreReporterFactory.needsHostInfo(config("report", "off")));
    }
}
