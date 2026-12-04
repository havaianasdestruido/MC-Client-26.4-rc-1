package net.minecraft.client.multiplayer;

import com.google.common.collect.Iterables;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.AdvancementNode;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.advancements.AdvancementTree;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.toasts.AdvancementToast;
import net.minecraft.client.telemetry.WorldSessionTelemetryManager;
import net.minecraft.network.protocol.game.ClientboundUpdateAdvancementsPacket;
import net.minecraft.network.protocol.game.ServerboundSeenAdvancementsPacket;
import net.minecraft.resources.Identifier;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientAdvancements.class */
public class ClientAdvancements {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Minecraft minecraft;
    private final WorldSessionTelemetryManager telemetryManager;
    private final AdvancementTree tree = new AdvancementTree();
    private final Map<AdvancementHolder, AdvancementProgress> progress = new Object2ObjectOpenHashMap();
    private Listener listener;
    private AdvancementHolder selectedTab;

    /* loaded from: client (1).jar:net/minecraft/client/multiplayer/ClientAdvancements$Listener.class */
    public interface Listener {
        void onAdvancementsUpdated();

        void onAdvancementsCleared();

        void onSelectedTabChanged(AdvancementHolder selectedTab);
    }

    public ClientAdvancements(final Minecraft minecraft, final WorldSessionTelemetryManager telemetryManager) {
        this.minecraft = minecraft;
        this.telemetryManager = telemetryManager;
    }

    public void update(final ClientboundUpdateAdvancementsPacket packet) {
        if (packet.shouldReset()) {
            this.tree.clear();
            this.progress.clear();
            if (this.listener != null) {
                this.listener.onAdvancementsCleared();
            }
        }
        this.tree.remove(packet.removed());
        this.tree.addAll(Iterables.transform(packet.added(), (v0) -> {
            return v0.advancement();
        }));
        for (ClientboundUpdateAdvancementsPacket.PositionedAdvancement positionedAdvancement : packet.added()) {
            AdvancementNode node = this.tree.get(positionedAdvancement.advancement());
            if (node != null) {
                node.setLocation(positionedAdvancement.x(), positionedAdvancement.y());
            }
        }
        for (Map.Entry<Identifier, AdvancementProgress> entry : packet.progress().entrySet()) {
            AdvancementNode node2 = this.tree.get(entry.getKey());
            if (node2 != null) {
                AdvancementProgress progress = entry.getValue();
                progress.update(node2.advancement().requirements());
                this.progress.put(node2.holder(), progress);
                if (!packet.shouldReset() && progress.isDone()) {
                    if (this.minecraft.level != null) {
                        this.telemetryManager.onAdvancementDone(this.minecraft.level, node2.holder());
                    }
                    Optional<DisplayInfo> display = node2.advancement().display();
                    if (packet.showAdvancements() && display.isPresent() && display.get().showToast()) {
                        this.minecraft.gui.toastManager().addToast(new AdvancementToast(node2.holder()));
                    }
                }
            } else {
                LOGGER.warn("Server informed client about progress for unknown advancement {}", entry.getKey());
            }
        }
        if (this.listener != null) {
            this.listener.onAdvancementsUpdated();
        }
    }

    public Map<AdvancementHolder, AdvancementProgress> progress() {
        return this.progress;
    }

    public AdvancementTree tree() {
        return this.tree;
    }

    public void setSelectedTab(final AdvancementHolder selectedTab, final boolean tellServer) {
        ClientPacketListener connection = this.minecraft.getConnection();
        if (connection != null && selectedTab != null && tellServer) {
            connection.send(ServerboundSeenAdvancementsPacket.openedTab(selectedTab));
        }
        if (this.selectedTab != selectedTab) {
            this.selectedTab = selectedTab;
            if (this.listener != null) {
                this.listener.onSelectedTabChanged(selectedTab);
            }
        }
    }

    public void setListener(final Listener listener) {
        this.listener = listener;
        if (listener != null) {
            listener.onAdvancementsUpdated();
            listener.onSelectedTabChanged(this.selectedTab);
        }
    }

    public AdvancementHolder get(final Identifier id) {
        AdvancementNode node = this.tree.get(id);
        if (node != null) {
            return node.holder();
        }
        return null;
    }
}
