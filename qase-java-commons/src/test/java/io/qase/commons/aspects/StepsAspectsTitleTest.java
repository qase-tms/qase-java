package io.qase.commons.aspects;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Argument values are substituted into @Step titles. A value with '$' or '\' used to be read
 * as a regex replacement and threw inside the user's test.
 */
class StepsAspectsTitleTest {

    @Test
    void substitutesNamedParameter() {
        String title = StepsAspects.formatTitle("Open {page}", new String[]{"page"}, new Object[]{"login"});

        assertEquals("Open login", title);
    }

    @Test
    void dollarSignInArgumentIsKeptAsIs() {
        String title = StepsAspects.formatTitle("Pay {amount}", new String[]{"amount"}, new Object[]{"$10"});

        assertEquals("Pay $10", title);
    }

    @Test
    void backslashInArgumentIsKeptAsIs() {
        String title = StepsAspects.formatTitle("Read {path}", new String[]{"path"}, new Object[]{"C:\\temp\\file.txt"});

        assertEquals("Read C:\\temp\\file.txt", title);
    }

    @Test
    void groupReferenceLikeArgumentDoesNotThrow() {
        assertDoesNotThrow(() ->
                StepsAspects.formatTitle("Match {regex}", new String[]{"regex"}, new Object[]{"$1\\d+"}));
    }

    @Test
    void parameterUsedTwiceIsReplacedEverywhere() {
        String title = StepsAspects.formatTitle("{x} and {x}", new String[]{"x"}, new Object[]{"a"});

        assertEquals("a and a", title);
    }

    @Test
    void unknownPlaceholderIsLeftUntouched() {
        String title = StepsAspects.formatTitle("Open {page}", new String[]{"other"}, new Object[]{"x"});

        assertEquals("Open {page}", title);
    }

    @Test
    void nullArgumentIsRenderedAsNull() {
        String title = StepsAspects.formatTitle("Value {v}", new String[]{"v"}, new Object[]{null});

        assertEquals("Value null", title);
    }
}
