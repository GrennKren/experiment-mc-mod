package dev.rtscontrol;

import dev.architectury.platform.Platform;
import dev.architectury.utils.Env;
import dev.rtscontrol.network.ModNetwork;
import dev.rtscontrol.selection.SelectionManager;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class RTSControl {
    public static final String MOD_ID = "rtscontrol";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public static void init() {
        LOGGER.info("RTS Control initializing...");

        // Register network packets (must be called on both sides)
        ModNetwork.register();

        // Initialize server-side selection manager
        SelectionManager.init();

        LOGGER.info("RTS Control initialized!");
    }

    public static boolean isPhysicalClient() {
        return Platform.getEnvironment() == Env.CLIENT;
    }
}
