package io.qase.commons.utils;

import org.junit.jupiter.api.Test;

import java.util.Collections;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * Non-string JSON values in @QaseFields used to land as Double/Boolean in a Map<String, String>
 * and fail with ClassCastException when the result was converted for upload.
 */
class CucumberUtilsFieldsTest {

    private static Map<String, String> fields(String tag) {
        return CucumberUtils.getCaseFields(Collections.singletonList(tag));
    }

    @Test
    void numericValueBecomesItsStringForm() {
        Object value = fields("@QaseFields={'priority':1}").get("priority");

        assertEquals("1", value);
    }

    @Test
    void decimalValueKeepsItsFraction() {
        Object value = fields("@QaseFields={'weight':1.5}").get("weight");

        assertEquals("1.5", value);
    }

    @Test
    void booleanValueBecomesItsStringForm() {
        Object value = fields("@QaseFields={'muted':true}").get("muted");

        assertEquals("true", value);
    }

    @Test
    void stringValueIsUnchanged() {
        Object value = fields("@QaseFields={'severity':'critical'}").get("severity");

        assertEquals("critical", value);
    }

    @Test
    void everyValueIsAString() {
        Map<String, String> result = fields("@QaseFields={'priority':2,'muted':false,'layer':'api'}");

        for (Object value : result.values()) {
            assertTrue(value instanceof String, "Expected a String value, got " + value.getClass());
        }
    }

    @Test
    void malformedJsonGivesNoFields() {
        assertTrue(fields("@QaseFields={'priority':").isEmpty());
    }
}
