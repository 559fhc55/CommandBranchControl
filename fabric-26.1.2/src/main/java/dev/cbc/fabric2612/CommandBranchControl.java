package dev.cbc.fabric2612;

import net.fabricmc.api.ModInitializer;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** 26.1.2 Fabric entrypoint using the unobfuscated toolchain. */
public final class CommandBranchControl implements ModInitializer {
    public static final String MOD_ID = "commandbranchcontrol";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    @Override public void onInitialize() {
        LOGGER.info("CBC 26.1.2 foundation loaded; command guard integration is pending.");
    }
}
