package dev.cbc.core;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;

class RuleMatcherTest {
    private CommandRule playerKillRule() {
        return new CommandRule("deny-kill-player-name", List.of("kill"), 3, true,
                Map.of(1, CommandRule.ArgumentMatcher.PLAYER_NAME));
    }

    @Test
    void blocksPlayerNameBelowConfiguredPermission() {
        assertTrue(RuleMatcher.matches(playerKillRule(), "/kill Steve", 2, false));
        assertTrue(RuleMatcher.matchesTokens(playerKillRule(), List.of("kill", "Steve"), 2, false));
    }

    @Test
    void allowsSelectorArguments() {
        assertFalse(RuleMatcher.matches(playerKillRule(), "/kill @a", 2, false));
        assertFalse(RuleMatcher.matches(playerKillRule(), "/kill @e[type=zombie]", 2, false));
        assertFalse(RuleMatcher.matches(playerKillRule(), "/kill @s", 2, false));
        assertFalse(RuleMatcher.matchesTokens(playerKillRule(), List.of("kill", "@e[type=zombie]"), 2, false));
    }

    @Test
    void allowsConfiguredPermissionAndConsole() {
        assertFalse(RuleMatcher.matches(playerKillRule(), "/kill Steve", 3, false));
        assertFalse(RuleMatcher.matches(playerKillRule(), "/kill Steve", 0, true));
    }

    @Test
    void matchesNestedCommandLiteralPathWithExplicitWildcards() {
        CommandRule nested = new CommandRule("nested",
                List.of("execute", "*", "*", "run", "kill"), 3, true, Map.of());
        assertTrue(RuleMatcher.matchesTokens(nested,
                List.of("execute", "as", "@a", "run", "kill", "Steve"), 2, false));
    }

    @Test
    void matcherConditionsAreAndedAndNegatedConditionsWork() {
        CommandRule combined = new CommandRule("combined", List.of("execute", "*", "*", "run", "kill"),
                3, true, Map.of(
                        1, CommandRule.ArgumentMatcher.NOT_SELECTOR,
                        5, CommandRule.ArgumentMatcher.PLAYER_NAME));
        assertTrue(RuleMatcher.matchesTokens(combined,
                List.of("execute", "as", "Steve", "run", "kill", "Alex"), 2, false));
        assertFalse(RuleMatcher.matchesTokens(combined,
                List.of("execute", "as", "@a", "run", "kill", "Alex"), 2, false));
        assertFalse(RuleMatcher.matchesTokens(combined,
                List.of("execute", "as", "Steve", "run", "kill", "@a"), 2, false));
    }

    @Test
    void tokenizerPreservesQuotedAndSelectorArguments() {
        assertEquals(List.of("tell", "Steve", "hello world"),
                CommandLineTokenizer.tokenize("/tell Steve \"hello world\""));
        assertEquals(List.of("kill", "@e[type=zombie,limit=1]"),
                CommandLineTokenizer.tokenize("kill @e[type=zombie,limit=1]"));
    }
}
