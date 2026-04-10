package dev.rtscontrol.fabric;

import dev.rtscontrol.RTSControl;
import net.fabricmc.api.ModInitializer;

public class RTSControlFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        RTSControl.init();
    }
}
