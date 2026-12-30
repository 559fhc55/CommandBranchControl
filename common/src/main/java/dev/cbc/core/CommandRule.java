package dev.cbc.core;

import java.util.List;
import java.util.Map;
import java.util.Objects;

/** Immutable rule for one command branch. Path tokens are matched in order. */
public record CommandRule(
        String id,
        List<String> path,
        int minimumPermissionLevel,
        boolean consoleBypass,
        Map<Integer, ArgumentMatcher> argumentMatchers
) {
    public CommandRule {
        Objects.requireNonNull(id, "id");
        path = List.copyOf(path);
        argumentMatchers = Map.copyOf(argumentMatchers);
        if (path.isEmpty()) throw new IllegalArgumentException("Rule path cannot be empty");
        if (minimumPermissionLevel < 1 || minimumPermissionLevel > 4) {
            throw new IllegalArgumentException("Permission level must be between 1 and 4");
        }
    }

    public enum ArgumentMatcher { ANY, PLAYER_NAME, SELECTOR, EXACT_TRUE, EXACT_FALSE, NOT_PLAYER_NAME, NOT_SELECTOR, NOT_EXACT_TRUE, NOT_EXACT_FALSE }
}
