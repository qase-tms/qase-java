package io.qase.commons.client;

import io.qase.client.v1.api.AttachmentsApi;
import io.qase.client.v1.models.AttachmentUploadsResponse;
import io.qase.client.v1.models.Attachmentupload;
import io.qase.commons.config.QaseConfig;
import io.qase.commons.models.domain.Attachment;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import java.io.File;
import java.nio.charset.StandardCharsets;
import java.util.Collections;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

class AttachmentOriginalNameTest {

    private static class TestableApiClientV1 extends ApiClientV1 {
        private final AttachmentsApi api;

        TestableApiClientV1(QaseConfig config, AttachmentsApi api) {
            super(config);
            this.api = api;
        }

        @Override
        AttachmentsApi createAttachmentsApi() {
            return api;
        }
    }

    @Test
    void contentIsUploadedUnderItsOriginalName() throws Exception {
        assertUploadedName("report.html", "report.html", true);
    }

    @Test
    void bytesAreUploadedUnderTheirOriginalName() throws Exception {
        assertUploadedName("screenshot-1.png", "screenshot-1.png", false);
    }

    @Test
    void characterOutsideTheHeaderSafeSetIsReplaced() throws Exception {
        assertUploadedName("отчёт \"x\" (1).txt", "_______x___1_.txt", true);
    }

    @Test
    void pathInTheNameIsDropped() throws Exception {
        assertUploadedName("../../etc/passwd", "passwd", true);
    }

    @SuppressWarnings("unchecked")
    private void assertUploadedName(String fileName, String expected, boolean asText) throws Exception {
        AttachmentsApi api = mock(AttachmentsApi.class);
        AttachmentUploadsResponse response = mock(AttachmentUploadsResponse.class);
        Attachmentupload upload = new Attachmentupload();
        upload.setHash("hash");
        when(response.getResult()).thenReturn(Collections.singletonList(upload));
        ArgumentCaptor<List<File>> files = ArgumentCaptor.forClass(List.class);
        when(api.uploadAttachment(anyString(), files.capture())).thenReturn(response);

        QaseConfig config = new QaseConfig();
        config.testops.project = "TEST";
        config.testops.api.token = "token";

        Attachment attachment = new Attachment();
        attachment.fileName = fileName;
        if (asText) {
            attachment.content = "content";
        } else {
            attachment.contentBytes = "content".getBytes(StandardCharsets.UTF_8);
        }

        new TestableApiClientV1(config, api).uploadAttachments(Collections.singletonList(attachment));

        verify(api).uploadAttachment(eq("TEST"), any());
        File uploaded = files.getValue().get(0);
        assertEquals(expected, uploaded.getName());
        assertFalse(uploaded.exists(), "staged file must be removed after upload");
        assertFalse(uploaded.getParentFile().exists(), "staging directory must be removed after upload");
    }
}
