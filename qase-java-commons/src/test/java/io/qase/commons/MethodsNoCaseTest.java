package io.qase.commons;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.nio.file.Files;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertFalse;

/**
 * Qase.attach is called from places where no case is running: JUnit 5 @BeforeEach/@BeforeAll,
 * JUnit 4/TestNG @BeforeClass, or a test body on another thread. It must not break the user's test.
 */
class MethodsNoCaseTest {

    @BeforeEach
    void noCaseInProgress() {
        if (CasesStorage.isCaseInProgress()) {
            CasesStorage.stopCase();
        }
        assertFalse(CasesStorage.isCaseInProgress());
    }

    @Test
    void attachFileWithoutCaseDoesNotThrow() throws Exception {
        File file = Files.createTempFile("qase-no-case-", ".txt").toFile();
        file.deleteOnExit();

        assertDoesNotThrow(() -> Methods.addAttachments(file.getAbsolutePath()));
    }

    @Test
    void attachStringContentWithoutCaseDoesNotThrow() {
        assertDoesNotThrow(() -> Methods.addAttachment("log.txt", "content", "text/plain"));
    }

    @Test
    void attachByteContentWithoutCaseDoesNotThrow() {
        assertDoesNotThrow(() -> Methods.addAttachment("data.bin", new byte[]{1, 2, 3}, "application/octet-stream"));
    }
}
