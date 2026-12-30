package dev.cbc.core;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicReference;

/** Thread-safe config snapshot with parse-before-swap reload semantics. */
public final class ConfigStore {
    private static final String DEFAULT_CONFIG = """
            # CommandBranchControl configuration
            [general]
            enabled = true
            console_bypass = true
            log_denials = true

            [[rules]]
            id = "deny-kill-player-name"
            path = ["kill"]
            minimum_permission_level = 3

            [rules.argument_matchers]
            1 = "PLAYER_NAME"
            """;

    private final Path file;
    private final AtomicReference<CbcConfig> active = new AtomicReference<>(CbcConfig.defaults());

    public ConfigStore(Path file) {
        this.file = file;
    }

    /** Creates a default file when absent, then loads it. */
    public CbcConfig loadOrCreate() throws IOException {
        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) Files.createDirectories(parent);
        if (Files.notExists(file)) Files.writeString(file, DEFAULT_CONFIG, StandardCharsets.UTF_8);
        return reload();
    }

    /** A malformed file never replaces the last known-good configuration. */
    public CbcConfig reload() throws IOException {
        String text = Files.readString(file, StandardCharsets.UTF_8);
        CbcConfig parsed = ConfigParser.parse(text);
        active.set(parsed);
        return parsed;
    }

    public CbcConfig current() {
        return active.get();
    }

    public Path file() {
        return file;
    }
}
