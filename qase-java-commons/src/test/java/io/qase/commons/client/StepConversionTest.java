package io.qase.commons.client;

import io.qase.client.v2.models.ResultStep;
import io.qase.commons.config.QaseConfig;
import io.qase.commons.models.domain.StepResult;
import io.qase.commons.models.domain.StepResultStatus;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class StepConversionTest {

    private final ApiClientV2 client = new ApiClientV2(new QaseConfig());

    @Test
    void expectedResultAndInputDataAreSent() {
        StepResult step = finishedStep(StepResultStatus.PASSED);
        step.data.expectedResult = "Order is created";
        step.data.inputData = "sku=42";

        ResultStep converted = client.convertStepResult(step);

        assertEquals("Order is created", converted.getData().getExpectedResult());
        assertEquals("sku=42", converted.getData().getInputData());
        assertNull(converted.getExecution().getComment());
    }

    @Test
    void failedStepCarriesItsErrorAsComment() {
        StepResult step = finishedStep(StepResultStatus.FAILED);
        step.throwable = new AssertionError("expected 200 but was 500");

        ResultStep converted = client.convertStepResult(step);

        assertEquals("java.lang.AssertionError: expected 200 but was 500", converted.getExecution().getComment());
    }

    private static StepResult finishedStep(StepResultStatus status) {
        StepResult step = new StepResult();
        step.data.action = "Create order";
        step.execution.status = status;
        step.execution.stop();
        return step;
    }
}
