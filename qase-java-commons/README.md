# Qase Java Commons

This module is an SDK for developing test reporters for Qase TMS.
It's using `qase-api-client` as an API client, and all Qase reporters are, in turn,
using this package.
You should use it if you're developing your own test reporter for a special-purpose framework.

To report results from tests using a popular framework or test runner,
don't install this module directly and
use the corresponding reporter module instead:

* [TestNG](https://github.com/qase-tms/qase-java/tree/main/qase-testng-reporter#readme)
* [Junit4](https://github.com/qase-tms/qase-java/tree/main/qase-junit4-reporter#readme)
* [Junit5](https://github.com/qase-tms/qase-java/tree/main/qase-junit5-reporter#readme)
* [Cucumber3](https://github.com/qase-tms/qase-java/tree/main/qase-cucumber-v3-reporter#readme)
* [Cucumber4](https://github.com/qase-tms/qase-java/tree/main/qase-cucumber-v4-reporter#readme)
* [Cucumber5](https://github.com/qase-tms/qase-java/tree/main/qase-cucumber-v5-reporter#readme)
* [Cucumber6](https://github.com/qase-tms/qase-java/tree/main/qase-cucumber-v6-reporter#readme)
* [Cucumber7](https://github.com/qase-tms/qase-java/tree/main/qase-cucumber-v7-reporter#readme)
* [Cucumber8](https://github.com/qase-tms/qase-java/tree/main/qase-cucumber-v8-reporter#readme)

## Configuration

Qase Java Reporters can be configured in multiple ways:

- using a config file `qase.config.json`
- using environment variables
- using JVM system properties: either the environment variable name (`-DQASE_TESTOPS_PROJECT=DEMO`) or the config file key prefixed with `qase.` (`-Dqase.testops.project=DEMO`)

Environment variables override the config file, and system properties override both.

All configuration options are listed in the table below:

| Description                                                                                                                | Config file                | Environment variable            | CLI option                      | Default value                           | Required | Possible values            |
|----------------------------------------------------------------------------------------------------------------------------|----------------------------|---------------------------------|---------------------------------|-----------------------------------------|----------|----------------------------|
| **Common**                                                                                                                 |                            |                                 |                                 |                                         |          |                            |
| Mode of reporter                                                                                                           | `mode`                     | `QASE_MODE`                     | `QASE_MODE`                     | `off`                                   | No       | `testops`, `report`, `off` |
| Fallback mode of reporter                                                                                                  | `fallback`                 | `QASE_FALLBACK`                 | `QASE_FALLBACK`                 | `off`                                   | No       | `testops`, `report`, `off` |
| Environment                                                                                                                | `environment`              | `QASE_ENVIRONMENT`              | `QASE_ENVIRONMENT`              | undefined                               | No       | Any string                 |
| Root suite                                                                                                                 | `rootSuite`                | `QASE_ROOT_SUITE`               | `QASE_ROOT_SUITE`               | undefined                               | No       | Any string                 |
| Enable debug logs                                                                                                          | `debug`                    | `QASE_DEBUG`                    | `QASE_DEBUG`                    | `False`                                 | No       | `True`, `False`            |
| Map statuses before sending, `from=to` pairs: `invalid=failed,skipped=passed`                                              | `statusMapping` (object)   | `QASE_STATUS_MAPPING`           | `QASE_STATUS_MAPPING`           | undefined                               | No       | `passed`, `failed`, `skipped`, `blocked`, `invalid` |
| **Logging configuration**                                                                                                  |                            |                                 |                                 |                                         |          |                            |
| Enable console output                                                                                                      | `logging.console`          | `QASE_LOGGING_CONSOLE`          | `QASE_LOGGING_CONSOLE`          | `True`                                  | No       | `True`, `False`            |
| Enable file output                                                                                                         | `logging.file`             | `QASE_LOGGING_FILE`             | `QASE_LOGGING_FILE`             | `False` (or `True` when `debug=true`)   | No       | `True`, `False`            |
| **Qase Report configuration**                                                                                              |                            |                                 |                                 |                                         |          |                            |
| Driver used for report mode                                                                                                | `report.driver`            | `QASE_REPORT_DRIVER`            | `QASE_REPORT_DRIVER`            | `local`                                 | No       | `local`                    |
| Path to save the report                                                                                                    | `report.connection.local.path` | `QASE_REPORT_CONNECTION_PATH`   | `QASE_REPORT_CONNECTION_PATH`   | `./build/qase-report`                   |          |                            |
| Local report format                                                                                                        | `report.connection.local.format` | `QASE_REPORT_CONNECTION_FORMAT` | `QASE_REPORT_CONNECTION_FORMAT` | `json`                                  |          | `json`, `jsonp`            |
| **Qase TestOps configuration**                                                                                             |                            |                                 |                                 |                                         |          |                            |
| Token for [API access](https://developers.qase.io/#authentication)                                                         | `testops.api.token`        | `QASE_TESTOPS_API_TOKEN`        | `QASE_TESTOPS_API_TOKEN`        | undefined                               | Yes      | Any string                 |
| Qase API host. `qase.io` is the US cluster; set `eu.qase.io` if your workspace is on the EU cluster (you open Qase at `app-eu.qase.io`). For enterprise users, specify address: `example.qase.io`                                          | `testops.api.host`         | `QASE_TESTOPS_API_HOST`         | `QASE_TESTOPS_API_HOST`         | `qase.io`                               | Yes, on the EU cluster | Any string                 |
| HTTP connect/read/write timeout in seconds (0 = OkHttp default 10s)                                                        | `testops.api.timeoutSeconds` | `QASE_TESTOPS_API_TIMEOUT_SECONDS` | `QASE_TESTOPS_API_TIMEOUT_SECONDS` | `0`                                | No       | Any non-negative integer   |
| Code of your project, which you can take from the URL: `https://app.qase.io/project/DEMOTR` - `DEMOTR` is the project code | `testops.project`          | `QASE_TESTOPS_PROJECT`          | `QASE_TESTOPS_PROJECT`          | undefined                               | Yes      | Any string                 |
| Qase test run ID                                                                                                           | `testops.run.id`           | `QASE_TESTOPS_RUN_ID`           | `QASE_TESTOPS_RUN_ID`           | undefined                               | No       | Any integer                |
| Qase test run title                                                                                                        | `testops.run.title`        | `QASE_TESTOPS_RUN_TITLE`        | `QASE_TESTOPS_RUN_TITLE`        | `Automated run <Current date and time>` | No       | Any string                 |
| Qase test run description                                                                                                  | `testops.run.description`  | `QASE_TESTOPS_RUN_DESCRIPTION`  | `QASE_TESTOPS_RUN_DESCRIPTION`  | `<Framework name> automated run`        | No       | Any string                 |
| Qase test run complete                                                                                                     | `testops.run.complete`     | `QASE_TESTOPS_RUN_COMPLETE`     | `QASE_TESTOPS_RUN_COMPLETE`     | `True`                                  |          | `True`, `False`            |
| Qase test run tags                                                                                                         | `testops.run.tags`         | `QASE_TESTOPS_RUN_TAGS`         | `QASE_TESTOPS_RUN_TAGS`         | undefined                               | No       | Comma-separated strings    |
| External link type for test run                                                                                          | `testops.run.externalLink.type` | `QASE_TESTOPS_RUN_EXTERNAL_LINK_TYPE` | `QASE_TESTOPS_RUN_EXTERNAL_LINK_TYPE` | `null` | No       | `jiraCloud`, `jiraServer` |
| External link URL for test run                                                                                           | `testops.run.externalLink.link` | `QASE_TESTOPS_RUN_EXTERNAL_LINK` | `QASE_TESTOPS_RUN_EXTERNAL_LINK` | `null` | No       | Any valid URL |
| Enable public report link generation                                                                                     | `testops.showPublicReportLink` | `QASE_TESTOPS_SHOW_PUBLIC_REPORT_LINK` | `QASE_TESTOPS_SHOW_PUBLIC_REPORT_LINK` | `False` | No       | `True`, `False` |
| Qase test run configurations                                                                                               | `testops.run.configurations` | `QASE_TESTOPS_RUN_CONFIGURATIONS` | `QASE_TESTOPS_RUN_CONFIGURATIONS` | undefined                               | No       | Comma-separated key=value pairs |
| Qase test run configurations create if not exists                                                                         | `testops.run.configurations.createIfNotExists` | `QASE_TESTOPS_CONFIGURATIONS_CREATE_IF_NOT_EXISTS` | `QASE_TESTOPS_CONFIGURATIONS_CREATE_IF_NOT_EXISTS` | `False`                                 | No       | `True`, `False`            |
| Qase test plan ID                                                                                                          | `testops.plan.id`          | `QASE_TESTOPS_PLAN_ID`          | `QASE_TESTOPS_PLAN_ID`          | undefined                               | No       | Any integer                |
| Size of batch for sending test results                                                                                     | `testops.batch.size`       | `QASE_TESTOPS_BATCH_SIZE`       | `QASE_TESTOPS_BATCH_SIZE`       | `200`                                   | No       | `1`–`200`                  |
| Attachment upload timeout in seconds (minimum; scales up with attachment size at 1 MB/s)                                   | `testops.batch.uploadTimeout` | `QASE_TESTOPS_BATCH_UPLOAD_TIMEOUT` | `QASE_TESTOPS_BATCH_UPLOAD_TIMEOUT` | `300`                          | No       | Any positive integer       |
| Number of threads for parallel attachment upload                                                                           | `testops.batch.uploadThreads` | `QASE_TESTOPS_BATCH_UPLOAD_THREADS` | `QASE_TESTOPS_BATCH_UPLOAD_THREADS` | `4`                            | No       | `1`–`32`                   |
| Enable defects for failed test cases                                                                                       | `testops.defect`           | `QASE_TESTOPS_DEFECT`           | `QASE_TESTOPS_DEFECT`           | `False`                                 | No       | `True`, `False`            |
| Filter test results by status (exclude specified statuses)                                                                | `testops.statusFilter`     | `QASE_TESTOPS_STATUS_FILTER`    | `QASE_TESTOPS_STATUS_FILTER`    | `[]`                                    | No       | Comma-separated status names |

### Example `qase.config.json` config:

```json
{
  "mode": "testops",
  "fallback": "report",
  "debug": false,
  "environment": "local",
  "logging": {
    "console": true,
    "file": false
  },
  "report": {
    "driver": "local",
    "connection": {
      "local": {
        "path": "./build/qase-report",
        "format": "json"
      }
    }
  },
  "testops": {
    "api": {
      "token": "<token>",
      "host": "qase.io"
    },
    "showPublicReportLink": true,
    "run": {
      "title": "Regress run",
      "description": "Regress run description",
      "complete": true,
      "tags": [
        "tag1",
        "tag2"
      ],
      "configurations": {
        "values": [
          {
            "name": "browser",
            "value": "chrome"
          },
          {
            "name": "environment",
            "value": "staging"
          }
        ],
        "createIfNotExists": true
      },
      "externalLink": {
        "type": "jiraCloud",
        "link": "PROJ-123"
      }
    },
    "defect": false,
    "project": "<project_code>",
    "batch": {
      "size": 100,
      "uploadTimeout": 300,
      "uploadThreads": 4
    },
    "statusFilter": [
      "SKIPPED",
      "INVALID"
    ]
  }
}
```

## How to add an attachment for a failed test?

You need to implement the `HooksListener` interface and override the `beforeTestStop` method.

For example:

```java
import io.qase.commons.hooks.HooksListener;
import io.qase.commons.models.domain.TestResult;
import io.qase.commons.models.domain.TestResultStatus;
import io.qase.testng.Qase;
import org.openqa.selenium.OutputType;
import org.openqa.selenium.TakesScreenshot;
import org.openqa.selenium.WebDriver;

public class AttachmentManager implements HooksListener {

    @Override
    public void beforeTestStop(final TestResult result) {
        if (result.execution.status == TestResultStatus.FAILED) {
            // Add a screenshot
            Qase.attach("Failure Screenshot.png", ((TakesScreenshot) driver).getScreenshotAs(OutputType.BYTES), "image/png");
            
            // Add log file
            Qase.attach("/logs/failed.log");
            
            // Add any text
            Qase.attach("file.txt", "any text", "plain/text");
        }
    }
}
```

After that, you need to add file **io.qase.commons.hooks.HooksListener** to **resources/META-INF/services** folder:
```text
<your-package>.AttachmentManager
```

## How to set a custom status for a test result?

The Qase API supports custom statuses beyond the standard `passed`, `failed`, `blocked`, `skipped`, and `invalid`.
You can set a custom status on a test result using the `HooksListener` interface.

When `customStatus` is set on `TestResultExecution`, it takes priority over the standard `status` enum
when sending results to the Qase API.

The `execution.throwable` field contains the original exception that caused the test failure,
so you can analyze it programmatically in your hook.

### Example: setting `server_error` status for 5xx HTTP exceptions

```java
import io.qase.commons.hooks.HooksListener;
import io.qase.commons.models.domain.TestResult;
import io.qase.commons.models.domain.TestResultStatus;

public class CustomStatusHook implements HooksListener {

    @Override
    public void beforeTestStop(final TestResult result) {
        if (result.execution.status == TestResultStatus.FAILED
                && result.execution.throwable != null) {
            Throwable cause = result.execution.throwable;
            if (isServerError(cause)) {
                result.execution.customStatus = "server_error";
            }
        }
    }

    private boolean isServerError(Throwable throwable) {
        String message = throwable.getMessage();
        return message != null && message.contains("HTTP 5");
    }
}
```

Register your hook via SPI by adding a file **io.qase.commons.hooks.HooksListener** to **resources/META-INF/services** folder:
```text
<your-package>.CustomStatusHook
```
