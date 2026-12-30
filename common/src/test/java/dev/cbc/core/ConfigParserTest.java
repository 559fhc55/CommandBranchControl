package dev.cbc.core;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class ConfigParserTest {
    @Test
    void parsesDefaultStyleConfigAndRule() {
        String toml = """
                [general]
                enabled = true
                console_bypass = true
                log_denials = false

                [[rules]]
                id = "deny-player-kill"
                path = ["kill"]
                minimum_permission_level = 3

                [rules.argument_matchers]
                1 = "PLAYER_NAME"
                """;
        CbcConfig config = ConfigParser.parse(toml);
        assertTrue(config.enabled());
        assertTrue(config.consoleBypass());
        assertFalse(config.logDenials());
        assertEquals(1, config.ruleSet().rules().size());
        assertEquals("deny-player-kill", config.ruleSet().rules().getFirst().id());
    }

    @Test
    void rejectsUnknownKeysAndInvalidPermissionLevels() {
        assertThrows(IllegalArgumentException.class, () -> ConfigParser.parse("""
                [general]
                unknown = true
                """));
        assertThrows(IllegalArgumentException.class, () -> ConfigParser.parse("""
                [[rules]]
                id = "bad"
                path = ["kill"]
                minimum_permission_level = 5
                """));
    }

    @Test
    void parsesNegatedArgumentMatcher() {
        CbcConfig config = ConfigParser.parse("""
                [[rules]]
                id = "not-selector"
                path = ["kill"]
                [rules.argument_matchers]
                1 = "NOT_SELECTOR"
                """);
        assertEquals(CommandRule.ArgumentMatcher.NOT_SELECTOR,
                config.ruleSet().rules().getFirst().argumentMatchers().get(1));
    }

    @Test
    void rejectsMalformedMatcherIndex() {
        assertThrows(IllegalArgumentException.class, () -> ConfigParser.parse("""
                [[rules]]
                id = "bad"
                path = ["kill"]
                [rules.argument_matchers]
                nope = "PLAYER_NAME"
                """));
    }
}
