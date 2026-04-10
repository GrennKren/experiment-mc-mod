package dev.rtscontrol.network.s2c;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseS2CMessage;
import dev.architectury.networking.simple.MessageType;
import dev.rtscontrol.network.ModNetwork;
import dev.rtscontrol.client.ClientMoveIndicator;
import net.minecraft.network.RegistryFriendlyByteBuf;

public class MoveTargetSyncPacket extends BaseS2CMessage {

    private final double x;
    private final double y;
    private final double z;
    private final int entityCount;

    public MoveTargetSyncPacket(double x, double y, double z, int entityCount) {
        this.x = x;
        this.y = y;
        this.z = z;
        this.entityCount = entityCount;
    }

    @Override
    public MessageType getType() {
        return ModNetwork.MOVE_TARGET_SYNC;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeDouble(x);
        buf.writeDouble(y);
        buf.writeDouble(z);
        buf.writeVarInt(entityCount);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            ClientMoveIndicator.showMoveTarget(x, y, z, entityCount);
        });
    }
}
