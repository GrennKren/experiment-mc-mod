package dev.rtscontrol.selection;

import dev.rtscontrol.RTSControl;
import dev.rtscontrol.formation.FormationCalculator;
import dev.rtscontrol.network.s2c.MoveTargetSyncPacket;
import dev.rtscontrol.network.s2c.SelectionSyncPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.phys.Vec3;

import java.util.*;

public class SelectionManager {

    /**
     * Maps player UUID to their set of selected entity IDs.
     * Each player has their own independent selection.
     */
    private static final Map<UUID, Set<Integer>> playerSelections = new HashMap<>();

    public static void init() {
        // Nothing to do on init; data is stored per-player
    }

    /**
     * Handles entity selection/deselection from a client packet.
     * Called on the server side.
     */
    public static void handleSelectEntity(ServerPlayer player, int entityId, boolean select, boolean clearOthers) {
        UUID playerUuid = player.getUUID();
        Set<Integer> selection = playerSelections.computeIfAbsent(playerUuid, k -> new HashSet<>());

        if (clearOthers) {
            selection.clear();
        }

        ServerLevel level = player.serverLevel();
        Entity target = level.getEntity(entityId);

        if (target == null) {
            RTSControl.LOGGER.warn("Player {} tried to select non-existent entity {}", player.getName().getString(), entityId);
            return;
        }

        // Only allow selecting living mobs (not players, items, etc.)
        if (select && target instanceof Mob) {
            // Check distance constraint (max 20 blocks)
            if (player.distanceToSqr(target) > 400) {
                RTSControl.LOGGER.debug("Player {} tried to select entity {} too far away", player.getName().getString(), entityId);
                return;
            }
            selection.add(entityId);
        } else if (!select) {
            selection.remove(entityId);
        }

        // Sync selection back to client
        syncSelectionToClient(player, selection);
    }

    /**
     * Handles move command from a client packet.
     * Called on the server side.
     */
    public static void handleMoveCommand(ServerPlayer player, double targetX, double targetY, double targetZ) {
        UUID playerUuid = player.getUUID();
        Set<Integer> selection = playerSelections.getOrDefault(playerUuid, Collections.emptySet());

        if (selection.isEmpty()) {
            return;
        }

        ServerLevel level = player.serverLevel();
        Vec3 target = new Vec3(targetX, targetY, targetZ);

        // Collect all valid entities
        List<Mob> selectedMobs = new ArrayList<>();
        for (int entityId : selection) {
            Entity entity = level.getEntity(entityId);
            if (entity instanceof PathfinderMob pathfinderMob) {
                // Check if entity is still alive and in the same dimension
                if (pathfinderMob.isAlive() && pathfinderMob.level().dimension() == level.dimension()) {
                    selectedMobs.add(pathfinderMob);
                }
            }
        }

        if (selectedMobs.isEmpty()) {
            return;
        }

        // Calculate formation positions
        List<Vec3> formationPositions = FormationCalculator.calculateFormation(
                selectedMobs.size(), target, player.getYRot()
        );

        // Assign each entity to its formation position and set pathfinding goal
        for (int i = 0; i < selectedMobs.size(); i++) {
            Mob mob = selectedMobs.get(i);
            Vec3 formationPos = formationPositions.get(i);

            // Clear any existing goals temporarily and set the walk target
            if (mob instanceof PathfinderMob pathfinderMob) {
                PathNavigation navigation = pathfinderMob.getNavigation();
                // Set the movement target with speed 1.2 (slightly faster than walking)
                navigation.moveTo(formationPos.x, formationPos.y, formationPos.z, 1.2);
            }
        }

        // Send move target indicator to the commanding player
        new MoveTargetSyncPacket(targetX, targetY, targetZ, selectedMobs.size()).sendTo(player);
    }

    /**
     * Removes dead entities from a player's selection.
     * Should be called periodically (e.g., every tick).
     */
    public static void cleanupDeadEntities(ServerLevel level) {
        Iterator<Map.Entry<UUID, Set<Integer>>> it = playerSelections.entrySet().iterator();
        while (it.hasNext()) {
            Map.Entry<UUID, Set<Integer>> entry = it.next();
            Set<Integer> selection = entry.getValue();
            selection.removeIf(id -> {
                Entity entity = level.getEntity(id);
                return entity == null || !entity.isAlive();
            });

            if (selection.isEmpty()) {
                it.remove();
            }
        }
    }

    /**
     * Clears selection for a player (e.g., when they disconnect).
     */
    public static void clearPlayerSelection(UUID playerUuid) {
        playerSelections.remove(playerUuid);
    }

    /**
     * Syncs the current selection to the client.
     */
    private static void syncSelectionToClient(ServerPlayer player, Set<Integer> selection) {
        int[] ids = selection.stream().mapToInt(Integer::intValue).toArray();
        new SelectionSyncPacket(ids).sendTo(player);
    }
}
