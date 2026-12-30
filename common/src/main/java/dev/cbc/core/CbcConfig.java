package dev.cbc.core;

import java.util.Objects;

/** Complete immutable runtime configuration snapshot. */
public record CbcConfig(boolean enabled, boolean consoleBypass, boolean logDenials, RuleSet ruleSet) {
    public CbcConfig {
        Objects.requireNonNull(ruleSet, "ruleSet");
    }

    public static CbcConfig defaults() {
        return new CbcConfig(true, true, true, RuleSet.empty());
    }
}
