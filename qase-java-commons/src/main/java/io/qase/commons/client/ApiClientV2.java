package io.qase.commons.client;

import io.qase.client.v2.ApiException;
import io.qase.client.v2.api.ResultsApi;
import io.qase.client.v2.models.*;
import io.qase.commons.QaseException;
import io.qase.commons.config.QaseConfig;
import io.qase.commons.logger.Logger;
import io.qase.commons.utils.RetryHelper;
import io.qase.commons.models.domain.StepResult;
import io.qase.commons.models.domain.TestResult;
import io.qase.commons.utils.ClientHeadersBuilder;

import java.util.ArrayList;
import java.util.List;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

public class ApiClientV2 implements ApiClient {
    private static final Logger logger = Logger.getInstance();

    private final QaseConfig config;
    private final ApiClientV1 apiClientV1;
    private final io.qase.client.v2.ApiClient client;
    private final String reporterName;
    private final String reporterVersion;
    private final String frameworkName;
    private final String frameworkVersion;
    private final Map<String, String> hostInfo;

    public ApiClientV2(QaseConfig config) {
        this(config, null, null, null, null, null);
    }

    public ApiClientV2(QaseConfig config, String reporterName, String reporterVersion,
                       String frameworkName, String frameworkVersion, Map<String, String> hostInfo) {
        this.config = config;
        this.reporterName = reporterName;
        this.reporterVersion = reporterVersion;
        this.frameworkName = frameworkName;
        this.frameworkVersion = frameworkVersion;
        this.hostInfo = hostInfo;
        apiClientV1 = new ApiClientV1(config);

        this.client = new io.qase.client.v2.ApiClient();

        if (config.testops.api.host.equals("qase.io")) {
            this.client.setBasePath("https://api.qase.io/v2");
        } else {
            String url = "https://api-" + config.testops.api.host + "/v2";
            this.client.setBasePath(url);
        }

        this.client.setApiKey(config.testops.api.token);

        // Set default headers X-Client and X-Platform
        setupDefaultHeaders();

        if (config.testops.api.timeoutSeconds > 0) {
            int timeoutMs = config.testops.api.timeoutSeconds * 1000;
            this.client.setConnectTimeout(timeoutMs);
            this.client.setReadTimeout(timeoutMs);
            this.client.setWriteTimeout(timeoutMs);
            logger.debug("HTTP timeout set to %ds for API v2 client", config.testops.api.timeoutSeconds);
        }
    }

    /**
     * Returns the underlying generated v2 ApiClient (used in tests to verify timeout configuration).
     */
    io.qase.client.v2.ApiClient getV2ApiClient() {
        return this.client;
    }

    /**
     * Setup default headers X-Client and X-Platform for all API requests
     */
    private void setupDefaultHeaders() {
        try {
            // Build X-Client header with reporter and framework info
            String xClientHeader = ClientHeadersBuilder.buildXClientHeader(
                reporterName, reporterVersion, frameworkName, frameworkVersion, hostInfo);
            if (xClientHeader != null && !xClientHeader.isEmpty()) {
                this.client.addDefaultHeader("X-Client", xClientHeader);
                logger.debug("Set X-Client header: %s", xClientHeader);
            }
            
            // Build X-Platform header using hostInfo passed from CoreReporterFactory
            if (hostInfo != null) {
                String xPlatformHeader = ClientHeadersBuilder.buildXPlatformHeader(hostInfo);
                if (xPlatformHeader != null && !xPlatformHeader.isEmpty()) {
                    this.client.addDefaultHeader("X-Platform", xPlatformHeader);
                    logger.debug("Set X-Platform header: %s", xPlatformHeader);
                }
            }
        } catch (Exception e) {
            logger.error("Failed to setup default headers: %s", e.getMessage());
            // Continue without headers if setup fails
        }
    }

    @Override
    public Long createTestRun() throws QaseException {
        return this.apiClientV1.createTestRun();
    }

    @Override
    public void completeTestRun(Long runId) throws QaseException {
        this.apiClientV1.completeTestRun(runId);
    }

    @Override
    public void updateExternalIssue(Long runId) throws QaseException {
        this.apiClientV1.updateExternalIssue(runId);
    }

    @Override
    public void uploadResults(Long runId, List<TestResult> results) throws QaseException {
        List<ResultCreate> models = results.stream()
                .map(this::convertResult)
                .collect(Collectors.toList());

        CreateResultsRequestV2 model = new CreateResultsRequestV2().results(models);

        if (logger.isEnabled(Logger.LogLevel.DEBUG)) {
            int totalAttachments = results.stream()
                .mapToInt(r -> r.attachments != null ? r.attachments.size() : 0)
                .sum();
            long totalBytes = results.stream()
                .flatMap(r -> r.attachments != null ? r.attachments.stream() : Stream.empty())
                .mapToLong(a -> a.sizeBytes)
                .sum();
            logger.debug("Uploading batch: %d results, %d attachments, %.1f MB",
                results.size(), totalAttachments, totalBytes / (1024.0 * 1024.0));
        }

        try {
            RetryHelper.retry(() -> {
                new ResultsApi(client)
                        .createResultsV2(this.config.testops.project,
                                runId,
                                model);
            }, "upload results");
            logger.info("Results uploaded successfully: %d results", results.size());
        } catch (Exception e) {
            throw wrapException("upload test results", e);
        }
    }

    private QaseException wrapException(String action, Exception e) {
        if (e instanceof QaseException) {
            return (QaseException) e;
        }
        if (e instanceof ApiException) {
            ApiException ae = (ApiException) e;
            return new QaseException(String.format("Failed to %s: code=%d, message=%s, body=%s",
                    action, ae.getCode(), ae.getMessage(), ae.getResponseBody()), e);
        }
        return new QaseException("Failed to " + action + ": " + e.getMessage(), e);
    }

    @Override
    public List<Long> getTestCaseIdsForExecution() throws QaseException {
        return this.apiClientV1.getTestCaseIdsForExecution();
    }

    @Override
    public String enablePublicReport(Long runId) throws QaseException {
        return this.apiClientV1.enablePublicReport(runId);
    }

    private ResultCreate convertResult(TestResult result) {
        List<String> attachments = this.apiClientV1.uploadAttachments(result.attachments);

        List<ResultStep> steps = result.steps.stream()
                .map(this::convertStepResult).collect(Collectors.toList());

        ResultExecution execution = new ResultExecution()
                .status(result.execution.customStatus != null
                        ? result.execution.customStatus
                        : result.execution.status.toString().toLowerCase())
                .startTime(result.execution.startTime / 1000.0)
                .endTime(result.execution.endTime / 1000.0)
                .duration(result.execution.duration.longValue())
                .stacktrace(result.execution.stacktrace)
                .thread(result.execution.thread);

        List<RelationSuiteItem> data = new ArrayList<>();
        result.relations.suite.data.forEach(suiteData -> {
            RelationSuiteItem item = new RelationSuiteItem()
                    .title(suiteData.title);
            data.add(item);
        });
        RelationSuite suite = new RelationSuite().data(data);
        ResultRelations relations = new ResultRelations().suite(suite);

        List<String> allTags = new ArrayList<>(result.tags);

        ResultCreateFields fields = new ResultCreateFields();
        for (String key : result.fields.keySet()) {
            switch (key) {
                case "author":
                    fields.setAuthor(result.fields.get(key));
                    break;
                case "description":
                    fields.setDescription(result.fields.get(key));
                    break;
                case "preconditions":
                    fields.setPreconditions(result.fields.get(key));
                    break;
                case "postconditions":
                    fields.setPostconditions(result.fields.get(key));
                    break;
                case "layer":
                    fields.setLayer(result.fields.get(key));
                    break;
                case "severity":
                    fields.setSeverity(result.fields.get(key));
                    break;
                case "priority":
                    fields.setPriority(result.fields.get(key));
                    break;
                case "behavior":
                    fields.setBehavior(result.fields.get(key));
                    break;
                case "type":
                    fields.setType(result.fields.get(key));
                    break;
                case "muted":
                    fields.setMuted(result.fields.get(key));
                    break;
                case "isFlaky":
                    fields.setIsFlaky(result.fields.get(key));
                    break;
                case "tags":
                    String fieldTags = result.fields.get(key);
                    if (fieldTags != null && !fieldTags.isEmpty()) {
                        for (String t : fieldTags.split(",")) {
                            String trimmed = t.trim();
                            if (!trimmed.isEmpty()) {
                                allTags.add(trimmed);
                            }
                        }
                    }
                    break;
                default:
                    fields.putAdditionalProperty(key, result.fields.get(key));
            }
        }

        if (!allTags.isEmpty()) {
            fields.setTags(allTags.stream().distinct().collect(Collectors.joining(",")));
        }

        return new ResultCreate()
                .id(result.id)
                .title(result.title)
                .testopsIds(result.testopsIds)
                .signature(result.signature)
                .execution(execution)
                .fields(fields)
                .attachments(attachments)
                .steps(steps)
                .stepsType(ResultStepsType.CLASSIC)
                .params(sanitizeParams(result.params))
                .paramGroups(result.paramGroups)
                .relations(relations)
                .message(result.message)
                .defect(this.config.testops.defect);
    }

    private Map<String, String> sanitizeParams(Map<String, String> params) {
        if (params == null) {
            return null;
        }
        Map<String, String> sanitized = new HashMap<>();
        for (Map.Entry<String, String> entry : params.entrySet()) {
            String value = entry.getValue();
            sanitized.put(entry.getKey(), (value == null || value.trim().isEmpty()) ? "empty" : value);
        }
        return sanitized;
    }

    ResultStep convertStepResult(StepResult step) {
        ResultStepData data = new ResultStepData()
                .action(step.data.action);

        if (step.data.inputData != null) {
            data.inputData(step.data.inputData);
        }

        if (step.data.expectedResult != null) {
            data.expectedResult(step.data.expectedResult);
        }

        List<String> attachments = this.apiClientV1.uploadAttachments(step.attachments);

        ResultStepExecution execution = new ResultStepExecution()
                .status(ResultStepStatus.fromValue(step.execution.status.toString().toLowerCase()))
                .startTime(step.execution.startTime / 1000.0)
                .endTime(step.execution.endTime / 1000.0)
                .duration(step.execution.duration)
                .attachments(attachments);
        if (step.throwable != null) {
            execution.comment(step.throwable.toString());
        }
        List<Object> steps = step.steps.stream()
                .map(this::convertStepResult).collect(Collectors.toList());

        return new ResultStep()
                .data(data)
                .execution(execution)
                .steps(steps);
    }
}
