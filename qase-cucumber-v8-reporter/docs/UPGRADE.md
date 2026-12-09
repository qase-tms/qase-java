# Upgrade Guide: Cucumber 8 Reporter

This guide covers moving a project from Cucumber 7 with `qase-cucumber-v7-reporter` to Cucumber 8 with `qase-cucumber-v8-reporter`.

The Cucumber 7 reporter does not work on Cucumber 8: scenarios fail with `NoSuchMethodError: 'java.lang.Long io.cucumber.messages.types.Location.getLine()'`. Cucumber 8 needs its own reporter.

Coming from Qase Java Reporter v3 (`qase-cucumber7-jvm`)? First follow the [Cucumber 7 upgrade guide](../../qase-cucumber-v7-reporter/docs/UPGRADE.md), then the steps below.

## What Changes

| | Cucumber 7 | Cucumber 8 |
|---|---|---|
| Artifact | `io.qase:qase-cucumber-v7-reporter` | `io.qase:qase-cucumber-v8-reporter` |
| Package | `io.qase.cucumber7` | `io.qase.cucumber8` |
| Plugin class | `io.qase.cucumber7.QaseEventListener` | `io.qase.cucumber8.QaseEventListener` |
| Java | 8 or later | 17 or later |

Gherkin tags (`@QaseId`, `@QaseTitle`, `@QaseFields`, `@QaseSuite`, `@QaseTags`, `@QaseIgnore`, ...), the `Qase` methods, the configuration and the report format are the same.

## Steps

### 1. Update Java and Cucumber

Cucumber 8 requires Java 17. Set the compiler release and update Cucumber, for example through the BOM:

```xml
<properties>
    <maven.compiler.release>17</maven.compiler.release>
</properties>

<dependencyManagement>
    <dependencies>
        <dependency>
            <groupId>io.cucumber</groupId>
            <artifactId>cucumber-bom</artifactId>
            <version>8.1.0</version>
            <type>pom</type>
            <scope>import</scope>
        </dependency>
    </dependencies>
</dependencyManagement>
```

With the JUnit Platform engine, Cucumber 8 is built against JUnit 6, which also requires Java 17.

### 2. Replace the reporter dependency

**Maven:**

```xml
<dependency>
    <groupId>io.qase</groupId>
    <artifactId>qase-cucumber-v8-reporter</artifactId>
    <version>4.1.70</version>
    <scope>test</scope>
</dependency>
```

**Gradle:**

```groovy
testImplementation 'io.qase:qase-cucumber-v8-reporter:4.1.70'
```

Remove `qase-cucumber-v7-reporter`.

### 3. Update the plugin registration

Replace `io.qase.cucumber7.QaseEventListener` with `io.qase.cucumber8.QaseEventListener` wherever it is registered: `@ConfigurationParameter(key = PLUGIN_PROPERTY_NAME, ...)`, `cucumber.plugin` in `junit-platform.properties`, or `plugin` in `@CucumberOptions`.

### 4. Update imports

```java
// Before
import io.qase.cucumber7.Qase;

// After
import io.qase.cucumber8.Qase;
```

## Checklist

- [ ] Java 17 or later
- [ ] Cucumber 8.1.0 or later
- [ ] `qase-cucumber-v8-reporter` added, `qase-cucumber-v7-reporter` removed
- [ ] Plugin registered as `io.qase.cucumber8.QaseEventListener`
- [ ] `import io.qase.cucumber8.Qase` used for attachments and comments
- [ ] AspectJ agent still configured (see the [example](../../examples/cucumber8/cucumber8-maven-junit5/pom.xml))
