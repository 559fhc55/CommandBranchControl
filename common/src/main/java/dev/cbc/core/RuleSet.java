package dev.cbc.core;

import java.util.List;
import java.util.Optional;

/** Immutable rule snapshot; suitable for atomic replacement on reload. */
public record RuleSet(List<CommandRule> rules) {
    public RuleSet { rules = List.copyOf(rules); }

    public Optional<CommandRule> firstBlockingRule(String commandLine, int permissionLevel, boolean console) {
        return rules.stream().filter(r -> RuleMatcher.matches(r, commandLine, permissionLevel, console)).findFirst();
    }

    public static RuleSet empty() { return new RuleSet(List.of()); }
}
