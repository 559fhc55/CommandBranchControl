package dev.cbc.fabric12111;

import dev.cbc.core.ConfigStore;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.minecraft.commands.Commands;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.nio.file.Path;

public final class CommandBranchControl implements ModInitializer {
    public static final String MOD_ID = "commandbranchcontrol";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    public static final ConfigStore CONFIG = new ConfigStore(Path.of("config", "commandbranchcontrol.toml"));

    private static boolean isConsoleSource(String name) {
        return "Server".equalsIgnoreCase(name) || "Rcon".equalsIgnoreCase(name);
    }

    @Override
    public void onInitialize() {
        try {
            CONFIG.loadOrCreate();
            LOGGER.info("CBC config loaded: {} rules", CONFIG.current().ruleSet().rules().size());
        } catch (IOException | IllegalArgumentException ex) {
            LOGGER.error("Could not load CBC configuration; using the empty safe rule set.", ex);
        }

        CommandRegistrationCallback.EVENT.register((dispatcher, registryAccess, environment) ->
            dispatcher.register(Commands.literal("cbc")
                .then(Commands.literal("reload")
                    .requires(source -> isConsoleSource(source.getTextName())
                            || Commands.LEVEL_OWNERS.check(source.permissions()))
                    .executes(context -> {
                        try {
                            CONFIG.reload();
                            context.getSource().sendSuccess(
                                    () -> Component.literal("CommandBranchControl: configuration reloaded."),
                                    false);
                            LOGGER.info("CBC configuration reloaded: {} rules", CONFIG.current().ruleSet().rules().size());
                            return 1;
                        } catch (IOException | IllegalArgumentException ex) {
                            context.getSource().sendFailure(Component.literal("CBC config reload failed: " + ex.getMessage()));
                            LOGGER.error("CBC config reload failed; previous configuration remains active.", ex);
                            return 0;
                        }
                    }))
            )
        );
        LOGGER.info("CommandBranchControl 1.21.11 initialized.");
    }
}
