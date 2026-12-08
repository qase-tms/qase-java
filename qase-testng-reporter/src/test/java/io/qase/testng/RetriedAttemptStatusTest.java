package io.qase.testng;

import io.qase.commons.models.domain.TestResultStatus;
import org.junit.jupiter.api.Test;
import org.testng.ITestResult;
import org.testng.internal.TestResult;

import static org.junit.jupiter.api.Assertions.assertEquals;

class RetriedAttemptStatusTest {

    @Test
    void retriedAttemptWithAssertionErrorIsFailed() {
        assertEquals(TestResultStatus.FAILED,
                QaseListener.skippedStatus(skipped(true, new AssertionError("expected 1 but was 2"))));
    }

    @Test
    void retriedAttemptWithOtherErrorIsInvalid() {
        assertEquals(TestResultStatus.INVALID,
                QaseListener.skippedStatus(skipped(true, new IllegalStateException("connection refused"))));
    }

    @Test
    void regularSkipStaysSkipped() {
        assertEquals(TestResultStatus.SKIPPED,
                QaseListener.skippedStatus(skipped(false, null)));
    }

    private static ITestResult skipped(boolean retried, Throwable throwable) {
        TestResult result = TestResult.newEmptyTestResult();
        result.setStatus(ITestResult.SKIP);
        result.setWasRetried(retried);
        result.setThrowable(throwable);
        return result;
    }
}
