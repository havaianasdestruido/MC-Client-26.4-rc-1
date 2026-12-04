package net.minecraft.server.gui;

import java.util.Vector;
import javax.swing.JList;
import net.minecraft.server.MinecraftServer;

/* loaded from: client (1).jar:net/minecraft/server/gui/PlayerListComponent.class */
public class PlayerListComponent extends JList<String> {
    private final MinecraftServer server;
    private int tickCount;

    public PlayerListComponent(final MinecraftServer server) {
        this.server = server;
        server.addTickable(this::tick);
    }

    public void tick() {
        int i = this.tickCount;
        this.tickCount = i + 1;
        if (i % 20 == 0) {
            Vector<String> players = new Vector<>();
            for (int i2 = 0; i2 < this.server.getPlayerList().getPlayers().size(); i2++) {
                players.add(this.server.getPlayerList().getPlayers().get(i2).getGameProfile().name());
            }
            setListData(players);
        }
    }
}
