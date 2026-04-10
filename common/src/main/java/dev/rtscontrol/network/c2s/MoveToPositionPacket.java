package dev.rtscontrol.network.c2s;

import dev.architectury.networking.NetworkManager;
import dev.architectury.networking.simple.BaseC2SMessage;
import dev.architectury.networking.simple.MessageType;
import dev.rtscontrol.network.ModNetwork;
import dev.rtscontrol.selection.SelectionManager;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

public class MoveToPositionPacket extends BaseC2SMessage {

    private final double targetX;
    private final double targetY;
    private final double targetZ;

    public MoveToPositionPacket(double targetX, double targetY, double targetZ) {
        this.targetX = targetX;
        this.targetY = targetY;
        this.targetZ = targetZ;
    }

    @Override
    public MessageType getType() {
        return ModNetwork.MOVE_TO_POSITION;
    }

    @Override
    public void write(RegistryFriendlyByteBuf buf) {
        buf.writeDouble(targetX);
        buf.writeDouble(targetY);
        buf.writeDouble(targetZ);
    }

    @Override
    public void handle(NetworkManager.PacketContext context) {
        context.queue(() -> {
            ServerPlayer player = (ServerPlayer) context.getPlayer();
            if (player != null) {
                SelectionManager.handleMoveCommand(player, targetX, targetY, targetZ);
            }
        });
    }
}
