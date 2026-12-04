package net.minecraft.core.cauldron;

import com.mojang.serialization.Codec;
import java.util.function.Predicate;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.tags.FluidTags;
import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUtils;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.alchemy.Potions;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.ShulkerBoxBlock;
import net.minecraft.world.level.block.entity.BannerPatternLayers;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.material.FluidState;

/* loaded from: client (1).jar:net/minecraft/core/cauldron/CauldronInteractions.class */
public class CauldronInteractions {
    private static final ExtraCodecs.LateBoundIdMapper<String, CauldronInteraction.Dispatcher> ID_MAPPER = new ExtraCodecs.LateBoundIdMapper<>();
    public static final Codec<CauldronInteraction.Dispatcher> CODEC = ID_MAPPER.codec(Codec.STRING);
    public static final CauldronInteraction.Dispatcher EMPTY = newDispatcher("empty");
    public static final CauldronInteraction.Dispatcher WATER = newDispatcher("water");
    public static final CauldronInteraction.Dispatcher LAVA = newDispatcher("lava");
    public static final CauldronInteraction.Dispatcher POWDER_SNOW = newDispatcher("powder_snow");

    private static CauldronInteraction.Dispatcher newDispatcher(final String name) {
        CauldronInteraction.Dispatcher result = new CauldronInteraction.Dispatcher();
        ID_MAPPER.put(name, result);
        return result;
    }

    public static void bootStrap() {
        addDefaultInteractions(EMPTY);
        EMPTY.put(Items.POTION, blockState, level, pos, player, hand, itemInHand -> {
            PotionContents potion = (PotionContents) itemInHand.get(DataComponents.POTION_CONTENTS);
            if (potion == null || !potion.is(Potions.WATER)) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level.isClientSide()) {
                Item usedItem = itemInHand.getItem();
                player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, new ItemStack(Items.GLASS_BOTTLE)));
                player.awardStat(Stats.USE_CAULDRON);
                player.awardStat(Stats.ITEM_USED.get(usedItem));
                level.setBlockAndUpdate(pos, Blocks.WATER_CAULDRON.defaultBlockState());
                level.playSound((Entity) null, pos, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS);
                level.gameEvent((Entity) null, GameEvent.FLUID_PLACE, pos);
            }
            return InteractionResult.SUCCESS;
        });
        addDefaultInteractions(WATER);
        WATER.put(Items.BUCKET, state, level2, pos2, player2, hand2, itemInHand2 -> {
            return fillBucket(state, level2, pos2, player2, hand2, itemInHand2, new ItemStack(Items.WATER_BUCKET), s -> {
                return ((Integer) s.getValue(LayeredCauldronBlock.LEVEL)).intValue() == 3;
            }, SoundEvents.BUCKET_FILL);
        });
        WATER.put(Items.GLASS_BOTTLE, state2, level3, pos3, player3, hand3, itemInHand3 -> {
            if (!level3.isClientSide()) {
                Item usedItem = itemInHand3.getItem();
                player3.setItemInHand(hand3, ItemUtils.createFilledResult(itemInHand3, player3, PotionContents.createItemStack(Items.POTION, Potions.WATER)));
                player3.awardStat(Stats.USE_CAULDRON);
                player3.awardStat(Stats.ITEM_USED.get(usedItem));
                LayeredCauldronBlock.lowerFillLevel(state2, level3, pos3);
                level3.playSound((Entity) null, pos3, SoundEvents.BOTTLE_FILL, SoundSource.BLOCKS);
                level3.gameEvent((Entity) null, GameEvent.FLUID_PICKUP, pos3);
            }
            return InteractionResult.SUCCESS;
        });
        WATER.put(Items.POTION, state3, level4, pos4, player4, hand4, itemInHand4 -> {
            if (((Integer) state3.getValue(LayeredCauldronBlock.LEVEL)).intValue() == 3) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            PotionContents potion = (PotionContents) itemInHand4.get(DataComponents.POTION_CONTENTS);
            if (potion == null || !potion.is(Potions.WATER)) {
                return InteractionResult.TRY_WITH_EMPTY_HAND;
            }
            if (!level4.isClientSide()) {
                player4.setItemInHand(hand4, ItemUtils.createFilledResult(itemInHand4, player4, new ItemStack(Items.GLASS_BOTTLE)));
                player4.awardStat(Stats.USE_CAULDRON);
                player4.awardStat(Stats.ITEM_USED.get(itemInHand4.getItem()));
                level4.setBlockAndUpdate(pos4, state3.cycle(LayeredCauldronBlock.LEVEL));
                level4.playSound((Entity) null, pos4, SoundEvents.BOTTLE_EMPTY, SoundSource.BLOCKS);
                level4.gameEvent((Entity) null, GameEvent.FLUID_PLACE, pos4);
            }
            return InteractionResult.SUCCESS;
        });
        WATER.put(ItemTags.CAULDRON_CAN_REMOVE_DYE, CauldronInteractions::dyedItemIteration);
        Items.BANNER.forEach(banner -> {
            WATER.put(banner, CauldronInteractions::bannerInteraction);
        });
        Items.DYED_SHULKER_BOX.forEach(dyedShulkerBox -> {
            WATER.put(dyedShulkerBox, CauldronInteractions::shulkerBoxInteraction);
        });
        LAVA.put(Items.BUCKET, state4, level5, pos5, player5, hand5, itemInHand5 -> {
            return fillBucket(state4, level5, pos5, player5, hand5, itemInHand5, new ItemStack(Items.LAVA_BUCKET), blockState2 -> {
                return true;
            }, SoundEvents.BUCKET_FILL_LAVA);
        });
        addDefaultInteractions(LAVA);
        POWDER_SNOW.put(Items.BUCKET, state5, level6, pos6, player6, hand6, itemInHand6 -> {
            return fillBucket(state5, level6, pos6, player6, hand6, itemInHand6, new ItemStack(Items.POWDER_SNOW_BUCKET), s -> {
                return ((Integer) s.getValue(LayeredCauldronBlock.LEVEL)).intValue() == 3;
            }, SoundEvents.BUCKET_FILL_POWDER_SNOW);
        });
        addDefaultInteractions(POWDER_SNOW);
    }

    public static void addDefaultInteractions(final CauldronInteraction.Dispatcher interactionMap) {
        interactionMap.put(Items.LAVA_BUCKET, CauldronInteractions::fillLavaInteraction);
        interactionMap.put(Items.WATER_BUCKET, CauldronInteractions::fillWaterInteraction);
        interactionMap.put(Items.POWDER_SNOW_BUCKET, CauldronInteractions::fillPowderSnowInteraction);
    }

    public static InteractionResult fillBucket(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final ItemStack newItem, final Predicate<BlockState> canFill, final SoundEvent soundEvent) {
        if (!canFill.test(state)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            Item itemUsed = itemInHand.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, newItem));
            player.awardStat(Stats.USE_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(itemUsed));
            level.setBlockAndUpdate(pos, Blocks.CAULDRON.defaultBlockState());
            level.playSound((Entity) null, pos, soundEvent, SoundSource.BLOCKS);
            level.gameEvent((Entity) null, GameEvent.FLUID_PICKUP, pos);
        }
        return InteractionResult.SUCCESS;
    }

    public static InteractionResult emptyBucket(final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand, final BlockState newState, final SoundEvent soundEvent) {
        if (!level.isClientSide()) {
            Item itemUsed = itemInHand.getItem();
            player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, new ItemStack(Items.BUCKET)));
            player.awardStat(Stats.FILL_CAULDRON);
            player.awardStat(Stats.ITEM_USED.get(itemUsed));
            level.setBlockAndUpdate(pos, newState);
            level.playSound((Entity) null, pos, soundEvent, SoundSource.BLOCKS);
            level.gameEvent((Entity) null, GameEvent.FLUID_PLACE, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult fillWaterInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand) {
        return emptyBucket(level, pos, player, hand, itemInHand, Blocks.WATER_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY);
    }

    private static InteractionResult fillLavaInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand) {
        return isUnderWater(level, pos) ? InteractionResult.CONSUME : emptyBucket(level, pos, player, hand, itemInHand, Blocks.LAVA_CAULDRON.defaultBlockState(), SoundEvents.BUCKET_EMPTY_LAVA);
    }

    private static InteractionResult fillPowderSnowInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand) {
        return isUnderWater(level, pos) ? InteractionResult.CONSUME : emptyBucket(level, pos, player, hand, itemInHand, Blocks.POWDER_SNOW_CAULDRON.defaultBlockState().setValue(LayeredCauldronBlock.LEVEL, 3), SoundEvents.BUCKET_EMPTY_POWDER_SNOW.value());
    }

    private static InteractionResult shulkerBoxInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand) {
        Block block = Block.byItem(itemInHand.getItem());
        if (!(block instanceof ShulkerBoxBlock)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            ItemStack cleanedShulkerBox = itemInHand.transmuteCopy(Blocks.SHULKER_BOX, 1);
            player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, cleanedShulkerBox, false));
            player.awardStat(Stats.CLEAN_SHULKER_BOX);
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult bannerInteraction(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand) {
        BannerPatternLayers patterns = (BannerPatternLayers) itemInHand.getOrDefault(DataComponents.BANNER_PATTERNS, BannerPatternLayers.EMPTY);
        if (patterns.layers().isEmpty()) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            ItemStack cleanedBanner = itemInHand.copyWithCount(1);
            cleanedBanner.set(DataComponents.BANNER_PATTERNS, patterns.removeLast());
            player.setItemInHand(hand, ItemUtils.createFilledResult(itemInHand, player, cleanedBanner, false));
            player.awardStat(Stats.CLEAN_BANNER);
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static InteractionResult dyedItemIteration(final BlockState state, final Level level, final BlockPos pos, final Player player, final InteractionHand hand, final ItemStack itemInHand) {
        if (!itemInHand.has(DataComponents.DYED_COLOR)) {
            return InteractionResult.TRY_WITH_EMPTY_HAND;
        }
        if (!level.isClientSide()) {
            itemInHand.remove(DataComponents.DYED_COLOR);
            player.awardStat(Stats.CLEAN_ARMOR);
            LayeredCauldronBlock.lowerFillLevel(state, level, pos);
        }
        return InteractionResult.SUCCESS;
    }

    private static boolean isUnderWater(final Level level, final BlockPos pos) {
        FluidState fluidState = level.getFluidState(pos.above());
        return fluidState.is((TagKey) FluidTags.WATER);
    }
}
