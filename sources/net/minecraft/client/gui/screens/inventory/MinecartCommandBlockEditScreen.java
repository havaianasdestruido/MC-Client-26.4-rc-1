package net.minecraft.client.gui.screens.inventory;

import net.minecraft.network.protocol.game.ServerboundSetCommandMinecartPacket;
import net.minecraft.world.entity.vehicle.minecart.MinecartCommandBlock;
import net.minecraft.world.level.BaseCommandBlock;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/inventory/MinecartCommandBlockEditScreen.class */
public class MinecartCommandBlockEditScreen extends AbstractCommandBlockEditScreen {
    private final MinecartCommandBlock minecart;

    public MinecartCommandBlockEditScreen(final MinecartCommandBlock minecart) {
        this.minecart = minecart;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen
    protected BaseCommandBlock getCommandBlock() {
        return this.minecart.getCommandBlock();
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen
    protected int getPreviousY() {
        return 150;
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen, net.minecraft.client.gui.screens.Screen
    protected void init() {
        super.init();
        this.commandEdit.setValue(getCommandBlock().getCommand());
    }

    @Override // net.minecraft.client.gui.screens.inventory.AbstractCommandBlockEditScreen
    protected void populateAndSendPacket() {
        this.minecraft.getConnection().send(new ServerboundSetCommandMinecartPacket(this.minecart.getId(), this.commandEdit.getValue(), this.minecart.getCommandBlock().isTrackOutput()));
    }
}
