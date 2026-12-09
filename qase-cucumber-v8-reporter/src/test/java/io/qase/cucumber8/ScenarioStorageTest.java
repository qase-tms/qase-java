package io.qase.cucumber8;

import io.cucumber.messages.types.Scenario;
import io.cucumber.plugin.event.TestSourceRead;
import org.junit.jupiter.api.Test;

import java.net.URI;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class ScenarioStorageTest {
    private static final URI URI_ = URI.create("classpath:features/sample.feature");
    private static final String SOURCE = String.join("\n",
            "Feature: Sample",                   // 1
            "",                                  // 2
            "  Scenario: Plain",                 // 3
            "    Given a step",                  // 4
            "",                                  // 5
            "  Rule: Some rule",                 // 6
            "    Scenario Outline: Outline",     // 7
            "      Given <value>",               // 8
            "      Examples:",                   // 9
            "        | value |",                 // 10
            "        | one   |",                 // 11
            "        | two   |");                // 12

    private final ScenarioStorage storage = new ScenarioStorage();

    ScenarioStorageTest() {
        storage.addScenarioEvent(URI_, new TestSourceRead(Instant.now(), URI_, SOURCE));
    }

    @Test
    void findsScenarioByItsLine() {
        assertEquals("Plain", scenarioAt(3).getName());
    }

    @Test
    void findsScenarioByStepLine() {
        assertEquals("Plain", scenarioAt(4).getName());
    }

    @Test
    void findsOutlineByExamplesRowInsideRule() {
        Scenario outline = scenarioAt(12);
        assertEquals("Outline", outline.getName());
        assertEquals(2, outline.getExamples().get(0).getTableBody().size());
    }

    @Test
    void returnsNullForUnknownSource() {
        assertNull(storage.getCucumberNode(URI.create("classpath:missing.feature"), 3));
    }

    private Scenario scenarioAt(int line) {
        return ScenarioStorage.getScenarioDefinition(storage.getCucumberNode(URI_, line));
    }
}
