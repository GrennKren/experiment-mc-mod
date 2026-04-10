package dev.rtscontrol.client;

import dev.rtscontrol.RTSControl;
import dev.rtscontrol.network.c2s.MoveToPositionPacket;
import dev.rtscontrol.network.c2s.SelectEntityPacket;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Handles client-side input for the RTS Control mod.
 *
 * Controls:
 * - Shift + Right-click on entity: Select/deselect entity (multi-select with Shift)
 * - Right-click on ground (with entities selected): Move selected entities to position
 * - Left-click on ground (without Shift): Clear all selections
 */
public class ClientInputHandler {

    private static boolean wasShiftDown = false;

    /**
     * Called every client tick to check for input.
     * Uses polling approach to detect right-click actions.
     */
    public static void onClientTick(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        if (mc.screen != null) return; // Don't process input when a GUI is open

        LocalPlayer player = mc.player;
        boolean shiftDown = player.isShiftKeyDown();

        // Detect right-click press (using pick range)
        if (mc.options.keyUse.isDown()) {
            handleRightClick(mc, player, shiftDown);
        }

        wasShiftDown = shiftDown;
    }

    /**
     * Handles right-click action.
     * Called from InteractionEvent.INTERACT_ENTITY for entity clicks,
     * and from ClientRightClickAir / RightClickBlock for ground clicks.
     */
    public static void handleEntityInteract(Entity target, boolean shiftDown) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        if (shiftDown && target instanceof Mob) {
            // Shift + Right-click on entity = select/deselect
            int entityId = target.getId();
            boolean alreadySelected = ClientSelectionManager.isSelected(entityId);

            // If not holding Ctrl (sneak = shift), just add to selection
            // clearOthers = true only if this is the first selection (none selected yet)
            boolean clearOthers = ClientSelectionManager.getSelectionCount() == 0;

            // Send selection packet to server
            new SelectEntityPacket(entityId, !alreadySelected, clearOthers).sendToServer();
        }
    }

    /**
     * Handles right-click on ground/air (no entity targeted).
     * If entities are selected, send a move command.
     */
    public static void handleGroundClick(Vec3 targetPos) {
        if (ClientSelectionManager.getSelectionCount() > 0) {
            new MoveToPositionPacket(targetPos.x, targetPos.y, targetPos.z).sendToServer();
        }
    }

    /**
     * Internal method to process right-click based on what's being targeted.
     */
    private static void handleRightClick(Minecraft mc, LocalPlayer player, boolean shiftDown) {
        // Only process on the initial press frame
        // (simplified: actual implementation uses events, not polling)
    }

    /**
     * Clears all entity selections.
     */
    public static void clearSelections() {
        ClientSelectionManager.clear();
    }
}
