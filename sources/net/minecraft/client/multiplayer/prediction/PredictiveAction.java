package net.minecraft.client.multiplayer.prediction;

import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ServerGamePacketListener;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/client/multiplayer/prediction/PredictiveAction.class */
public interface PredictiveAction {
    Packet<ServerGamePacketListener> predict(int sequence);
}
