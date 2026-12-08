package io.qase.commons.utils;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonSyntaxException;
import com.google.gson.reflect.TypeToken;
import io.qase.commons.logger.Logger;

import java.net.URI;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.Stream;


public final class CucumberUtils {
    private static final Logger logger = Logger.getInstance();
    private static final List<String> CASE_TAGS = Collections.unmodifiableList(Arrays.asList("@caseid", "@tmslink", "@qaseid", "@qaseids"));
    private static final String QASE_TITLE = "@QaseTitle";
    private static final String QASE_IGNORE = "@QaseIgnore";
    private static final String QASE_FIELDS = "@QaseFields";
    private static final String QASE_SUITE = "@QaseSuite";
    private static final String QASE_TAGS = "@QaseTags";
    private static final String DELIMITER = "=";

    private CucumberUtils() throws IllegalAccessException {
        throw new IllegalAccessException("Utility class");
    }

    public static List<Long> getCaseIds(List<String> tags) {
        List<Long> ids = tags.stream()
                .map(tag -> tag.split(DELIMITER))
                .filter(split -> CASE_TAGS.contains(split[0].toLowerCase()) && split.length == 2)
                .flatMap(split -> {
                    if (split[0].equalsIgnoreCase("@qaseids")) {
                        return Arrays.stream(split[1].split(","))
                                .map(String::trim)
                                .filter(id -> id.matches("\\d+") || id.matches("\\D+-\\d+"))
                                .map(id -> Long.valueOf(id.replaceAll("\\D+", "")));
                    } else {
                        if (split[1].matches("\\d+") || split[1].matches("\\D+-\\d+")) {
                            return Stream.of(Long.valueOf(split[1].replaceAll("\\D+", "")));
                        }
                        return Stream.empty();
                    }
                })
                .collect(Collectors.toList());

        if (ids.isEmpty()) {
            return null;
        }

        List<Long> filtered = new ArrayList<>(ids.size());
        boolean droppedAny = false;
        for (Long id : ids) {
            if (id != null && id > 0) {
                filtered.add(id);
            } else {
                droppedAny = true;
            }
        }
        if (droppedAny) {
            logger.warn("Ignoring non-positive Qase case id(s) in Cucumber tags: %s. Qase TestOps requires positive integer ids; the scenario will be uploaded as untagged if no valid id remains.",
                    ids);
        }
        return filtered.isEmpty() ? null : filtered;
    }

    public static String getCaseTitle(List<String> tags) {
        return tags.stream()
                .map(tag -> tag.split(DELIMITER))
                .filter(split -> QASE_TITLE.equalsIgnoreCase(split[0]) && split.length == 2)
                .map(split -> split[1])
                .findFirst()
                .orElse(null);
    }

    public static String getCaseSuite(List<String> tags) {
        return tags.stream()
                .map(tag -> tag.split(DELIMITER))
                .filter(split -> QASE_SUITE.equalsIgnoreCase(split[0]) && split.length == 2)
                .map(split -> split[1])
                .findFirst()
                .orElse(null);
    }

    public static boolean getCaseIgnore(List<String> tags) {
        return tags.stream()
                .anyMatch(tag -> tag.split(DELIMITER)[0].equalsIgnoreCase(QASE_IGNORE));
    }

    public static Map<String, String> getCaseFields(List<String> tags) {
        return tags.stream()
                .map(tag -> tag.split(DELIMITER))
                .filter(split -> QASE_FIELDS.equalsIgnoreCase(split[0]) && split.length == 2)
                .map(split -> parseFields(split[1]))
                .findFirst()
                .orElse(new HashMap<>());
    }

    // Values are kept as strings: typed JSON values (numbers, booleans) would otherwise reach
    // the uploader as Double/Boolean and fail it with a ClassCastException.
    private static Map<String, String> parseFields(String json) {
        Map<String, String> fields = new HashMap<>();
        try {
            JsonObject object = JsonParser.parseString(json.replaceAll("'", "\"")).getAsJsonObject();
            for (Map.Entry<String, JsonElement> entry : object.entrySet()) {
                JsonElement value = entry.getValue();
                if (value.isJsonNull()) {
                    continue;
                }
                fields.put(entry.getKey(), value.isJsonPrimitive() ? value.getAsString() : value.toString());
            }
        } catch (JsonSyntaxException | IllegalStateException e) {
            return new HashMap<>();
        }
        return fields;
    }

    public static List<String> getCaseTags(List<String> tags) {
        return tags.stream()
                .map(tag -> tag.split(DELIMITER, 2))
                .filter(split -> QASE_TAGS.equalsIgnoreCase(split[0]) && split.length == 2)
                .flatMap(split -> Arrays.stream(split[1].split(","))
                        .map(String::trim)
                        .filter(s -> !s.isEmpty()))
                .collect(Collectors.toList());
    }

    public static int getHash(URI uri, Long line) {
        return (uri.toString() + line).hashCode();
    }

    public static  String formatTable(List<List<String>> tableData) {
        if (tableData == null || tableData.isEmpty()) {
            return "";
        }

        StringBuilder result = new StringBuilder();

        int[] maxWidths = new int[tableData.get(0).size()];

        for (List<String> row : tableData) {
            for (int i = 0; i < row.size(); i++) {
                int cellLength = row.get(i).length();
                if (cellLength > maxWidths[i]) {
                    maxWidths[i] = cellLength;
                }
            }
        }

        for (List<String> row : tableData) {
            result.append("| ");
            for (int i = 0; i < row.size(); i++) {
                String cellValue = row.get(i);
                result.append(cellValue);

                int padding = maxWidths[i] - cellValue.length() + 1;
                for (int j = 0; j < padding; j++) {
                    result.append(" ");
                }
                result.append("| ");
            }
            result.append("\n");
        }

        return result.toString().trim();
    }

    // Gherkin keywords carry their trailing space ("Given "), so joining with another space doubled it.
    public static String formatStepText(String keyword, String text) {
        return keyword.trim() + " " + text;
    }

    private static final Map<String, String> EXTENSIONS = new HashMap<>();

    static {
        EXTENSIONS.put("image/png", "png");
        EXTENSIONS.put("image/jpeg", "jpg");
        EXTENSIONS.put("image/gif", "gif");
        EXTENSIONS.put("image/svg+xml", "svg");
        EXTENSIONS.put("image/webp", "webp");
        EXTENSIONS.put("text/plain", "txt");
        EXTENSIONS.put("text/html", "html");
        EXTENSIONS.put("text/csv", "csv");
        EXTENSIONS.put("text/xml", "xml");
        EXTENSIONS.put("application/xml", "xml");
        EXTENSIONS.put("application/json", "json");
        EXTENSIONS.put("application/pdf", "pdf");
        EXTENSIONS.put("video/mp4", "mp4");
        EXTENSIONS.put("video/webm", "webm");
    }

    /**
     * Name for an attachment from {@code scenario.attach}. Cucumber's name is optional, and
     * Qase infers the file type from the extension, so a nameless attachment gets one from its media type.
     */
    public static String attachmentName(String name, String mediaType) {
        if (name != null && !name.trim().isEmpty()) {
            return name;
        }
        String type = mediaType == null ? "" : mediaType.split(";")[0].trim().toLowerCase(Locale.ROOT);
        String extension = EXTENSIONS.get(type);
        return extension == null ? "attachment" : "attachment." + extension;
    }
}

