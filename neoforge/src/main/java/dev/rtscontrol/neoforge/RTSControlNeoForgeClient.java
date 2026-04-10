package dev.rtscontrol.neoforge;

import dev.rtscontrol.RTSControl;
import dev.rtscontrol.client.ClientInputHandler;
import dev.rtscontrol.client.ClientMoveIndicator;
import dev.rtscontrol.client.ClientSelectionManager;
import dev.rtscontrol.client.SelectionMarkerRenderer;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

/**
 * NeoForge client-side event handlers.
 * Uses NeoForge's event system instead of Architectury events for
 * platform-specific rendering hooks.
 */
@EventBusSubscriber(modid = RTSControl.MOD_ID, value = Dist.CLIENT)
public class RTSControlNeoForgeClient {

    // --- Entity Interaction: Shift + Right-click = select ---
    @SubscribeEvent
    public static void onEntityInteract(PlayerInteractEvent.EntityInteract event) {
        Player player = event.getEntity();
        Entity target = event.getTarget();

        if (player.level().isClientSide() && player.isShiftKeyDown() && target instanceof Mob) {
            ClientInputHandler.handleEntityInteract(target, true);
            event.setCanceled(true);
        }
    }

    // --- Entity Right-Click (specific) = also handle select ---
    @SubscribeEvent
    public static void onEntityInteractSpecific(PlayerInteractEvent.EntityInteractSpecific event) {
        Player player = event.getEntity();
        Entity target = event.getTarget();

        if (player.level().isClientSide() && player.isShiftKeyDown() && target instanceof Mob) {
            ClientInputHandler.handleEntityInteract(target, true);
            event.setCanceled(true);
        }
    }

    // --- Right-click on block = move entities if selected ---
    @SubscribeEvent
    public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event) {
        Player player = event.getEntity();

        if (player.level().isClientSide() && !player.isShiftKeyDown()) {
            if (ClientSelectionManager.getSelectionCount() > 0) {
                BlockPos pos = event.getPos();
                Vec3 target = Vec3.atCenterOf(pos).relative(event.getFace(), 0.5);
                ClientInputHandler.handleGroundClick(target);
                event.setCanceled(true);
            }
        }
    }

    // --- Right-click on empty = move entities if selected ---
    @SubscribeEvent
    public static void onRightClickEmpty(PlayerInteractEvent.RightClickEmpty event) {
        Player player = event.getEntity();

        if (player.level().isClientSide() && !player.isShiftKeyDown()) {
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
    }

    // --- Render world: Draw selection markers and move target ---
    @SubscribeEvent
    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() == RenderLevelStageEvent.Stage.AFTER_TRANSLUCENT_BLOCKS) {
            Vec3 camera = event.getCamera().getPosition();
            net.minecraft.client.renderer.MultiBufferSource.BufferSource bufferSource =
                    net.minecraft.client.Minecraft.getInstance().renderBuffers().bufferSource();
            float partialTick = (float) event.getPartialTick().getGameTimeDeltaPartialTick(true);
            SelectionMarkerRenderer.renderSelectionMarkers(
                    event.getPoseStack(), bufferSource,
                    partialTick, camera);
            SelectionMarkerRenderer.renderMoveTarget(
                    event.getPoseStack(), bufferSource,
                    partialTick, camera);
        }
    }
}
