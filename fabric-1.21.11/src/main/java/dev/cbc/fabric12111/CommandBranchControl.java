package dev.cbc.fabric12111;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 1.21.11 Fabric entrypoint; command execution integration is still pending. */
public final class CommandBranchControl implements ModInitializer {
    public static final String MOD_ID = "commandbranchcontrol";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override public void onInitialize() {
        LOGGER.info("CBC 1.21.11 foundation loaded; command guard integration is pending.");
    }
}
