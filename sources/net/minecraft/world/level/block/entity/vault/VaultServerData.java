package net.minecraft.world.level.block.entity.vault;

import com.google.common.annotations.VisibleForTesting;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import it.unimi.dsi.fastutil.objects.ObjectLinkedOpenHashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/level/block/entity/vault/VaultServerData.class */
public class VaultServerData {
    public static final String TAG_NAME = "server_data";
    public static final Codec<VaultServerData> CODEC = RecordCodecBuilder.create(i -> {
        return i.group(UUIDUtil.CODEC_LINKED_SET.lenientOptionalFieldOf("rewarded_players", Set.of()).forGetter(vault -> {
            return vault.rewardedPlayers;
        }), Codec.LONG.lenientOptionalFieldOf("state_updating_resumes_at", 0L).forGetter(vault2 -> {
            return Long.valueOf(vault2.stateUpdatingResumesAt);
        }), ItemStack.CODEC.listOf().lenientOptionalFieldOf("items_to_eject", List.of()).forGetter(vault3 -> {
            return vault3.itemsToEject;
        }), Codec.INT.lenientOptionalFieldOf("total_ejections_needed", 0).forGetter(vault4 -> {
            return Integer.valueOf(vault4.totalEjectionsNeeded);
        })).apply(i, (v1, v2, v3, v4) -> {
            return new VaultServerData(v1, v2, v3, v4);
        });
    });
    private static final int MAX_REWARD_PLAYERS = 128;
    private long stateUpdatingResumesAt;
    private long lastInsertFailTimestamp;
    private int totalEjectionsNeeded;
    boolean isDirty;
    private final Set<UUID> rewardedPlayers = new ObjectLinkedOpenHashSet();
    private final List<ItemStack> itemsToEject = new ObjectArrayList();

    public VaultServerData(final Set<UUID> rewardedPlayers, final long stateUpdatingResumesAt, final List<ItemStack> itemsToEject, final int totalEjectionsNeeded) {
        this.rewardedPlayers.addAll(rewardedPlayers);
        this.stateUpdatingResumesAt = stateUpdatingResumesAt;
        this.itemsToEject.addAll(itemsToEject);
        this.totalEjectionsNeeded = totalEjectionsNeeded;
    }

    public VaultServerData() {
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setLastInsertFailTimestamp(final long lastInsertFailTimestamp) {
        this.lastInsertFailTimestamp = lastInsertFailTimestamp;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public long getLastInsertFailTimestamp() {
        return this.lastInsertFailTimestamp;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public Set<UUID> getRewardedPlayers() {
        return this.rewardedPlayers;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public boolean hasRewardedPlayer(final Player player) {
        return this.rewardedPlayers.contains(player.getUUID());
    }

    @VisibleForTesting
    public void addToRewardedPlayers(final Player player) {
        this.rewardedPlayers.add(player.getUUID());
        if (this.rewardedPlayers.size() > 128) {
            Iterator<UUID> iterator = this.rewardedPlayers.iterator();
            if (iterator.hasNext()) {
                iterator.next();
                iterator.remove();
            }
        }
        markChanged();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public long stateUpdatingResumesAt() {
        return this.stateUpdatingResumesAt;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void pauseStateUpdatingUntil(final long stateUpdatingResumesAt) {
        this.stateUpdatingResumesAt = stateUpdatingResumesAt;
        markChanged();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public List<ItemStack> getItemsToEject() {
        return this.itemsToEject;
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void markEjectionFinished() {
        this.totalEjectionsNeeded = 0;
        markChanged();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void setItemsToEject(final List<ItemStack> newItemsToEject) {
        this.itemsToEject.clear();
        this.itemsToEject.addAll(newItemsToEject);
        this.totalEjectionsNeeded = this.itemsToEject.size();
        markChanged();
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ItemStack getNextItemToEject() {
        if (this.itemsToEject.isEmpty()) {
            return ItemStack.EMPTY;
        }
        return (ItemStack) Objects.requireNonNullElse(this.itemsToEject.get(this.itemsToEject.size() - 1), ItemStack.EMPTY);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public ItemStack popNextItemToEject() {
        if (this.itemsToEject.isEmpty()) {
            return ItemStack.EMPTY;
        }
        markChanged();
        return (ItemStack) Objects.requireNonNullElse(this.itemsToEject.remove(this.itemsToEject.size() - 1), ItemStack.EMPTY);
    }

    /* JADX INFO: Access modifiers changed from: package-private */
    public void set(final VaultServerData from) {
        this.stateUpdatingResumesAt = from.stateUpdatingResumesAt();
        this.itemsToEject.clear();
        this.itemsToEject.addAll(from.itemsToEject);
        this.rewardedPlayers.clear();
        this.rewardedPlayers.addAll(from.rewardedPlayers);
    }

    private void markChanged() {
        this.isDirty = true;
    }

    public float ejectionProgress() {
        if (this.totalEjectionsNeeded == 1) {
            return 1.0f;
        }
        return 1.0f - Mth.inverseLerp(getItemsToEject().size(), 1.0f, this.totalEjectionsNeeded);
    }
}
