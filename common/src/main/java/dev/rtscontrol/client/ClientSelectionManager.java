package dev.rtscontrol.client;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Client-side tracking of selected entities.
 * Updated by the server via SelectionSyncPacket.
 */
public class ClientSelectionManager {

    /**
     * Currently selected entity IDs (synced from server).
     * Uses CopyOnWriteArraySet for thread safety since rendering happens on a different thread.
     */
    private static final Set<Integer> selectedEntities = new CopyOnWriteArraySet<>();

    /**
     * Updates the client-side selection from server sync.
     */
    public static void setSyncedSelection(int[] entityIds) {
        selectedEntities.clear();
        for (int id : entityIds) {
            selectedEntities.add(id);
        }
    }

    /**
     * Checks if an entity is currently selected.
     */
    public static boolean isSelected(int entityId) {
        return selectedEntities.contains(entityId);
    }

    /**
     * Gets the current selection as an unmodifiable set.
     */
    public static Set<Integer> getSelection() {
        return Collections.unmodifiableSet(selectedEntities);
    }

    /**
     * Clears the local selection.
     */
    public static void clear() {
        selectedEntities.clear();
    }

    /**
     * Returns the number of selected entities.
     */
    public static int getSelectionCount() {
        return selectedEntities.size();
    }

    /**
     * Gets all currently valid (alive) selected entities from the level.
     */
    public static Set<Entity> getValidEntities(Level level) {
        Set<Entity> result = new HashSet<>();
        for (int id : selectedEntities) {
            Entity entity = level.getEntity(id);
            if (entity != null && entity.isAlive()) {
                result.add(entity);
            }
        }
        return result;
    }
}
