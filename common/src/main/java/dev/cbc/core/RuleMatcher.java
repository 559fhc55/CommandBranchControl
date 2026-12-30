package dev.cbc.core;

import java.util.List;
import java.util.Map;

/** Deterministic matcher. A true result means the rule blocks this command. */
public final class RuleMatcher {
    private RuleMatcher() {}

    public static boolean matches(CommandRule rule, String commandLine, int permissionLevel, boolean console) {
        try {
            return matchesTokens(rule, CommandLineTokenizer.tokenize(commandLine), permissionLevel, console);
        } catch (IllegalArgumentException malformed) {
            return false;
        }
    }

    /** Matches values extracted from Brigadier's parsed node ranges. */
    public static boolean matchesTokens(CommandRule rule, List<String> tokens, int permissionLevel, boolean console) {
        if (console && rule.consoleBypass()) return false;
        if (permissionLevel >= rule.minimumPermissionLevel()) return false;
        if (tokens.size() < rule.path().size()) return false;

        for (int i = 0; i < rule.path().size(); i++) {
            String expected = rule.path().get(i), actual = tokens.get(i);
            if (!"*".equals(expected) && !expected.equalsIgnoreCase(actual)) return false;
        }
        for (Map.Entry<Integer, CommandRule.ArgumentMatcher> entry : rule.argumentMatchers().entrySet()) {
            int index = entry.getKey();
            if (index < 0 || index >= tokens.size() || !argumentMatches(entry.getValue(), tokens.get(index))) return false;
        }
        return true;
    }

    private static boolean argumentMatches(CommandRule.ArgumentMatcher matcher, String value) {
        return switch (matcher) {
            case ANY -> true;
            case PLAYER_NAME -> !value.startsWith("@") && value.matches("[A-Za-z0-9_]{1,16}");
            case SELECTOR -> value.startsWith("@");
            case EXACT_TRUE -> "true".equalsIgnoreCase(value);
            case EXACT_FALSE -> "false".equalsIgnoreCase(value);
            case NOT_PLAYER_NAME -> value.startsWith("@") || !value.matches("[A-Za-z0-9_]{1,16}");
            case NOT_SELECTOR -> !value.startsWith("@");
            case NOT_EXACT_TRUE -> !"true".equalsIgnoreCase(value);
            case NOT_EXACT_FALSE -> !"false".equalsIgnoreCase(value);
        };
    }
}
