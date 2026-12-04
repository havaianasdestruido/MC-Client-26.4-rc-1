package net.minecraft.core.cauldron;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@FunctionalInterface
/* loaded from: client (1).jar:net/minecraft/core/cauldron/CauldronInteraction.class */
public interface CauldronInteraction {
    public static final CauldronInteraction DEFAULT = blockState, level, blockPos, player, interactionHand, itemStack -> {
        return InteractionResult.TRY_WITH_EMPTY_HAND;
    };

    InteractionResult interact(BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, ItemStack itemInHand);

    /* loaded from: client (1).jar:net/minecraft/core/cauldron/CauldronInteraction$Dispatcher.class */
    public static class Dispatcher {
        private final Map<TagKey<Item>, CauldronInteraction> tags = new HashMap();
        private final Map<Item, CauldronInteraction> items = new HashMap();

        /* JADX INFO: Access modifiers changed from: package-private */
        public void put(final Item item, final CauldronInteraction interaction) {
            this.items.put(item, interaction);
        }

        /* JADX INFO: Access modifiers changed from: package-private */
        public void put(final TagKey<Item> tag, final CauldronInteraction interaction) {
            this.tags.put(tag, interaction);
        }

        public CauldronInteraction get(final ItemStack itemStack) {
            for (Map.Entry<TagKey<Item>, CauldronInteraction> e : this.tags.entrySet()) {
                if (itemStack.is((TagKey) e.getKey())) {
                    return e.getValue();
                }
            }
            return this.items.getOrDefault(itemStack.getItem(), CauldronInteraction.DEFAULT);
        }
    }
}
