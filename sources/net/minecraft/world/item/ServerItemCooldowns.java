package net.minecraft.world.item;

import net.minecraft.network.protocol.game.ClientboundCooldownPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;

/* loaded from: client (1).jar:net/minecraft/world/item/ServerItemCooldowns.class */
public class ServerItemCooldowns extends ItemCooldowns {
    private final ServerPlayer player;

    public ServerItemCooldowns(final ServerPlayer player) {
        this.player = player;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.item.ItemCooldowns
    public void onCooldownStarted(final Identifier cooldownGroup, final int duration) {
        super.onCooldownStarted(cooldownGroup, duration);
        this.player.connection.send(new ClientboundCooldownPacket(cooldownGroup, duration));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.world.item.ItemCooldowns
    public void onCooldownEnded(final Identifier cooldownGroup) {
        super.onCooldownEnded(cooldownGroup);
        this.player.connection.send(new ClientboundCooldownPacket(cooldownGroup, 0));
    }
}
