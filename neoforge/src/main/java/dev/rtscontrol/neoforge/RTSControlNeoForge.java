package dev.rtscontrol.neoforge;

import dev.rtscontrol.RTSControl;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod(RTSControl.MOD_ID)
public class RTSControlNeoForge {

    public RTSControlNeoForge(IEventBus modEventBus) {
        modEventBus.addListener(this::commonSetup);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            RTSControl.init();
        });
    }
}
