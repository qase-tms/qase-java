package io.qase.commons;

import io.qase.commons.models.domain.Attachment;
import io.qase.commons.models.domain.TestResult;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.charset.StandardCharsets;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MethodsAttachmentNameTest {

    @BeforeEach
    void startCase() {
        CasesStorage.startCase(new TestResult());
    }

    @AfterEach
    void stopCase() {
        CasesStorage.stopCase();
    }

    @Test
    void textContentIsStagedUnderItsOriginalName() {
        Methods.addAttachment("console.log", "line", "text/plain");

        assertEquals("console.log", stagedFile().getName());
    }

    @Test
    void bytesAreStagedUnderTheirOriginalName() {
        Methods.addAttachment("page.png", "png".getBytes(StandardCharsets.UTF_8), "image/png");

        assertEquals("page.png", stagedFile().getName());
    }

    private static File stagedFile() {
        Attachment attachment = CasesStorage.getCurrentCase().attachments.get(0);
        return new File(attachment.filePath);
    }
}
