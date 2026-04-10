package dev.rtscontrol.network.c2s;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.rtscontrol.network.ModNetwork;
import dev.rtscontrol.selection.SelectionManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class SelectEntityPacket extends BaseC2SMessage {

    private final int entityId;
    private final boolean select;
    private final boolean clearOthers;

    public SelectEntityPacket(int entityId, boolean select, boolean clearOthers) {
        this.entityId = entityId;
        this.select = select;
        this.clearOthers = clearOthers;
    }

    @Override
    public MessageType getType() {
        return ModNetwork.SELECT_ENTITY;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeInt(entityId);
        buf.writeBoolean(select);
        buf.writeBoolean(clearOthers);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            ServerPlayer player = (ServerPlayer) context.getPlayer();
            if (player != null) {
                SelectionManager.handleSelectEntity(player, entityId, select, clearOthers);
            }
        });
    }
}
