package dev.rtscontrol.network;

import dev.architectury.networking.simple.MessageType;
import dev.architectury.networking.simple.SimpleNetworkManager;
import dev.rtscontrol.RTSControl;

public class ModNetwork {
    public static final SimpleNetworkManager NET = SimpleNetworkManager.create(RTSControl.MOD_ID);

    // Store MessageType references for each packet
    public static MessageType SELECT_ENTITY;
    public static MessageType MOVE_TO_POSITION;
    public static MessageType SELECTION_SYNC;
    public static MessageType MOVE_TARGET_SYNC;

    public static void register() {
        RTSControl.LOGGER.debug("Registering network packets...");

        // C2S: Player selects/deselects an entity (shift + right-click)
        SELECT_ENTITY = NET.registerC2S("select_entity", buf -> {
            int entityId = buf.readInt();
            boolean select = buf.readBoolean();
            boolean clearOthers = buf.readBoolean();
            return new dev.rtscontrol.network.c2s.SelectEntityPacket(entityId, select, clearOthers);
        });

        // C2S: Player commands entities to move to a position
        MOVE_TO_POSITION = NET.registerC2S("move_to_position", buf -> {
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            return new dev.rtscontrol.network.c2s.MoveToPositionPacket(x, y, z);
        });

        // S2C: Server syncs selection state to client
        SELECTION_SYNC = NET.registerS2C("selection_sync", buf -> {
            int count = buf.readVarInt();
            int[] entityIds = new int[count];
            for (int i = 0; i < count; i++) {
                entityIds[i] = buf.readVarInt();
            }
            return new dev.rtscontrol.network.s2c.SelectionSyncPacket(entityIds);
        });

        // S2C: Server notifies client of movement targets
        MOVE_TARGET_SYNC = NET.registerS2C("move_target_sync", buf -> {
            double x = buf.readDouble();
            double y = buf.readDouble();
            double z = buf.readDouble();
            int entityCount = buf.readVarInt();
            return new dev.rtscontrol.network.s2c.MoveTargetSyncPacket(x, y, z, entityCount);
        });

        RTSControl.LOGGER.debug("Network packets registered.");
    }
}
