package io.qase.commons.utils;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Stages attachment content on disk under its original name, so the upload carries that name.
 */
public final class AttachmentStaging {
    private static final String DIR_PREFIX = "qase-attachment-";

    private AttachmentStaging() {
    }

    public static File createFile(String fileName) throws IOException {
        Path dir = Files.createTempDirectory(DIR_PREFIX);
        File file = dir.resolve(safeName(fileName)).toFile();
        // deleteOnExit runs in reverse order of registration: the file goes before its directory.
        dir.toFile().deleteOnExit();
        file.deleteOnExit();
        return file;
    }

    public static void delete(File file) {
        if (file == null) {
            return;
        }
        file.delete();
        File dir = file.getParentFile();
        if (dir != null && dir.getName().startsWith(DIR_PREFIX)) {
            dir.delete();
        }
    }

    // The name goes into a multipart header: OkHttp rejects non-ASCII there, and Qase keeps spaces URL-encoded.
    static String safeName(String fileName) {
        if (fileName == null || fileName.trim().isEmpty()) {
            return "attachment";
        }
        String name = new File(fileName.trim()).getName().replaceAll("[^a-zA-Z0-9._-]", "_");
        return name.isEmpty() || name.equals(".") || name.equals("..") ? "attachment" : name;
    }
}
