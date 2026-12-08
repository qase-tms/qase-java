package io.qase.commons.utils;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class CucumberAttachmentNameTest {

    @Test
    void givenNameIsKept() {
        assertEquals("page.html", CucumberUtils.attachmentName("page.html", "image/png"));
    }

    @Test
    void knownMediaTypeGivesTheExtension() {
        assertEquals("attachment.png", CucumberUtils.attachmentName(null, "image/png"));
        assertEquals("attachment.txt", CucumberUtils.attachmentName(" ", "text/plain;charset=UTF-8"));
    }

    @Test
    void unknownMediaTypeGivesPlainName() {
        assertEquals("attachment", CucumberUtils.attachmentName(null, "application/x-custom"));
        assertEquals("attachment", CucumberUtils.attachmentName(null, null));
    }
}
