package net.minecraft.world.inventory;

import net.minecraft.network.HashedPatchMap;
import net.minecraft.network.HashedStack;
import net.minecraft.world.item.ItemStack;

/* loaded from: client (1).jar:net/minecraft/world/inventory/RemoteSlot.class */
public interface RemoteSlot {
    public static final RemoteSlot PLACEHOLDER = new RemoteSlot() { // from class: net.minecraft.world.inventory.RemoteSlot.1
        @Override // net.minecraft.world.inventory.RemoteSlot
        public void receive(final HashedStack incoming) {
        }

        @Override // net.minecraft.world.inventory.RemoteSlot
        public void force(final ItemStack outgoing) {
        }

        @Override // net.minecraft.world.inventory.RemoteSlot
        public boolean matches(final ItemStack local) {
            return true;
        }
    };

    void force(ItemStack outgoing);

    void receive(HashedStack incoming);

    boolean matches(ItemStack local);

    /* loaded from: client (1).jar:net/minecraft/world/inventory/RemoteSlot$Synchronized.class */
    public static class Synchronized implements RemoteSlot {
        private final HashedPatchMap.HashGenerator hasher;
        private ItemStack remoteStack = null;
        private HashedStack remoteHash = null;

        public Synchronized(final HashedPatchMap.HashGenerator hasher) {
            this.hasher = hasher;
        }

        @Override // net.minecraft.world.inventory.RemoteSlot
        public void force(final ItemStack outgoing) {
            this.remoteStack = outgoing.copy();
            this.remoteHash = null;
        }

        @Override // net.minecraft.world.inventory.RemoteSlot
        public void receive(final HashedStack incoming) {
            this.remoteStack = null;
            this.remoteHash = incoming;
        }

        @Override // net.minecraft.world.inventory.RemoteSlot
        public boolean matches(final ItemStack local) {
            if (this.remoteStack != null) {
                return ItemStack.matches(this.remoteStack, local);
            }
            if (this.remoteHash != null && this.remoteHash.matches(local, this.hasher)) {
                this.remoteStack = local.copy();
                return true;
            }
            return false;
        }

        public void copyFrom(final Synchronized other) {
            this.remoteStack = other.remoteStack;
            this.remoteHash = other.remoteHash;
        }
    }
}
