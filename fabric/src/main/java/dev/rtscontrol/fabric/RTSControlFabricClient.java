package dev.rtscontrol.fabric;

import dev.architectury.event.events.client.ClientTickEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.EventResult;
import dev.rtscontrol.RTSControl;
import dev.rtscontrol.client.ClientInputHandler;
import dev.rtscontrol.client.ClientSelectionManager;
import dev.rtscontrol.client.SelectionMarkerRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Fabric client-side entry point.
 * Registers all client-side event handlers for the RTS Control mod.
 */
public class RTSControlFabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        RTSControl.LOGGER.info("RTS Control Fabric Client initializing...");

        // --- Event: Shift + Right-click on entity = select/deselect ---
        InteractionEvent.INTERACT_ENTITY.register((player, entity, hand) -> {
            if (player.level().isClientSide() && player.isShiftKeyDown() && entity instanceof Mob) {
                ClientInputHandler.handleEntityInteract(entity, true);
                return EventResult.interruptDefault();
            }
            return EventResult.pass();
        });

        // --- Event: Right-click on block = move entities if selected ---
        InteractionEvent.RIGHT_CLICK_BLOCK.register((player, hand, pos, face) -> {
            if (player.level().isClientSide() && !player.isShiftKeyDown()) {
                if (ClientSelectionManager.getSelectionCount() > 0) {
                    Vec3 target = Vec3.atCenterOf(pos).relative(face, 0.5);
                    ClientInputHandler.handleGroundClick(target);
                    return EventResult.interruptDefault();
                }
            }
            return EventResult.pass();
        });

        // --- Event: Right-click on air = move entities if selected ---
        InteractionEvent.CLIENT_RIGHT_CLICK_AIR.register((player, hand) -> {
            if (!player.isShiftKeyDown()) {
                if (ClientSelectionManager.getSelectionCount() > 0) {
                    Minecraft mc = Minecraft.getInstance();
                    if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.BLOCK) {
                        BlockHitResult blockHit = (BlockHitResult) mc.hitResult;
                        Vec3 target = Vec3.atCenterOf(blockHit.getBlockPos()).relative(blockHit.getDirection(), 0.5);
                        ClientInputHandler.handleGroundClick(target);
                    } else if (mc.hitResult != null && mc.hitResult.getType() == HitResult.Type.MISS) {
                        Vec3 target = mc.hitResult.getLocation();
                        ClientInputHandler.handleGroundClick(target);
                    }
                }
            }
        });

        // --- Event: Client tick ---
        ClientTickEvent.CLIENT_PRE.register((mc) -> {
            if (mc.level != null) {
                ClientSelectionManager.getValidEntities(mc.level);
            }
        });

        // --- Event: Render world (draw selection markers and move target) ---
        WorldRenderEvents.AFTER_TRANSLUCENT.register((context) -> {
            Vec3 camera = context.camera().getPosition();
            float tickDelta = Minecraft.getInstance().getTimer().getGameTimeDeltaPartialTick(true);
            SelectionMarkerRenderer.renderSelectionMarkers(
                    context.matrixStack(), context.consumers(), tickDelta, camera);
            SelectionMarkerRenderer.renderMoveTarget(
                    context.matrixStack(), context.consumers(), tickDelta, camera);
        });

        RTSControl.LOGGER.info("RTS Control Fabric Client initialized!");
    }
}
