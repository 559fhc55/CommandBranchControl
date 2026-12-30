package dev.cbc.core;

import java.util.List;
import java.util.Optional;

/** Immutable rule snapshot; suitable for atomic replacement on reload. */
public record RuleSet(List<CommandRule> rules) {
    public RuleSet { rules = List.copyOf(rules); }

    public Optional<CommandRule> firstBlockingRule(String commandLine, int permissionLevel, boolean console) {
        try {
            return firstBlockingRule(CommandLineTokenizer.tokenize(commandLine), permissionLevel, console);
        } catch (IllegalArgumentException malformed) {
            return Optional.empty();
        }
    }

    public Optional<CommandRule> firstBlockingRule(List<String> parsedTokens, int permissionLevel, boolean console) {
        return rules.stream()
                .filter(rule -> RuleMatcher.matchesTokens(rule, parsedTokens, permissionLevel, console))
                .findFirst();
    }

    public static RuleSet empty() { return new RuleSet(List.of()); }
}
