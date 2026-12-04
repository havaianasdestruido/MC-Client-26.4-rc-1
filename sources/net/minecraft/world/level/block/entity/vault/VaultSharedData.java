package net.minecraft.world.level.block.entity.vault;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultSharedData.class */
public class VaultSharedData {
    public static final String TAG_NAME = "shared_data";
    public static final Codec<VaultSharedData> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(ItemStack.lenientOptionalFieldOf("display_item").forGetter(vault -> {
            return vault.displayItem;
        }), UUIDUtil.CODEC_LINKED_SET.lenientOptionalFieldOf("connected_players", Set.of()).forGetter(vault2 -> {
            return vault2.connectedPlayers;
        }), Codec.DOUBLE.lenientOptionalFieldOf("connected_particles_range", Double.valueOf(VaultConfig.DEFAULT.deactivationRange())).forGetter(vault3 -> {
            return Double.valueOf(vault3.connectedParticlesRange);
        })).apply(i, (v1, v2, v3) -> {
            return new VaultSharedData(v1, v2, v3);
        });
    });
    private ItemStack displayItem;
    private Set<UUID> connectedPlayers;
    private double connectedParticlesRange;
    boolean isDirty;

    public VaultSharedData(final ItemStack displayItem, final Set<UUID> connectedPlayers, final double connectedParticlesRange) {
        this.displayItem = ItemStack.EMPTY;
        this.connectedPlayers = new ObjectLinkedOpenHashSet();
        this.connectedParticlesRange = VaultConfig.DEFAULT.deactivationRange();
        this.displayItem = displayItem;
        this.connectedPlayers.addAll(connectedPlayers);
        this.connectedParticlesRange = connectedParticlesRange;
    }

    public VaultSharedData() {
        this.displayItem = ItemStack.EMPTY;
        this.connectedPlayers = new ObjectLinkedOpenHashSet();
        this.connectedParticlesRange = VaultConfig.DEFAULT.deactivationRange();
    }

    public ItemStack getDisplayItem() {
        return this.displayItem;
    }

    public boolean hasDisplayItem() {
        return !this.displayItem.isEmpty();
    }

    public void setDisplayItem(final ItemStack stack) {
        if (ItemStack.matches(this.displayItem, stack)) {
            return;
        }
        this.displayItem = stack.copy();
        markDirty();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean hasConnectedPlayers() {
        return !this.connectedPlayers.isEmpty();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Set<UUID> getConnectedPlayers() {
        return this.connectedPlayers;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public double connectedParticlesRange() {
        return this.connectedParticlesRange;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void updateConnectedPlayersWithinRange(final ServerLevel serverLevel, final BlockPos pos, final VaultServerData serverData, final VaultConfig config, final double limit) {
        Set<UUID> currentConnectedPlayers = (Set) config.playerDetector().detect(serverLevel, config.entitySelector(), pos, limit, false).stream().filter(uuid -> {
            return !serverData.getRewardedPlayers().contains(uuid);
        }).collect(Collectors.toSet());
        if (!this.connectedPlayers.equals(currentConnectedPlayers)) {
            this.connectedPlayers = currentConnectedPlayers;
            markDirty();
        }
    }

    private void markDirty() {
        this.isDirty = true;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void set(final VaultSharedData from) {
        this.displayItem = from.displayItem;
        this.connectedPlayers = from.connectedPlayers;
        this.connectedParticlesRange = from.connectedParticlesRange;
    }
}
