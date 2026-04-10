package dev.rtscontrol.formation;

import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * Calculates formation positions for selected entities when they receive a move command.
 * Similar to RTS games, entities arrange themselves in a grid/line formation
 * facing the direction of the move target relative to the player's facing.
 */
public class FormationCalculator {

    /**
     * Spacing between entities in the formation (in blocks).
     */
    private static final double ENTITY_SPACING = 2.0;

    /**
     * Maximum entities per row before starting a new row.
     */
    private static final int MAX_PER_ROW = 5;

    /**
     * Calculates formation positions for a group of entities.
     * Entities are arranged in a grid pattern centered on the target position,
     * oriented based on the player's facing direction.
     *
     * @param count      Number of entities to position
     * @param center     Center position (the move target)
     * @param playerYaw  Player's yaw rotation (determines formation orientation)
     * @return List of Vec3 positions, one per entity
     */
    public static List<Vec3> calculateFormation(int count, Vec3 center, float playerYaw) {
        List<Vec3> positions = new ArrayList<>();

        if (count <= 0) {
            return positions;
        }

        // Calculate the forward direction (the direction the player is looking)
        double forwardX = -Math.sin(Math.toRadians(playerYaw));
        double forwardZ = Math.cos(Math.toRadians(playerYaw));

        // Calculate the right direction (perpendicular to forward)
        double rightX = forwardZ;
        double rightZ = -forwardX;

        // Arrange entities in a grid:
        // - First entity goes to the center
        // - Additional entities spread out to the right and back
        int rows = (int) Math.ceil((double) count / MAX_PER_ROW);

        int entityIndex = 0;
        for (int row = 0; row < rows && entityIndex < count; row++) {
            // Entities in this row
            int entitiesInThisRow = Math.min(MAX_PER_ROW, count - entityIndex);

            for (int col = 0; col < entitiesInThisRow && entityIndex < count; col++) {
                // Calculate offset from center
                double rightOffset = (col - (entitiesInThisRow - 1) / 2.0) * ENTITY_SPACING;
                double forwardOffset = -row * ENTITY_SPACING; // Negative = behind the front row

                // Apply rotation to offset
                double offsetX = rightX * rightOffset + forwardX * forwardOffset;
                double offsetZ = rightZ * rightOffset + forwardZ * forwardOffset;

                positions.add(new Vec3(
                        center.x + offsetX,
                        center.y,
                        center.z + offsetZ
                ));

                entityIndex++;
            }
        }

        return positions;
    }

    /**
     * Calculates a simple line formation (all entities in one line).
     */
    public static List<Vec3> calculateLineFormation(int count, Vec3 center, float playerYaw) {
        List<Vec3> positions = new ArrayList<>();

        if (count <= 0) return positions;

        double rightX = Math.cos(Math.toRadians(playerYaw));
        double rightZ = Math.sin(Math.toRadians(playerYaw));

        for (int i = 0; i < count; i++) {
            double offset = (i - (count - 1) / 2.0) * ENTITY_SPACING;
            positions.add(new Vec3(
                    center.x + rightX * offset,
                    center.y,
                    center.z + rightZ * offset
            ));
        }

        return positions;
    }
}
