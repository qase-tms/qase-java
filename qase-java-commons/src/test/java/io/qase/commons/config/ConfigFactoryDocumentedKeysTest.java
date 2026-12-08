package io.qase.commons.config;

import org.json.JSONObject;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Method;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Keys as the reporter docs show them: `-Dqase.*` system properties and the qase.config.json example.
 */
class ConfigFactoryDocumentedKeysTest {

    private static final String[] PROPERTIES = {
            "qase.mode", "qase.testops.project", "qase.testops.api.token", "qase.testops.run.tags",
            "QASE_TESTOPS_PROJECT", "qase.testops.run.configurations.createIfNotExists"
    };

    @AfterEach
    void clearProperties() {
        for (String property : PROPERTIES) {
            System.clearProperty(property);
        }
    }

    @Test
    void dottedSystemPropertiesAreRead() {
        System.setProperty("qase.mode", "testops");
        System.setProperty("qase.testops.project", "DEMO");
        System.setProperty("qase.testops.api.token", "token");
        System.setProperty("qase.testops.run.tags", "smoke, nightly");
        System.setProperty("qase.testops.run.configurations.createIfNotExists", "true");

        QaseConfig config = ConfigFactory.loadConfig();

        assertEquals(Mode.TESTOPS.name(), config.getMode());
        assertEquals("DEMO", config.testops.project);
        assertEquals("token", config.testops.api.token);
        assertArrayEquals(new String[]{"smoke", "nightly"}, config.testops.run.tags);
        assertTrue(config.testops.configurations.isCreateIfNotExists());
    }

    @Test
    void upperCaseSystemPropertyWinsOverDottedAlias() {
        System.setProperty("QASE_TESTOPS_PROJECT", "UPPER");
        System.setProperty("qase.testops.project", "DOTTED");

        assertEquals("UPPER", ConfigFactory.loadConfig().testops.project);
    }

    @Test
    void runTagsAndConfigurationsAreReadFromTheConfigFile() throws Exception {
        QaseConfig config = new QaseConfig();
        applyJson(config, "{\"testops\": {\"run\": {"
                + "\"tags\": [\"tag1\", \"tag2\"],"
                + "\"configurations\": {\"values\": [{\"name\": \"browser\", \"value\": \"chrome\"}],"
                + " \"createIfNotExists\": true}}}}");

        assertArrayEquals(new String[]{"tag1", "tag2"}, config.testops.run.tags);
        assertEquals(1, config.testops.configurations.getValues().size());
        assertEquals("browser", config.testops.configurations.getValues().get(0).getName());
        assertEquals("chrome", config.testops.configurations.getValues().get(0).getValue());
        assertTrue(config.testops.configurations.isCreateIfNotExists());
    }

    @Test
    void configurationsUnderTestopsAreStillRead() throws Exception {
        QaseConfig config = new QaseConfig();
        applyJson(config, "{\"testops\": {\"configurations\": {\"values\": [{\"name\": \"os\", \"value\": \"linux\"}]}}}");

        assertEquals("os", config.testops.configurations.getValues().get(0).getName());
    }

    private static void applyJson(QaseConfig config, String json) throws Exception {
        Method apply = ConfigFactory.class.getDeclaredMethod("applyJsonConfig", QaseConfig.class, JSONObject.class);
        apply.setAccessible(true);
        apply.invoke(null, config, new JSONObject(json));
    }
}
