package io.qase.commons.config;

import io.qase.commons.logger.Logger;
import org.json.JSONArray;
import org.json.JSONObject;
import org.json.JSONTokener;

import java.io.File;
import java.io.FileReader;
import java.io.IOException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

public class ConfigFactory {
    private static final Logger logger = Logger.getInstance();

    private static final String CONFIG_FILE_NAME = "qase.config.json";

    // Dotted names mirror the qase.config.json keys; the reporter docs show them as `-Dqase.*`.
    private static final Map<String, String[]> PROPERTY_ALIASES = new HashMap<>();

    static {
        alias("QASE_MODE", "qase.mode");
        alias("QASE_FALLBACK", "qase.fallback");
        alias("QASE_ENVIRONMENT", "qase.environment");
        alias("QASE_ROOT_SUITE", "qase.rootSuite");
        alias("QASE_DEBUG", "qase.debug");
        alias("QASE_STATUS_MAPPING", "qase.statusMapping");
        alias("QASE_LOGGING_CONSOLE", "qase.logging.console");
        alias("QASE_LOGGING_FILE", "qase.logging.file");
        alias("QASE_TESTOPS_PROJECT", "qase.testops.project");
        alias("QASE_TESTOPS_DEFECT", "qase.testops.defect");
        alias("QASE_TESTOPS_API_TOKEN", "qase.testops.api.token");
        alias("QASE_TESTOPS_API_HOST", "qase.testops.api.host");
        alias("QASE_TESTOPS_API_TIMEOUT_SECONDS", "qase.testops.api.timeoutSeconds");
        alias("QASE_TESTOPS_RUN_ID", "qase.testops.run.id");
        alias("QASE_TESTOPS_RUN_TITLE", "qase.testops.run.title");
        alias("QASE_TESTOPS_RUN_DESCRIPTION", "qase.testops.run.description");
        alias("QASE_TESTOPS_RUN_COMPLETE", "qase.testops.run.complete");
        alias("QASE_TESTOPS_RUN_TAGS", "qase.testops.run.tags");
        alias("QASE_TESTOPS_RUN_EXTERNAL_LINK_TYPE", "qase.testops.run.externalLink.type");
        alias("QASE_TESTOPS_RUN_EXTERNAL_LINK", "qase.testops.run.externalLink.link");
        alias("QASE_TESTOPS_RUN_CONFIGURATIONS", "qase.testops.run.configurations");
        alias("QASE_TESTOPS_CONFIGURATIONS_CREATE_IF_NOT_EXISTS",
                "qase.testops.run.configurations.createIfNotExists", "qase.testops.configurations.createIfNotExists");
        alias("QASE_TESTOPS_SHOW_PUBLIC_REPORT_LINK", "qase.testops.showPublicReportLink");
        alias("QASE_TESTOPS_PLAN_ID", "qase.testops.plan.id");
        alias("QASE_TESTOPS_BATCH_SIZE", "qase.testops.batch.size");
        alias("QASE_TESTOPS_BATCH_UPLOAD_TIMEOUT", "qase.testops.batch.uploadTimeout");
        alias("QASE_TESTOPS_BATCH_UPLOAD_THREADS", "qase.testops.batch.uploadThreads");
        alias("QASE_TESTOPS_STATUS_FILTER", "qase.testops.statusFilter");
        alias("QASE_REPORT_DRIVER", "qase.report.driver");
        alias("QASE_REPORT_CONNECTION_FORMAT", "qase.report.connection.format", "qase.report.connection.local.format");
        alias("QASE_REPORT_CONNECTION_PATH", "qase.report.connection.path", "qase.report.connection.local.path");
    }

    private static void alias(String key, String... aliases) {
        PROPERTY_ALIASES.put(key, aliases);
    }

    public static QaseConfig loadConfig() {
        // load from file
        QaseConfig qaseConfig = loadFromFile(new QaseConfig());

        // load from env
        qaseConfig = loadFromEnv(qaseConfig);

        // load from system properties
        qaseConfig = loadFromSystemProperties(qaseConfig);

        // validate qaseConfig
        validateConfig(qaseConfig);

        return qaseConfig;
    }

    private static QaseConfig loadFromFile(QaseConfig qaseConfig) {
        if (!checkFile()) {
            return qaseConfig;
        }

        try (FileReader reader = new FileReader(CONFIG_FILE_NAME)) {
            JSONObject fileConfig = new JSONObject(new JSONTokener(reader));
            applyJsonConfig(qaseConfig, fileConfig);
        } catch (IOException e) {
            logger.error("Error reading qaseConfig file", e);
        }

        return qaseConfig;
    }

    private static boolean checkFile() {
        return new File(System.getProperty("user.dir"), CONFIG_FILE_NAME).exists();
    }

    private static QaseConfig loadFromEnv(QaseConfig qaseConfig) {
        qaseConfig.setMode(getEnv("QASE_MODE", qaseConfig.getMode()));
        qaseConfig.setFallback(getEnv("QASE_FALLBACK", qaseConfig.getFallback()));
        qaseConfig.environment = getEnv("QASE_ENVIRONMENT", qaseConfig.environment);
        qaseConfig.rootSuite = getEnv("QASE_ROOT_SUITE", qaseConfig.rootSuite);
        qaseConfig.debug = getBooleanEnv("QASE_DEBUG", qaseConfig.debug);

        qaseConfig.testops.project = getEnv("QASE_TESTOPS_PROJECT", qaseConfig.testops.project);
        qaseConfig.testops.defect = getBooleanEnv("QASE_TESTOPS_DEFECT", qaseConfig.testops.defect);
        qaseConfig.testops.configurations.setValues(
                getConfigurationsEnv("QASE_TESTOPS_RUN_CONFIGURATIONS", qaseConfig.testops.configurations.getValues()));
        qaseConfig.testops.configurations
                .setCreateIfNotExists(getBooleanEnv("QASE_TESTOPS_CONFIGURATIONS_CREATE_IF_NOT_EXISTS",
                        qaseConfig.testops.configurations.isCreateIfNotExists()));
        qaseConfig.testops.api.token = getEnv("QASE_TESTOPS_API_TOKEN", qaseConfig.testops.api.token);
        qaseConfig.testops.api.host = getEnv("QASE_TESTOPS_API_HOST", qaseConfig.testops.api.host);
        qaseConfig.testops.api.timeoutSeconds = getIntEnv("QASE_TESTOPS_API_TIMEOUT_SECONDS", qaseConfig.testops.api.timeoutSeconds);
        qaseConfig.testops.run.title = getEnv("QASE_TESTOPS_RUN_TITLE", qaseConfig.testops.run.title);
        qaseConfig.testops.run.description = getEnv("QASE_TESTOPS_RUN_DESCRIPTION", qaseConfig.testops.run.description);
        qaseConfig.testops.run.id = getIntEnv("QASE_TESTOPS_RUN_ID", qaseConfig.testops.run.id);
        qaseConfig.testops.run.complete = getBooleanEnv("QASE_TESTOPS_RUN_COMPLETE", qaseConfig.testops.run.complete);
        qaseConfig.testops.run.tags = getEnvArray("QASE_TESTOPS_RUN_TAGS", qaseConfig.testops.run.tags);
        qaseConfig.testops.run.externalLink = getExternalLinkEnv("QASE_TESTOPS_RUN_EXTERNAL_LINK_TYPE", "QASE_TESTOPS_RUN_EXTERNAL_LINK", qaseConfig.testops.run.externalLink);
        qaseConfig.testops.showPublicReportLink = getBooleanEnv("QASE_TESTOPS_SHOW_PUBLIC_REPORT_LINK", qaseConfig.testops.showPublicReportLink);
        qaseConfig.testops.plan.id = getIntEnv("QASE_TESTOPS_PLAN_ID", qaseConfig.testops.plan.id);
        qaseConfig.testops.batch.setSize(getIntEnv("QASE_TESTOPS_BATCH_SIZE", qaseConfig.testops.batch.getSize()));
        qaseConfig.testops.batch.setUploadTimeout(getIntEnv("QASE_TESTOPS_BATCH_UPLOAD_TIMEOUT", qaseConfig.testops.batch.getUploadTimeout()));
        qaseConfig.testops.batch.setUploadThreads(getIntEnv("QASE_TESTOPS_BATCH_UPLOAD_THREADS", qaseConfig.testops.batch.getUploadThreads()));
        qaseConfig.testops.statusFilter = Arrays.asList(getEnvArray("QASE_TESTOPS_STATUS_FILTER", qaseConfig.testops.statusFilter.toArray(new String[0])));
        String envStatusMapping = getEnv("QASE_STATUS_MAPPING", null);
        if (envStatusMapping != null) {
            qaseConfig.setStatusMapping(envStatusMapping);
        }
        qaseConfig.report.setDriver(getEnv("QASE_REPORT_DRIVER", qaseConfig.report.getDriver()));
        qaseConfig.report.connection.local
                .setFormat(getEnv("QASE_REPORT_CONNECTION_FORMAT", qaseConfig.report.connection.local.getFormat()));
        qaseConfig.report.connection.local.path = getEnv("QASE_REPORT_CONNECTION_PATH",
                qaseConfig.report.connection.local.path);

        // Load logging configuration
        qaseConfig.logging.console = getBooleanEnv("QASE_LOGGING_CONSOLE", qaseConfig.logging.console);
        qaseConfig.logging.file = getBooleanEnv("QASE_LOGGING_FILE", qaseConfig.logging.file);

        return qaseConfig;
    }

    private static QaseConfig loadFromSystemProperties(QaseConfig qaseConfig) {
        qaseConfig.setMode(getProperty("QASE_MODE", qaseConfig.getMode()));
        qaseConfig.setFallback(getProperty("QASE_FALLBACK", qaseConfig.getFallback()));
        qaseConfig.environment = getProperty("QASE_ENVIRONMENT", qaseConfig.environment);
        qaseConfig.rootSuite = getProperty("QASE_ROOT_SUITE", qaseConfig.rootSuite);
        qaseConfig.debug = getBooleanProperty("QASE_DEBUG", qaseConfig.debug);

        qaseConfig.testops.project = getProperty("QASE_TESTOPS_PROJECT", qaseConfig.testops.project);
        qaseConfig.testops.defect = getBooleanProperty("QASE_TESTOPS_DEFECT", qaseConfig.testops.defect);
        qaseConfig.testops.configurations.setValues(getConfigurationsProperty("QASE_TESTOPS_RUN_CONFIGURATIONS",
                qaseConfig.testops.configurations.getValues()));
        qaseConfig.testops.configurations
                .setCreateIfNotExists(getBooleanProperty("QASE_TESTOPS_CONFIGURATIONS_CREATE_IF_NOT_EXISTS",
                        qaseConfig.testops.configurations.isCreateIfNotExists()));
        qaseConfig.testops.api.token = getProperty("QASE_TESTOPS_API_TOKEN", qaseConfig.testops.api.token);
        qaseConfig.testops.api.host = getProperty("QASE_TESTOPS_API_HOST", qaseConfig.testops.api.host);
        qaseConfig.testops.api.timeoutSeconds = getIntProperty("QASE_TESTOPS_API_TIMEOUT_SECONDS", qaseConfig.testops.api.timeoutSeconds);
        qaseConfig.testops.run.title = getProperty("QASE_TESTOPS_RUN_TITLE", qaseConfig.testops.run.title);
        qaseConfig.testops.run.description = getProperty("QASE_TESTOPS_RUN_DESCRIPTION",
                qaseConfig.testops.run.description);
        qaseConfig.testops.run.id = getIntProperty("QASE_TESTOPS_RUN_ID", qaseConfig.testops.run.id);
        qaseConfig.testops.run.complete = getBooleanProperty("QASE_TESTOPS_RUN_COMPLETE",
                qaseConfig.testops.run.complete);
        qaseConfig.testops.run.tags = getPropertyArray("QASE_TESTOPS_RUN_TAGS", qaseConfig.testops.run.tags);
        qaseConfig.testops.run.externalLink = getExternalLinkProperty("QASE_TESTOPS_RUN_EXTERNAL_LINK_TYPE", "QASE_TESTOPS_RUN_EXTERNAL_LINK", qaseConfig.testops.run.externalLink);
        qaseConfig.testops.showPublicReportLink = getBooleanProperty("QASE_TESTOPS_SHOW_PUBLIC_REPORT_LINK", qaseConfig.testops.showPublicReportLink);
        qaseConfig.testops.plan.id = getIntProperty("QASE_TESTOPS_PLAN_ID", qaseConfig.testops.plan.id);
        qaseConfig.testops.batch.setSize(getIntProperty("QASE_TESTOPS_BATCH_SIZE", qaseConfig.testops.batch.getSize()));
        qaseConfig.testops.batch.setUploadTimeout(getIntProperty("QASE_TESTOPS_BATCH_UPLOAD_TIMEOUT", qaseConfig.testops.batch.getUploadTimeout()));
        qaseConfig.testops.batch.setUploadThreads(getIntProperty("QASE_TESTOPS_BATCH_UPLOAD_THREADS", qaseConfig.testops.batch.getUploadThreads()));
        qaseConfig.testops.statusFilter = Arrays.asList(getPropertyArray("QASE_TESTOPS_STATUS_FILTER", qaseConfig.testops.statusFilter.toArray(new String[0])));
        String propStatusMapping = getProperty("QASE_STATUS_MAPPING", null);
        if (propStatusMapping != null) {
            qaseConfig.setStatusMapping(propStatusMapping);
        }

        qaseConfig.report.setDriver(getProperty("QASE_REPORT_DRIVER", qaseConfig.report.getDriver()));
        qaseConfig.report.connection.local.setFormat(
                getProperty("QASE_REPORT_CONNECTION_FORMAT", qaseConfig.report.connection.local.getFormat()));
        qaseConfig.report.connection.local.path = getProperty("QASE_REPORT_CONNECTION_PATH",
                qaseConfig.report.connection.local.path);

        // Load logging configuration
        qaseConfig.logging.console = getBooleanProperty("QASE_LOGGING_CONSOLE", qaseConfig.logging.console);
        qaseConfig.logging.file = getBooleanProperty("QASE_LOGGING_FILE", qaseConfig.logging.file);

        return qaseConfig;
    }

    private static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    private static void validateConfig(QaseConfig qaseConfig) {
        if ((qaseConfig.mode == Mode.TESTOPS || qaseConfig.fallback == Mode.TESTOPS)
                && (isNullOrEmpty(qaseConfig.testops.project) || isNullOrEmpty(qaseConfig.testops.api.token))) {
            logger.error("Project and API token are required for TestOps mode");
            qaseConfig.mode = Mode.OFF;
            qaseConfig.fallback = Mode.OFF;
        }
    }

    private static String getEnv(String key, String defaultValue) {
        return Optional.ofNullable(System.getenv(key)).orElse(defaultValue);
    }

    private static String[] getEnvArray(String key, String[] defaultValue) {
        return Optional.ofNullable(System.getenv(key))
                .map(value -> Arrays.stream(value.split(","))
                        .map(String::trim)
                        .toArray(String[]::new))
                .orElse(defaultValue);
    }

    private static boolean getBooleanEnv(String key, boolean defaultValue) {
        return Optional.ofNullable(System.getenv(key)).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    private static int getIntEnv(String key, int defaultValue) {
        String value = System.getenv(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value '%s' for parameter '%s'. Using default: %d", value, key, defaultValue);
            return defaultValue;
        }
    }

    private static List<ConfigurationValue> getConfigurationsEnv(String key, List<ConfigurationValue> defaultValue) {
        return Optional.ofNullable(System.getenv(key))
                .map(value -> Arrays.stream(value.split(","))
                        .map(String::trim)
                        .map(ConfigFactory::parseConfigurationValue)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()))
                .orElse(defaultValue);
    }

    // A QASE_* system property wins over its dotted alias.
    private static String property(String key) {
        String value = System.getProperty(key);
        if (value != null) {
            return value;
        }
        for (String alias : PROPERTY_ALIASES.getOrDefault(key, new String[0])) {
            value = System.getProperty(alias);
            if (value != null) {
                return value;
            }
        }
        return null;
    }

    private static String getProperty(String key, String defaultValue) {
        return Optional.ofNullable(property(key)).orElse(defaultValue);
    }

    private static String[] getPropertyArray(String key, String[] defaultValue) {
        return Optional.ofNullable(property(key))
                .map(value -> Arrays.stream(value.split(","))
                        .map(String::trim)
                        .toArray(String[]::new))
                .orElse(defaultValue);
    }

    private static boolean getBooleanProperty(String key, boolean defaultValue) {
        return Optional.ofNullable(property(key)).map(Boolean::parseBoolean).orElse(defaultValue);
    }

    private static int getIntProperty(String key, int defaultValue) {
        String value = property(key);
        if (value == null) {
            return defaultValue;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException e) {
            logger.warn("Invalid integer value '%s' for parameter '%s'. Using default: %d", value, key, defaultValue);
            return defaultValue;
        }
    }

    private static List<ConfigurationValue> getConfigurationsProperty(String key,
            List<ConfigurationValue> defaultValue) {
        return Optional.ofNullable(property(key))
                .map(value -> Arrays.stream(value.split(","))
                        .map(String::trim)
                        .map(ConfigFactory::parseConfigurationValue)
                        .filter(Objects::nonNull)
                        .collect(Collectors.toList()))
                .orElse(defaultValue);
    }

    private static ConfigurationValue parseConfigurationValue(String configString) {
        if (configString == null || configString.trim().isEmpty()) {
            return null;
        }

        String[] parts = configString.split("=", 2);
        if (parts.length != 2) {
            return null;
        }

        return new ConfigurationValue(parts[0].trim(), parts[1].trim());
    }

    private static TestOpsExternalLinkType getExternalLinkEnv(String typeKey, String linkKey, TestOpsExternalLinkType defaultValue) {
        String typeValue = System.getenv(typeKey);
        String linkValue = System.getenv(linkKey);
        
        if (typeValue == null || linkValue == null) {
            return defaultValue;
        }
        
        try {
            return new TestOpsExternalLinkType(ExternalLinkType.fromValue(typeValue), linkValue);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid external link type: %s", typeValue);
            return defaultValue;
        }
    }

    private static TestOpsExternalLinkType getExternalLinkProperty(String typeKey, String linkKey, TestOpsExternalLinkType defaultValue) {
        String typeValue = property(typeKey);
        String linkValue = property(linkKey);
        
        if (typeValue == null || linkValue == null) {
            return defaultValue;
        }
        
        try {
            return new TestOpsExternalLinkType(ExternalLinkType.fromValue(typeValue), linkValue);
        } catch (IllegalArgumentException e) {
            logger.error("Invalid external link type: %s", typeValue);
            return defaultValue;
        }
    }

    private static void applyJsonConfig(QaseConfig qaseConfig, JSONObject fileConfig) {
        if (fileConfig.has("mode")) {
            qaseConfig.setMode(fileConfig.getString("mode"));
        }

        if (fileConfig.has("fallback")) {
            qaseConfig.setFallback(fileConfig.getString("fallback"));
        }

        if (fileConfig.has("environment")) {
            qaseConfig.environment = fileConfig.getString("environment");
        }

        if (fileConfig.has("rootSuite")) {
            qaseConfig.rootSuite = fileConfig.getString("rootSuite");
        }

        if (fileConfig.has("debug")) {
            qaseConfig.debug = fileConfig.getBoolean("debug");
        }

        if (fileConfig.has("logging")) {
            JSONObject loggingObj = fileConfig.getJSONObject("logging");
            
            if (loggingObj.has("console")) {
                qaseConfig.logging.console = loggingObj.getBoolean("console");
            }
            
            if (loggingObj.has("file")) {
                qaseConfig.logging.file = loggingObj.getBoolean("file");
            }
        }

        if (fileConfig.has("statusMapping")) {
            JSONObject statusMappingObj = fileConfig.getJSONObject("statusMapping");
            Map<String, String> statusMapping = new HashMap<>();
            for (String key : statusMappingObj.keySet()) {
                statusMapping.put(key.toLowerCase(), statusMappingObj.getString(key).toLowerCase());
            }
            qaseConfig.setStatusMapping(statusMapping);
        }

        if (fileConfig.has("testops")) {
            JSONObject testOps = fileConfig.getJSONObject("testops");

            if (testOps.has("project")) {
                qaseConfig.testops.project = testOps.getString("project");
            }

            if (testOps.has("defect")) {
                qaseConfig.testops.defect = testOps.getBoolean("defect");
            }

            if (testOps.has("api")) {
                JSONObject api = testOps.getJSONObject("api");

                if (api.has("token")) {
                    qaseConfig.testops.api.token = api.getString("token");
                }

                if (api.has("host")) {
                    qaseConfig.testops.api.host = api.getString("host");
                }

                if (api.has("timeoutSeconds")) {
                    qaseConfig.testops.api.timeoutSeconds = api.getInt("timeoutSeconds");
                }
            }

            if (testOps.has("configurations")) {
                applyJsonConfigurations(qaseConfig, testOps.getJSONObject("configurations"));
            }

            if (testOps.has("run")) {
                JSONObject run = testOps.getJSONObject("run");

                if (run.has("title")) {
                    qaseConfig.testops.run.title = run.getString("title");
                }

                if (run.has("description")) {
                    qaseConfig.testops.run.description = run.getString("description");
                }

                if (run.has("id")) {
                    qaseConfig.testops.run.id = run.getInt("id");
                }

                if (run.has("complete")) {
                    qaseConfig.testops.run.complete = run.getBoolean("complete");
                }

                if (run.has("tags")) {
                    JSONArray tagsArray = run.getJSONArray("tags");
                    String[] tags = new String[tagsArray.length()];
                    for (int i = 0; i < tagsArray.length(); i++) {
                        tags[i] = tagsArray.getString(i);
                    }
                    qaseConfig.testops.run.tags = tags;
                }

                // The documented location; `testops.configurations` is kept for existing configs.
                if (run.has("configurations")) {
                    applyJsonConfigurations(qaseConfig, run.getJSONObject("configurations"));
                }

                if (run.has("externalLink")) {
                    JSONObject externalLinkObj = run.getJSONObject("externalLink");
                    TestOpsExternalLinkType externalLink = new TestOpsExternalLinkType();
                    if (externalLinkObj.has("type")) {
                        externalLink.setType(ExternalLinkType.fromValue(externalLinkObj.getString("type")));
                    }
                    if (externalLinkObj.has("link")) {
                        externalLink.setLink(externalLinkObj.getString("link"));
                    }
                    qaseConfig.testops.run.externalLink = externalLink;
                }
            }

            if (testOps.has("showPublicReportLink")) {
                qaseConfig.testops.showPublicReportLink = testOps.getBoolean("showPublicReportLink");
            }

            if (testOps.has("plan")) {
                JSONObject plan = testOps.getJSONObject("plan");

                if (plan.has("id")) {
                    qaseConfig.testops.plan.id = plan.getInt("id");
                }
            }

            if (testOps.has("batch")) {
                JSONObject batch = testOps.getJSONObject("batch");

                if (batch.has("size")) {
                    qaseConfig.testops.batch.setSize(batch.getInt("size"));
                }

                if (batch.has("uploadTimeout")) {
                    qaseConfig.testops.batch.setUploadTimeout(batch.getInt("uploadTimeout"));
                }

                if (batch.has("uploadThreads")) {
                    qaseConfig.testops.batch.setUploadThreads(batch.getInt("uploadThreads"));
                }
            }

            if (testOps.has("statusFilter")) {
                qaseConfig.testops.statusFilter.clear();
                JSONArray statusFilterArray = testOps.getJSONArray("statusFilter");
                for (int i = 0; i < statusFilterArray.length(); i++) {
                    qaseConfig.testops.statusFilter.add(statusFilterArray.getString(i));
                }
            }
        }

        if (fileConfig.has("report")) {
            JSONObject report = fileConfig.getJSONObject("report");

            if (report.has("driver")) {
                qaseConfig.report.setDriver(report.getString("driver"));
            }

            if (report.has("connection")) {
                JSONObject connection = report.getJSONObject("connection");

                if (connection.has("local")) {
                    JSONObject local = connection.getJSONObject("local");

                    if (local.has("format")) {
                        qaseConfig.report.connection.local.setFormat(local.getString("format"));
                    }

                    if (local.has("path")) {
                        qaseConfig.report.connection.local.path = local.getString("path");
                    }
                }
            }
        }
    }

    private static void applyJsonConfigurations(QaseConfig qaseConfig, JSONObject configurationsObj) {
        if (configurationsObj.has("createIfNotExists")) {
            qaseConfig.testops.configurations
                    .setCreateIfNotExists(configurationsObj.getBoolean("createIfNotExists"));
        }

        if (configurationsObj.has("values")) {
            qaseConfig.testops.configurations.getValues().clear();
            JSONArray valuesArray = configurationsObj.getJSONArray("values");
            for (int i = 0; i < valuesArray.length(); i++) {
                JSONObject valueObj = valuesArray.getJSONObject(i);
                ConfigurationValue configValue = new ConfigurationValue();
                if (valueObj.has("name")) {
                    configValue.setName(valueObj.getString("name"));
                }
                if (valueObj.has("value")) {
                    configValue.setValue(valueObj.getString("value"));
                }
                qaseConfig.testops.configurations.getValues().add(configValue);
            }
        }
    }
}
