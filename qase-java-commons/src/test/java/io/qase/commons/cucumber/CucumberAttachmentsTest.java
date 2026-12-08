package io.qase.commons.cucumber;

import io.qase.commons.CasesStorage;
import io.qase.commons.StepStorage;
import io.qase.commons.models.domain.Attachment;
import io.qase.commons.models.domain.StepResult;
import io.qase.commons.models.domain.StepResultStatus;
import io.qase.commons.models.domain.TestResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.*;

class CucumberAttachmentsTest {

    private final Listener listener = new Listener();

    @BeforeEach
    void startCase() {
        CasesStorage.startCase(new TestResult());
    }

    @AfterEach
    void stopCase() {
        CasesStorage.stopCase();
    }

    @Test
    void embedFromHookGoesToTheTestCase() {
        listener.onEmbed(bytes("png"), "image/png", "screenshot.png");

        Attachment attachment = CasesStorage.getCurrentCase().attachments.get(0);
        assertEquals("screenshot.png", attachment.fileName);
        assertEquals("image/png", attachment.mimeType);
    }

    @Test
    void nameIsDerivedFromMediaTypeWhenMissing() {
        listener.onEmbed(bytes("{}"), "application/json", null);

        Attachment attachment = CasesStorage.getCurrentCase().attachments.get(0);
        assertEquals("attachment.json", attachment.fileName);
        assertEquals("attachment.json", new File(attachment.filePath).getName());
    }

    @Test
    void embedDuringStepGoesToTheStep() {
        listener.onTestStepStarted(true);
        StepResult step = StepStorage.getCurrentStep();

        listener.onEmbed(bytes("text"), "text/plain", "step.txt");
        listener.onTestStepFinished(true, "Given a step", StepResultStatus.PASSED);

        assertEquals(1, step.attachments.size());
        assertTrue(CasesStorage.getCurrentCase().attachments.isEmpty());
    }

    @Test
    void logIsReportedAsTextAttachment() {
        listener.onWrite("order id 42");

        Attachment attachment = CasesStorage.getCurrentCase().attachments.get(0);
        assertEquals("log.txt", attachment.fileName);
        assertEquals("text/plain", attachment.mimeType);
    }

    @Test
    void failedStepKeepsItsError() {
        listener.onTestStepStarted(true);
        StepResult step = StepStorage.getCurrentStep();
        AssertionError error = new AssertionError("expected 1 but was 2");

        listener.onTestStepFinished(true, "Then it works", StepResultStatus.FAILED, error);

        assertSame(error, step.throwable);
    }

    private static byte[] bytes(String value) {
        return value.getBytes(StandardCharsets.UTF_8);
    }

    private static class Listener extends AbstractCucumberEventListener {
        Listener() {
            super("qase-cucumber-test", null, null);
        }
    }
}
