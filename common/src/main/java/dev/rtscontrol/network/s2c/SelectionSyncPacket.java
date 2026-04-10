package dev.rtscontrol.network.s2c;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.rtscontrol.network.ModNetwork;
import dev.rtscontrol.client.ClientSelectionManager;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class SelectionSyncPacket extends BaseS2CMessage {

    private final int[] entityIds;

    public SelectionSyncPacket(int[] entityIds) {
        this.entityIds = entityIds;
    }

    @Override
    public MessageType getType() {
        return ModNetwork.SELECTION_SYNC;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeVarInt(entityIds.length);
        for (int id : entityIds) {
            buf.writeVarInt(id);
        }
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientSelectionManager.setSyncedSelection(entityIds);
        });
    }
}
