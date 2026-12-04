package net.minecraft.client.gui.spectator;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ServerboundTeleportToEntityPacket;
import net.minecraft.util.ARGB;
import net.minecraft.world.level.GameType;

/* loaded from: client (1).jar:net/minecraft/client/gui/spectator/PlayerMenuItem.class */
public class PlayerMenuItem implements SpectatorMenuItem {
    private final PlayerInfo playerInfo;
    private final Component name;

    public PlayerMenuItem(final PlayerInfo playerInfo) {
        this.playerInfo = playerInfo;
        this.name = Component.literal(playerInfo.getProfile().name());
    }

    @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
    public void selectItem(final SpectatorMenu menu) {
        if (isEnabled()) {
            Minecraft.getInstance().getConnection().send(new ServerboundTeleportToEntityPacket(this.playerInfo.getProfile().id()));
        }
    }

    @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
    public Component getName() {
        return this.name;
    }

    @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
    public void extractIcon(final GuiGraphicsExtractor graphics, final float brightness, final float alpha) {
        PlayerFaceExtractor.extractRenderState(graphics, this.playerInfo.getSkin(), 2, 2, 12, ARGB.white(alpha));
    }

    @Override // net.minecraft.client.gui.spectator.SpectatorMenuItem
    public boolean isEnabled() {
        return this.playerInfo.getGameMode() != GameType.SPECTATOR;
    }
}
