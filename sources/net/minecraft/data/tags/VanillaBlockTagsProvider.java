package net.minecraft.data.tags;

import java.util.Objects;
import java.util.concurrent.CompletableFuture;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.references.BlockIds;
import net.minecraft.references.BlockItemId;
import net.minecraft.references.BlockItemIds;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.BlockItemTags;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/data/tags/VanillaBlockTagsProvider.class */
public class VanillaBlockTagsProvider extends TagsProvider<Block> {
    public VanillaBlockTagsProvider(final PackOutput output, final CompletableFuture<HolderLookup.Provider> lookupProvider) {
        super(output, Registries.BLOCK, lookupProvider);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.data.tags.TagsProvider
    /* renamed from: tag */
    public TagAppender<Block> tag2(final TagKey<Block> tag) {
        return new BlockItemTagAppender<Block>(this, super.tag((TagKey) tag)) { // from class: net.minecraft.data.tags.VanillaBlockTagsProvider.1
            {
                Objects.requireNonNull(this);
            }

            @Override // net.minecraft.data.tags.BlockItemTagAppender
            protected ResourceKey<Block> convertElement(final BlockItemId element) {
                return element.block();
            }
        };
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r0v1014, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v102, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1049, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v106, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1064, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1067, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1070, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1074, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1086, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v1095, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v115, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v118, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v121, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v136, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v139, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v142, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v145, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v153, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v156, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v175, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v184, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v199, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v205, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v213, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v219, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v222, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v225, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v235, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v241, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v244, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v247, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v26, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v263, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v271, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v292, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v299, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v30, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v302, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v306, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v34, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v350, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v37, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v377, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v380, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v408, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v42, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v451, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v462, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v474, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v477, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v480, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v483, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v486, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v489, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v52, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v527, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v535, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v540, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v548, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v55, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v555, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v558, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v563, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v566, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v569, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v572, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v575, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v584, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v59, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v595, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v598, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v6, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v629, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v63, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v632, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v635, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v649, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v652, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v66, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v677, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v680, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v686, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v699, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v70, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v712, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v747, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v758, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v761, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v786, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v789, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v809, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v815, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v819, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v824, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v827, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v830, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v834, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v840, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v855, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v864, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v870, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v876, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v889, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v897, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v900, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v903, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v910, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v913, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v916, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v922, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v925, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v93, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v933, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v936, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v939, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v942, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v945, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    /* JADX WARN: Type inference failed for: r0v948, types: [net.minecraft.data.tags.BlockItemTagAppender] */
    @Override // net.minecraft.data.tags.TagsProvider
    protected void addTags(final HolderLookup.Provider registries) {
        new VanillaBlockItemTagsProvider(tagId -> {
            return BlockItemTagsProvider.wrapForBlocks(tag2(tagId.block()));
        }).run();
        tag2(BlockTags.MOB_INTERACTABLE_DOORS).addTag(BlockTags.WOODEN_DOORS).addAllBlockItems(BlockItemIds.COPPER_DOOR);
        tag2(BlockTags.OVERWORLD_NATURAL_LOGS).add(BlockItemIds.ACACIA_LOG).add(BlockItemIds.BIRCH_LOG).add(BlockItemIds.OAK_LOG).add(BlockItemIds.JUNGLE_LOG).add(BlockItemIds.SPRUCE_LOG).add(BlockItemIds.DARK_OAK_LOG).add(BlockItemIds.PALE_OAK_LOG).add(BlockItemIds.MANGROVE_LOG).add(BlockItemIds.CHERRY_LOG).add(BlockItemIds.POPLAR_LOG);
        tag2(BlockTags.ENDERMAN_HOLDABLE).addTag(BlockTags.SMALL_FLOWERS).addTag((TagKey) BlockTags.DIRT).addTag((TagKey) BlockTags.MUD).addTag((TagKey) BlockTags.MOSS_BLOCKS).addTag((TagKey) BlockTags.GRASS_BLOCKS).add(BlockItemIds.SAND, BlockItemIds.RED_SAND, BlockItemIds.GRAVEL, BlockItemIds.BROWN_MUSHROOM, BlockItemIds.RED_MUSHROOM, BlockItemIds.TNT, BlockItemIds.CACTUS, BlockItemIds.CLAY, BlockItemIds.PUMPKIN, BlockItemIds.CARVED_PUMPKIN, BlockItemIds.MELON, BlockItemIds.CRIMSON_FUNGUS, BlockItemIds.CRIMSON_NYLIUM, BlockItemIds.CRIMSON_ROOTS, BlockItemIds.WARPED_FUNGUS, BlockItemIds.WARPED_NYLIUM, BlockItemIds.WARPED_ROOTS, BlockItemIds.CACTUS_FLOWER);
        tag2(BlockTags.FLOWER_POTS).add(BlockItemIds.FLOWER_POT).add(BlockIds.POTTED_OPEN_EYEBLOSSOM, BlockIds.POTTED_CLOSED_EYEBLOSSOM, BlockIds.POTTED_POPPY, BlockIds.POTTED_BLUE_ORCHID, BlockIds.POTTED_ALLIUM, BlockIds.POTTED_AZURE_BLUET, BlockIds.POTTED_RED_TULIP, BlockIds.POTTED_ORANGE_TULIP, BlockIds.POTTED_WHITE_TULIP, BlockIds.POTTED_PINK_TULIP, BlockIds.POTTED_OXEYE_DAISY, BlockIds.POTTED_DANDELION, BlockIds.POTTED_OAK_SAPLING, BlockIds.POTTED_SPRUCE_SAPLING, BlockIds.POTTED_BIRCH_SAPLING, BlockIds.POTTED_JUNGLE_SAPLING, BlockIds.POTTED_ACACIA_SAPLING, BlockIds.POTTED_DARK_OAK_SAPLING, BlockIds.POTTED_PALE_OAK_SAPLING, BlockIds.POTTED_RED_MUSHROOM, BlockIds.POTTED_BROWN_MUSHROOM, BlockIds.POTTED_DEAD_BUSH, BlockIds.POTTED_FERN, BlockIds.POTTED_CACTUS, BlockIds.POTTED_CORNFLOWER, BlockIds.POTTED_LILY_OF_THE_VALLEY, BlockIds.POTTED_WITHER_ROSE, BlockIds.POTTED_BAMBOO, BlockIds.POTTED_CRIMSON_FUNGUS, BlockIds.POTTED_WARPED_FUNGUS, BlockIds.POTTED_CRIMSON_ROOTS, BlockIds.POTTED_WARPED_ROOTS, BlockIds.POTTED_AZALEA_BUSH, BlockIds.POTTED_FLOWERING_AZALEA_BUSH, BlockIds.POTTED_MANGROVE_PROPAGULE, BlockIds.POTTED_CHERRY_SAPLING, BlockIds.POTTED_TORCHFLOWER, BlockIds.POTTED_GOLDEN_DANDELION, BlockIds.POTTED_POPLAR_SAPLING);
        tag2(BlockTags.BANNERS).addAllBlockItems(BlockItemIds.BANNER).addAll(BlockIds.WALL_BANNER);
        tag2(BlockTags.STONE_PRESSURE_PLATES).add(BlockItemIds.STONE_PRESSURE_PLATE, BlockItemIds.POLISHED_BLACKSTONE_PRESSURE_PLATE);
        tag2(BlockTags.PRESSURE_PLATES).add(BlockItemIds.LIGHT_WEIGHTED_PRESSURE_PLATE, BlockItemIds.HEAVY_WEIGHTED_PRESSURE_PLATE).addTag((TagKey) BlockTags.WOODEN_PRESSURE_PLATES).addTag((TagKey) BlockTags.STONE_PRESSURE_PLATES);
        tag2(BlockTags.CORAL_PLANTS).add(BlockItemIds.TUBE_CORAL, BlockItemIds.BRAIN_CORAL, BlockItemIds.BUBBLE_CORAL, BlockItemIds.FIRE_CORAL, BlockItemIds.HORN_CORAL);
        tag2(BlockTags.CORALS).addTag(BlockTags.CORAL_PLANTS).add(BlockItemIds.TUBE_CORAL_FAN, BlockItemIds.BRAIN_CORAL_FAN, BlockItemIds.BUBBLE_CORAL_FAN, BlockItemIds.FIRE_CORAL_FAN, BlockItemIds.HORN_CORAL_FAN);
        tag2(BlockTags.WALL_CORALS).add(BlockIds.TUBE_CORAL_WALL_FAN, BlockIds.BRAIN_CORAL_WALL_FAN, BlockIds.BUBBLE_CORAL_WALL_FAN, BlockIds.FIRE_CORAL_WALL_FAN, BlockIds.HORN_CORAL_WALL_FAN);
        tag2(BlockTags.CORAL_BLOCKS).add(BlockItemIds.TUBE_CORAL_BLOCK, BlockItemIds.BRAIN_CORAL_BLOCK, BlockItemIds.BUBBLE_CORAL_BLOCK, BlockItemIds.FIRE_CORAL_BLOCK, BlockItemIds.HORN_CORAL_BLOCK);
        tag2(BlockTags.ICE).add(BlockItemIds.ICE, BlockItemIds.PACKED_ICE, BlockItemIds.PACKED_ICE_BRICKS, BlockItemIds.CHISELED_PACKED_ICE, BlockItemIds.BLUE_ICE, BlockItemIds.BRITTLE_ICE).add((ResourceKey) BlockIds.FROSTED_ICE);
        tag2(BlockTags.FACE_OCCLUDING_ICE_BLOCKS).add(BlockItemIds.ICE, BlockItemIds.BRITTLE_ICE).add((ResourceKey) BlockIds.FROSTED_ICE);
        tag2(BlockTags.VALID_SPAWN).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.PODZOL);
        tag2(BlockTags.IMPERMEABLE).addAllBlockItems(BlockItemIds.STAINED_GLASS).add(BlockItemIds.GLASS, BlockItemIds.TINTED_GLASS, BlockItemIds.BARRIER);
        tag2(BlockTags.UNDERWATER_BONEMEALS).add(BlockItemIds.SEAGRASS).addTag((TagKey) BlockTags.CORALS).addTag((TagKey) BlockTags.WALL_CORALS);
        tag2(BlockTags.WALL_SIGNS).add(BlockIds.OAK_WALL_SIGN, BlockIds.SPRUCE_WALL_SIGN, BlockIds.BIRCH_WALL_SIGN, BlockIds.ACACIA_WALL_SIGN, BlockIds.JUNGLE_WALL_SIGN, BlockIds.DARK_OAK_WALL_SIGN, BlockIds.PALE_OAK_WALL_SIGN, BlockIds.CRIMSON_WALL_SIGN, BlockIds.WARPED_WALL_SIGN, BlockIds.MANGROVE_WALL_SIGN, BlockIds.BAMBOO_WALL_SIGN, BlockIds.CHERRY_WALL_SIGN, BlockIds.POPLAR_WALL_SIGN);
        tag2(BlockTags.SIGNS).addTag(BlockTags.STANDING_SIGNS).addTag((TagKey) BlockTags.WALL_SIGNS);
        tag2(BlockTags.WALL_HANGING_SIGNS).add(BlockIds.OAK_WALL_HANGING_SIGN, BlockIds.SPRUCE_WALL_HANGING_SIGN, BlockIds.BIRCH_WALL_HANGING_SIGN, BlockIds.ACACIA_WALL_HANGING_SIGN, BlockIds.CHERRY_WALL_HANGING_SIGN, BlockIds.JUNGLE_WALL_HANGING_SIGN, BlockIds.DARK_OAK_WALL_HANGING_SIGN, BlockIds.PALE_OAK_WALL_HANGING_SIGN, BlockIds.CRIMSON_WALL_HANGING_SIGN, BlockIds.WARPED_WALL_HANGING_SIGN, BlockIds.MANGROVE_WALL_HANGING_SIGN, BlockIds.BAMBOO_WALL_HANGING_SIGN, BlockIds.POPLAR_WALL_HANGING_SIGN);
        tag2(BlockTags.ALL_HANGING_SIGNS).addTag(BlockTags.CEILING_HANGING_SIGNS).addTag((TagKey) BlockTags.WALL_HANGING_SIGNS);
        tag2(BlockTags.ALL_SIGNS).addTag(BlockTags.SIGNS).addTag((TagKey) BlockTags.ALL_HANGING_SIGNS);
        tag2(BlockTags.DRAGON_IMMUNE).add(BlockItemIds.BARRIER, BlockItemIds.BEDROCK).add((ResourceKey) BlockIds.END_PORTAL).add(BlockItemIds.END_PORTAL_FRAME).add((ResourceKey) BlockIds.END_GATEWAY).add(BlockItemIds.COMMAND_BLOCK, BlockItemIds.REPEATING_COMMAND_BLOCK, BlockItemIds.CHAIN_COMMAND_BLOCK, BlockItemIds.STRUCTURE_BLOCK, BlockItemIds.JIGSAW).add((ResourceKey) BlockIds.MOVING_PISTON).add(BlockItemIds.OBSIDIAN, BlockItemIds.CRYING_OBSIDIAN, BlockItemIds.END_STONE, BlockItemIds.IRON_BARS, BlockItemIds.RESPAWN_ANCHOR, BlockItemIds.REINFORCED_DEEPSLATE, BlockItemIds.TEST_BLOCK, BlockItemIds.TEST_INSTANCE_BLOCK);
        tag2(BlockTags.DRAGON_TRANSPARENT).add(BlockItemIds.LIGHT).addTag((TagKey) BlockTags.FIRE);
        tag2(BlockTags.WITHER_IMMUNE).add(BlockItemIds.BARRIER, BlockItemIds.BEDROCK).add((ResourceKey) BlockIds.END_PORTAL).add(BlockItemIds.END_PORTAL_FRAME).add((ResourceKey) BlockIds.END_GATEWAY).add(BlockItemIds.COMMAND_BLOCK, BlockItemIds.REPEATING_COMMAND_BLOCK, BlockItemIds.CHAIN_COMMAND_BLOCK, BlockItemIds.STRUCTURE_BLOCK, BlockItemIds.JIGSAW).add((ResourceKey) BlockIds.MOVING_PISTON).add(BlockItemIds.LIGHT, BlockItemIds.REINFORCED_DEEPSLATE, BlockItemIds.TEST_BLOCK, BlockItemIds.TEST_INSTANCE_BLOCK);
        tag2(BlockTags.WITHER_SUMMON_BASE_BLOCKS).add(BlockItemIds.SOUL_SAND, BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.BEEHIVES).add(BlockItemIds.BEE_NEST, BlockItemIds.BEEHIVE);
        tag2(BlockTags.CROPS).add(BlockItemIds.BEETROOT_CROP, BlockItemIds.CARROT_CROP, BlockItemIds.POTATO_CROP, BlockItemIds.WHEAT_CROP, BlockItemIds.MELON_CROP, BlockItemIds.PUMPKIN_CROP, BlockItemIds.TORCHFLOWER_CROP, BlockItemIds.PITCHER_CROP);
        tag2(BlockTags.BEE_GROWABLES).addTag(BlockTags.CROPS).add(BlockItemIds.SWEET_BERRY_CROP).add(BlockItemIds.GLOW_BERRY_CROP).add((ResourceKey) BlockIds.CAVE_VINES_PLANT);
        tag2(BlockTags.PORTALS).add(BlockIds.NETHER_PORTAL, BlockIds.END_PORTAL, BlockIds.END_GATEWAY);
        tag2(BlockTags.FIRE).add(BlockIds.FIRE, BlockIds.SOUL_FIRE);
        tag2(BlockTags.NYLIUM).add(BlockItemIds.CRIMSON_NYLIUM, BlockItemIds.WARPED_NYLIUM);
        tag2(BlockTags.BEACON_BASE_BLOCKS).add(BlockItemIds.NETHERITE_BLOCK, BlockItemIds.EMERALD_BLOCK, BlockItemIds.DIAMOND_BLOCK, BlockItemIds.GOLD_BLOCK, BlockItemIds.IRON_BLOCK);
        tag2(BlockTags.SOUL_SPEED_BLOCKS).add(BlockItemIds.SOUL_SAND, BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.WALL_POST_OVERRIDE).add(BlockItemIds.TORCH, BlockItemIds.SOUL_TORCH, BlockItemIds.REDSTONE_TORCH, BlockItemIds.COPPER_TORCH, BlockItemIds.TRIPWIRE).addTag((TagKey) BlockTags.SIGNS).addTag((TagKey) BlockTags.BANNERS).addTag((TagKey) BlockTags.PRESSURE_PLATES).add(BlockItemIds.CACTUS_FLOWER).add(BlockItemIds.BROWN_MUSHROOM, BlockItemIds.RED_MUSHROOM);
        tag2(BlockTags.WALL_SIDE_SHAPE_OVERRIDE).add(BlockItemIds.HONEY_BLOCK);
        tag2(BlockTags.CLIMBABLE).add(BlockItemIds.LADDER, BlockItemIds.VINE, BlockItemIds.SCAFFOLDING, BlockItemIds.WEEPING_VINES).add((ResourceKey) BlockIds.WEEPING_VINES_PLANT).add(BlockItemIds.TWISTING_VINES).add((ResourceKey) BlockIds.TWISTING_VINES_PLANT).add(BlockItemIds.GLOW_BERRY_CROP).add((ResourceKey) BlockIds.CAVE_VINES_PLANT);
        tag2(BlockTags.FALL_DAMAGE_RESETTING).addTag(BlockTags.CLIMBABLE).add(BlockItemIds.SWEET_BERRY_CROP, BlockItemIds.COBWEB);
        tag2(BlockTags.PIGLIN_REPELLENTS).add(BlockIds.SOUL_FIRE).add(BlockItemIds.SOUL_TORCH).add(BlockItemIds.SOUL_LANTERN).add((ResourceKey) BlockIds.SOUL_WALL_TORCH).add(BlockItemIds.SOUL_CAMPFIRE);
        tag2(BlockTags.HOGLIN_REPELLENTS).add(BlockItemIds.WARPED_FUNGUS).add((ResourceKey) BlockIds.POTTED_WARPED_FUNGUS).add((ResourceKey) BlockIds.NETHER_PORTAL).add(BlockItemIds.RESPAWN_ANCHOR);
        tag2(BlockTags.STRIDER_WARM_BLOCKS).add(BlockIds.LAVA);
        tag2(BlockTags.CAMPFIRES).add(BlockItemIds.CAMPFIRE, BlockItemIds.SOUL_CAMPFIRE);
        tag2(BlockTags.GUARDED_BY_PIGLINS).addTag(BlockTags.COPPER_CHESTS).add(BlockItemIds.GOLD_BLOCK, BlockItemIds.BARREL, BlockItemIds.CHEST, BlockItemIds.ENDER_CHEST, BlockItemIds.GILDED_BLACKSTONE, BlockItemIds.TRAPPED_CHEST, BlockItemIds.RAW_GOLD_BLOCK).addTag((TagKey) BlockTags.SHULKER_BOXES).addTag((TagKey) BlockTags.GOLD_ORES);
        tag2(BlockTags.PREVENT_MOB_SPAWNING_INSIDE).addTag(BlockTags.RAILS);
        tag2(BlockTags.UNSTABLE_BOTTOM_CENTER).addTag(BlockTags.FENCE_GATES);
        tag2(BlockTags.EDIBLE_FOR_SHEEP).add(BlockItemIds.SHORT_GRASS).add(BlockItemIds.SHORT_DRY_GRASS).add(BlockItemIds.TALL_DRY_GRASS).add(BlockItemIds.FERN);
        tag2(BlockTags.CAN_GLIDE_THROUGH).add(BlockItemIds.VINE).add(BlockItemIds.TWISTING_VINES).add((ResourceKey) BlockIds.TWISTING_VINES_PLANT).add(BlockItemIds.WEEPING_VINES).add((ResourceKey) BlockIds.WEEPING_VINES_PLANT).addTag((TagKey) BlockTags.CAVE_VINES);
        tag2(BlockTags.CAUSES_PERIODIC_GEYSER_ERUPTIONS).add(BlockItemIds.MAGMA_BLOCK);
        tag2(BlockTags.CAUSES_CONTINUOUS_GEYSER_ERUPTIONS).add(BlockIds.LAVA);
        tag2(BlockTags.NETHER_PORTAL_FRAME).add(BlockItemIds.OBSIDIAN);
        tag2(BlockTags.CONDUIT_EFFECT_BLOCK).add(BlockItemIds.PRISMARINE, BlockItemIds.PRISMARINE_BRICKS, BlockItemIds.SEA_LANTERN, BlockItemIds.DARK_PRISMARINE);
        tag2(BlockTags.INFINIBURN_OVERWORLD).add(BlockItemIds.NETHERRACK, BlockItemIds.MAGMA_BLOCK);
        tag2(BlockTags.INFINIBURN_NETHER).addTag(BlockTags.INFINIBURN_OVERWORLD);
        tag2(BlockTags.INFINIBURN_END).addTag(BlockTags.INFINIBURN_OVERWORLD).add(BlockItemIds.BEDROCK);
        tag2(BlockTags.STONE_ORE_REPLACEABLES).add(BlockItemIds.STONE).add(BlockItemIds.GRANITE).add(BlockItemIds.DIORITE).add(BlockItemIds.ANDESITE);
        tag2(BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES).add(BlockItemIds.TUFF);
        tag2(BlockTags.DEEPSLATE_ORE_REPLACEABLES).add(BlockItemIds.DEEPSLATE);
        tag2(BlockTags.ICE_CAVE_ORE_REPLACEABLES).add(BlockItemIds.CALCITE).add(BlockItemIds.PACKED_ICE);
        tag2(BlockTags.ICE_CREVASSE_REPLACEABLES).addTag(BlockTags.STONE_ORE_REPLACEABLES).addTag((TagKey) BlockTags.DEEPSLATE_ORE_REPLACEABLES).addTag((TagKey) BlockTags.HEIGHT_SPECIFIC_ORE_REPLACEABLES).addTag((TagKey) BlockTags.ICE_CAVE_ORE_REPLACEABLES);
        tag2(BlockTags.SUBSTRATE_OVERWORLD).addTag(BlockTags.DIRT).addTag((TagKey) BlockTags.MUD).addTag((TagKey) BlockTags.MOSS_BLOCKS).addTag((TagKey) BlockTags.GRASS_BLOCKS);
        tag2(BlockTags.BASE_STONE_OVERWORLD).add(BlockItemIds.STONE).add(BlockItemIds.GRANITE).add(BlockItemIds.DIORITE).add(BlockItemIds.ANDESITE).add(BlockItemIds.TUFF).add(BlockItemIds.DEEPSLATE);
        tag2(BlockTags.BASE_STONE_NETHER).add(BlockItemIds.NETHERRACK).add(BlockItemIds.BASALT).add(BlockItemIds.BLACKSTONE);
        tag2(BlockTags.BENEATH_TREE_PODZOL_REPLACEABLE).addTag(BlockTags.SUBSTRATE_OVERWORLD);
        tag2(BlockTags.BENEATH_BAMBOO_PODZOL_REPLACEABLE).addTag(BlockTags.SUBSTRATE_OVERWORLD);
        tag2(BlockTags.CANNOT_REPLACE_BELOW_TREE_TRUNK).addTag(BlockTags.DIRT).addTag((TagKey) BlockTags.MUD).addTag((TagKey) BlockTags.MOSS_BLOCKS).add(BlockItemIds.PODZOL);
        tag2(BlockTags.CANNOT_PLACE_BASALT_PILLAR_ON).add(BlockIds.LAVA).add(BlockItemIds.BEDROCK, BlockItemIds.MAGMA_BLOCK, BlockItemIds.SOUL_SAND, BlockItemIds.NETHER_BRICKS, BlockItemIds.NETHER_BRICK_FENCE, BlockItemIds.NETHER_BRICK_STAIRS, BlockItemIds.NETHER_WART, BlockItemIds.CHEST, BlockItemIds.SPAWNER);
        tag2(BlockTags.UNCARVABLE).add(BlockItemIds.BEDROCK);
        tag2(BlockTags.CANDLE_CAKES).add(BlockIds.CANDLE_CAKE).addAll(BlockIds.DYED_CANDLE_CAKE);
        tag2(BlockTags.CRYSTAL_SOUND_BLOCKS).add(BlockItemIds.AMETHYST_BLOCK, BlockItemIds.BUDDING_AMETHYST);
        tag2(BlockTags.CAULDRONS).add(BlockItemIds.CAULDRON).add(BlockIds.WATER_CAULDRON, BlockIds.LAVA_CAULDRON, BlockIds.POWDER_SNOW_CAULDRON);
        tag2(BlockTags.INSIDE_STEP_SOUND_BLOCKS).add(BlockItemIds.POWDER_SNOW, BlockItemIds.SCULK_VEIN, BlockItemIds.GLOW_LICHEN, BlockItemIds.LILY_PAD, BlockItemIds.SMALL_AMETHYST_BUD, BlockItemIds.PINK_PETALS, BlockItemIds.WILDFLOWERS, BlockItemIds.LEAF_LITTER);
        tag2(BlockTags.COMBINATION_STEP_SOUND_BLOCKS).addTag(BlockTags.WOOL_CARPETS).add(BlockItemIds.MOSS_CARPET, BlockItemIds.PALE_MOSS_CARPET, BlockItemIds.SNOW, BlockItemIds.NETHER_SPROUTS, BlockItemIds.WARPED_ROOTS, BlockItemIds.CRIMSON_ROOTS, BlockItemIds.RESIN_CLUMP);
        tag2(BlockTags.DRIPSTONE_REPLACEABLE).addTag(BlockTags.BASE_STONE_OVERWORLD);
        tag2(BlockTags.CAVE_VINES).add(BlockIds.CAVE_VINES_PLANT).add(BlockItemIds.GLOW_BERRY_CROP);
        tag2(BlockTags.MOSS_REPLACEABLE).addTag(BlockTags.BASE_STONE_OVERWORLD).addTag((TagKey) BlockTags.CAVE_VINES).addTag((TagKey) BlockTags.DIRT).addTag((TagKey) BlockTags.MUD).addTag((TagKey) BlockTags.MOSS_BLOCKS).addTag((TagKey) BlockTags.GRASS_BLOCKS);
        tag2(BlockTags.LUSH_GROUND_REPLACEABLE).addTag(BlockTags.MOSS_REPLACEABLE).add(BlockItemIds.CLAY).add(BlockItemIds.GRAVEL).add(BlockItemIds.SAND);
        tag2(BlockTags.AZALEA_ROOT_REPLACEABLE).addTag(BlockTags.BASE_STONE_OVERWORLD).addTag((TagKey) BlockTags.SUBSTRATE_OVERWORLD).addTag((TagKey) BlockTags.TERRACOTTA).add(BlockItemIds.RED_SAND).add(BlockItemIds.CLAY).add(BlockItemIds.GRAVEL).add(BlockItemIds.SAND).add(BlockItemIds.SNOW_BLOCK).add(BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.ICE_SPIKE_REPLACEABLE).addTag(BlockTags.SUBSTRATE_OVERWORLD).add(BlockItemIds.SNOW_BLOCK).add(BlockItemIds.ICE);
        tag2(BlockTags.LARGE_ICICLE_REPLACEABLE).add(BlockItemIds.CALCITE).add(BlockItemIds.STONE).add(BlockItemIds.DEEPSLATE).add(BlockItemIds.PACKED_ICE);
        tag2(BlockTags.FOREST_ROCK_CAN_PLACE_ON).addTag(BlockTags.SUBSTRATE_OVERWORLD).addTag((TagKey) BlockTags.BASE_STONE_OVERWORLD);
        tag2(BlockTags.HUGE_BROWN_MUSHROOM_CAN_PLACE_ON).addTag(BlockTags.SUBSTRATE_OVERWORLD).add(BlockItemIds.MYCELIUM).add(BlockItemIds.PODZOL).add(BlockItemIds.CRIMSON_NYLIUM).add(BlockItemIds.WARPED_NYLIUM);
        tag2(BlockTags.HUGE_RED_MUSHROOM_CAN_PLACE_ON).addTag(BlockTags.SUBSTRATE_OVERWORLD).add(BlockItemIds.MYCELIUM).add(BlockItemIds.PODZOL).add(BlockItemIds.CRIMSON_NYLIUM).add(BlockItemIds.WARPED_NYLIUM);
        tag2(BlockTags.OCCLUDES_VIBRATION_SIGNALS).addTag(BlockTags.WOOL);
        tag2(BlockTags.SNOW).add(BlockItemIds.SNOW, BlockItemIds.SNOW_BLOCK, BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.MINEABLE_WITH_AXE).add(BlockItemIds.NOTE_BLOCK, BlockItemIds.BAMBOO, BlockItemIds.BARREL, BlockItemIds.BEE_NEST, BlockItemIds.BEEHIVE).add((ResourceKey) BlockIds.BIG_DRIPLEAF_STEM).add(BlockItemIds.BIG_DRIPLEAF, BlockItemIds.BOOKSHELF, BlockItemIds.BROWN_MUSHROOM_BLOCK, BlockItemIds.CAMPFIRE, BlockItemIds.CARTOGRAPHY_TABLE, BlockItemIds.CARVED_PUMPKIN, BlockItemIds.CHEST, BlockItemIds.CHORUS_FLOWER, BlockItemIds.CHORUS_PLANT, BlockItemIds.COCOA_CROP, BlockItemIds.COMPOSTER, BlockItemIds.CRAFTING_TABLE, BlockItemIds.DAYLIGHT_DETECTOR, BlockItemIds.FLETCHING_TABLE, BlockItemIds.GLOW_LICHEN, BlockItemIds.JACK_O_LANTERN, BlockItemIds.JUKEBOX, BlockItemIds.LADDER, BlockItemIds.LECTERN, BlockItemIds.LOOM, BlockItemIds.MELON, BlockItemIds.MUSHROOM_STEM, BlockItemIds.PUMPKIN, BlockItemIds.RED_MUSHROOM_BLOCK, BlockItemIds.SMITHING_TABLE, BlockItemIds.SOUL_CAMPFIRE, BlockItemIds.TRAPPED_CHEST, BlockItemIds.VINE).addTag((TagKey) BlockTags.BANNERS).addTag((TagKey) BlockTags.FENCE_GATES).addTag((TagKey) BlockTags.LOGS).addTag((TagKey) BlockTags.PLANKS).addTag((TagKey) BlockTags.SIGNS).addTag((TagKey) BlockTags.WOODEN_BUTTONS).addTag((TagKey) BlockTags.WOODEN_DOORS).addTag((TagKey) BlockTags.WOODEN_FENCES).addTag((TagKey) BlockTags.WOODEN_PRESSURE_PLATES).addTag((TagKey) BlockTags.WOODEN_SLABS).addTag((TagKey) BlockTags.WOODEN_STAIRS).addTag((TagKey) BlockTags.WOODEN_TRAPDOORS).add(BlockItemIds.MANGROVE_ROOTS).addTag((TagKey) BlockTags.ALL_HANGING_SIGNS).add(BlockItemIds.BAMBOO_MOSAIC, BlockItemIds.BAMBOO_MOSAIC_SLAB, BlockItemIds.BAMBOO_MOSAIC_STAIRS).addTag((TagKey) BlockTags.BAMBOO_BLOCKS).add(BlockItemIds.CHISELED_BOOKSHELF).addTag((TagKey) BlockTags.WOODEN_SHELVES).add(BlockItemIds.CREAKING_HEART);
        tag2(BlockTags.MINEABLE_WITH_HOE).addTag(BlockTags.LEAVES).add(BlockItemIds.NETHER_WART_BLOCK, BlockItemIds.WARPED_WART_BLOCK, BlockItemIds.HAY_BLOCK, BlockItemIds.DRIED_KELP_BLOCK, BlockItemIds.TARGET, BlockItemIds.SHROOMLIGHT, BlockItemIds.SPONGE, BlockItemIds.WET_SPONGE, BlockItemIds.SCULK_SENSOR, BlockItemIds.CALIBRATED_SCULK_SENSOR, BlockItemIds.MOSS_BLOCK, BlockItemIds.MOSS_CARPET, BlockItemIds.PALE_MOSS_BLOCK, BlockItemIds.PALE_MOSS_CARPET, BlockItemIds.SCULK, BlockItemIds.SCULK_CATALYST, BlockItemIds.SCULK_VEIN, BlockItemIds.SCULK_SHRIEKER, BlockItemIds.STRAW_BED);
        tag2(BlockTags.MINEABLE_WITH_PICKAXE).add(BlockItemIds.STONE, BlockItemIds.GRANITE, BlockItemIds.POLISHED_GRANITE, BlockItemIds.DIORITE, BlockItemIds.POLISHED_DIORITE, BlockItemIds.ANDESITE, BlockItemIds.POLISHED_ANDESITE, BlockItemIds.COBBLESTONE, BlockItemIds.GOLD_ORE, BlockItemIds.DEEPSLATE_GOLD_ORE, BlockItemIds.IRON_ORE, BlockItemIds.DEEPSLATE_IRON_ORE, BlockItemIds.COAL_ORE, BlockItemIds.DEEPSLATE_COAL_ORE, BlockItemIds.NETHER_GOLD_ORE, BlockItemIds.LAPIS_ORE, BlockItemIds.DEEPSLATE_LAPIS_ORE, BlockItemIds.LAPIS_BLOCK, BlockItemIds.DISPENSER, BlockItemIds.SANDSTONE, BlockItemIds.CHISELED_SANDSTONE, BlockItemIds.CUT_SANDSTONE, BlockItemIds.GOLD_BLOCK, BlockItemIds.IRON_BLOCK, BlockItemIds.BRICKS, BlockItemIds.MOSSY_COBBLESTONE, BlockItemIds.OBSIDIAN, BlockItemIds.SPAWNER, BlockItemIds.DIAMOND_ORE, BlockItemIds.DEEPSLATE_DIAMOND_ORE, BlockItemIds.DIAMOND_BLOCK, BlockItemIds.FURNACE, BlockItemIds.COBBLESTONE_STAIRS, BlockItemIds.STONE_PRESSURE_PLATE, BlockItemIds.IRON_DOOR, BlockItemIds.REDSTONE_ORE, BlockItemIds.DEEPSLATE_REDSTONE_ORE, BlockItemIds.NETHERRACK, BlockItemIds.BASALT, BlockItemIds.POLISHED_BASALT, BlockItemIds.STONE_BRICKS, BlockItemIds.MOSSY_STONE_BRICKS, BlockItemIds.CRACKED_STONE_BRICKS, BlockItemIds.CHISELED_STONE_BRICKS, BlockItemIds.BRICK_STAIRS, BlockItemIds.STONE_BRICK_STAIRS, BlockItemIds.NETHER_BRICKS, BlockItemIds.NETHER_BRICK_FENCE, BlockItemIds.NETHER_BRICK_STAIRS, BlockItemIds.ENCHANTING_TABLE, BlockItemIds.BREWING_STAND, BlockItemIds.END_STONE, BlockItemIds.SANDSTONE_STAIRS, BlockItemIds.EMERALD_ORE, BlockItemIds.DEEPSLATE_EMERALD_ORE, BlockItemIds.ENDER_CHEST, BlockItemIds.EMERALD_BLOCK, BlockItemIds.LIGHT_WEIGHTED_PRESSURE_PLATE, BlockItemIds.HEAVY_WEIGHTED_PRESSURE_PLATE, BlockItemIds.REDSTONE_BLOCK, BlockItemIds.NETHER_QUARTZ_ORE, BlockItemIds.HOPPER, BlockItemIds.QUARTZ_BLOCK, BlockItemIds.CHISELED_QUARTZ_BLOCK, BlockItemIds.QUARTZ_PILLAR, BlockItemIds.QUARTZ_STAIRS, BlockItemIds.DROPPER, BlockItemIds.IRON_TRAPDOOR, BlockItemIds.PRISMARINE, BlockItemIds.PRISMARINE_BRICKS, BlockItemIds.DARK_PRISMARINE, BlockItemIds.PRISMARINE_STAIRS, BlockItemIds.PRISMARINE_BRICK_STAIRS, BlockItemIds.DARK_PRISMARINE_STAIRS, BlockItemIds.PRISMARINE_SLAB, BlockItemIds.PRISMARINE_BRICK_SLAB, BlockItemIds.DARK_PRISMARINE_SLAB, BlockItemIds.TERRACOTTA, BlockItemIds.COAL_BLOCK, BlockItemIds.RED_SANDSTONE, BlockItemIds.CHISELED_RED_SANDSTONE, BlockItemIds.CUT_RED_SANDSTONE, BlockItemIds.RED_SANDSTONE_STAIRS, BlockItemIds.STONE_SLAB, BlockItemIds.SMOOTH_STONE_SLAB, BlockItemIds.SANDSTONE_SLAB, BlockItemIds.CUT_SANDSTONE_SLAB, BlockItemIds.PETRIFIED_OAK_SLAB, BlockItemIds.COBBLESTONE_SLAB, BlockItemIds.BRICK_SLAB, BlockItemIds.STONE_BRICK_SLAB, BlockItemIds.NETHER_BRICK_SLAB, BlockItemIds.QUARTZ_SLAB, BlockItemIds.RED_SANDSTONE_SLAB, BlockItemIds.CUT_RED_SANDSTONE_SLAB, BlockItemIds.PURPUR_SLAB, BlockItemIds.SMOOTH_STONE, BlockItemIds.SMOOTH_SANDSTONE, BlockItemIds.SMOOTH_QUARTZ, BlockItemIds.SMOOTH_RED_SANDSTONE, BlockItemIds.PURPUR_BLOCK, BlockItemIds.PURPUR_PILLAR, BlockItemIds.PURPUR_STAIRS, BlockItemIds.END_STONE_BRICKS, BlockItemIds.MAGMA_BLOCK, BlockItemIds.RED_NETHER_BRICKS, BlockItemIds.BONE_BLOCK, BlockItemIds.OBSERVER, BlockItemIds.DEAD_TUBE_CORAL_BLOCK, BlockItemIds.DEAD_BRAIN_CORAL_BLOCK, BlockItemIds.DEAD_BUBBLE_CORAL_BLOCK, BlockItemIds.DEAD_FIRE_CORAL_BLOCK, BlockItemIds.DEAD_HORN_CORAL_BLOCK, BlockItemIds.TUBE_CORAL_BLOCK, BlockItemIds.BRAIN_CORAL_BLOCK, BlockItemIds.BUBBLE_CORAL_BLOCK, BlockItemIds.FIRE_CORAL_BLOCK, BlockItemIds.HORN_CORAL_BLOCK, BlockItemIds.DEAD_TUBE_CORAL, BlockItemIds.DEAD_BRAIN_CORAL, BlockItemIds.DEAD_BUBBLE_CORAL, BlockItemIds.DEAD_FIRE_CORAL, BlockItemIds.DEAD_HORN_CORAL, BlockItemIds.DEAD_TUBE_CORAL_FAN, BlockItemIds.DEAD_BRAIN_CORAL_FAN, BlockItemIds.DEAD_BUBBLE_CORAL_FAN, BlockItemIds.DEAD_FIRE_CORAL_FAN, BlockItemIds.DEAD_HORN_CORAL_FAN).add(BlockIds.DEAD_TUBE_CORAL_WALL_FAN, BlockIds.DEAD_BRAIN_CORAL_WALL_FAN, BlockIds.DEAD_BUBBLE_CORAL_WALL_FAN, BlockIds.DEAD_FIRE_CORAL_WALL_FAN, BlockIds.DEAD_HORN_CORAL_WALL_FAN).add(BlockItemIds.POLISHED_GRANITE_STAIRS, BlockItemIds.SMOOTH_RED_SANDSTONE_STAIRS, BlockItemIds.MOSSY_STONE_BRICK_STAIRS, BlockItemIds.POLISHED_DIORITE_STAIRS, BlockItemIds.MOSSY_COBBLESTONE_STAIRS, BlockItemIds.END_STONE_BRICK_STAIRS, BlockItemIds.STONE_STAIRS, BlockItemIds.SMOOTH_SANDSTONE_STAIRS, BlockItemIds.SMOOTH_QUARTZ_STAIRS, BlockItemIds.GRANITE_STAIRS, BlockItemIds.ANDESITE_STAIRS, BlockItemIds.RED_NETHER_BRICK_STAIRS, BlockItemIds.POLISHED_ANDESITE_STAIRS, BlockItemIds.DIORITE_STAIRS, BlockItemIds.POLISHED_GRANITE_SLAB, BlockItemIds.SMOOTH_RED_SANDSTONE_SLAB, BlockItemIds.MOSSY_STONE_BRICK_SLAB, BlockItemIds.POLISHED_DIORITE_SLAB, BlockItemIds.MOSSY_COBBLESTONE_SLAB, BlockItemIds.END_STONE_BRICK_SLAB, BlockItemIds.SMOOTH_SANDSTONE_SLAB, BlockItemIds.SMOOTH_QUARTZ_SLAB, BlockItemIds.GRANITE_SLAB, BlockItemIds.ANDESITE_SLAB, BlockItemIds.RED_NETHER_BRICK_SLAB, BlockItemIds.POLISHED_ANDESITE_SLAB, BlockItemIds.DIORITE_SLAB, BlockItemIds.SMOKER, BlockItemIds.BLAST_FURNACE, BlockItemIds.GRINDSTONE, BlockItemIds.STONECUTTER, BlockItemIds.BELL, BlockItemIds.WARPED_NYLIUM, BlockItemIds.CRIMSON_NYLIUM, BlockItemIds.NETHERITE_BLOCK, BlockItemIds.ANCIENT_DEBRIS, BlockItemIds.CRYING_OBSIDIAN, BlockItemIds.RESPAWN_ANCHOR, BlockItemIds.LODESTONE, BlockItemIds.BLACKSTONE, BlockItemIds.BLACKSTONE_STAIRS, BlockItemIds.BLACKSTONE_SLAB, BlockItemIds.POLISHED_BLACKSTONE, BlockItemIds.POLISHED_BLACKSTONE_BRICKS, BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS, BlockItemIds.CHISELED_POLISHED_BLACKSTONE, BlockItemIds.POLISHED_BLACKSTONE_BRICK_SLAB, BlockItemIds.POLISHED_BLACKSTONE_BRICK_STAIRS, BlockItemIds.GILDED_BLACKSTONE, BlockItemIds.POLISHED_BLACKSTONE_STAIRS, BlockItemIds.POLISHED_BLACKSTONE_SLAB, BlockItemIds.POLISHED_BLACKSTONE_PRESSURE_PLATE, BlockItemIds.CHISELED_NETHER_BRICKS, BlockItemIds.CRACKED_NETHER_BRICKS, BlockItemIds.QUARTZ_BRICKS, BlockItemIds.TUFF, BlockItemIds.CALCITE, BlockItemIds.COPPER_ORE, BlockItemIds.DEEPSLATE_COPPER_ORE, BlockItemIds.DRIPSTONE_BLOCK, BlockItemIds.DEEPSLATE, BlockItemIds.COBBLED_DEEPSLATE, BlockItemIds.COBBLED_DEEPSLATE_STAIRS, BlockItemIds.COBBLED_DEEPSLATE_SLAB, BlockItemIds.POLISHED_DEEPSLATE, BlockItemIds.POLISHED_DEEPSLATE_STAIRS, BlockItemIds.POLISHED_DEEPSLATE_SLAB, BlockItemIds.DEEPSLATE_TILES, BlockItemIds.DEEPSLATE_TILE_STAIRS, BlockItemIds.DEEPSLATE_TILE_SLAB, BlockItemIds.DEEPSLATE_BRICKS, BlockItemIds.DEEPSLATE_BRICK_STAIRS, BlockItemIds.DEEPSLATE_BRICK_SLAB, BlockItemIds.CHISELED_DEEPSLATE, BlockItemIds.CRACKED_DEEPSLATE_BRICKS, BlockItemIds.CRACKED_DEEPSLATE_TILES, BlockItemIds.SMOOTH_BASALT, BlockItemIds.RAW_IRON_BLOCK, BlockItemIds.RAW_COPPER_BLOCK, BlockItemIds.RAW_GOLD_BLOCK, BlockItemIds.ICE, BlockItemIds.PACKED_ICE, BlockItemIds.PACKED_ICE_BRICKS, BlockItemIds.PACKED_ICE_BRICK_SLAB, BlockItemIds.PACKED_ICE_BRICK_STAIRS, BlockItemIds.CHISELED_PACKED_ICE, BlockItemIds.BLUE_ICE, BlockItemIds.PISTON, BlockItemIds.STICKY_PISTON).add((ResourceKey) BlockIds.PISTON_HEAD).add(BlockItemIds.AMETHYST_CLUSTER, BlockItemIds.SMALL_AMETHYST_BUD, BlockItemIds.MEDIUM_AMETHYST_BUD, BlockItemIds.LARGE_AMETHYST_BUD, BlockItemIds.AMETHYST_BLOCK, BlockItemIds.BUDDING_AMETHYST, BlockItemIds.INFESTED_COBBLESTONE, BlockItemIds.INFESTED_CHISELED_STONE_BRICKS, BlockItemIds.INFESTED_CRACKED_STONE_BRICKS, BlockItemIds.INFESTED_DEEPSLATE, BlockItemIds.INFESTED_STONE, BlockItemIds.INFESTED_MOSSY_STONE_BRICKS, BlockItemIds.INFESTED_STONE_BRICKS, BlockItemIds.COBBLESTONE_WALL, BlockItemIds.MOSSY_COBBLESTONE_WALL, BlockItemIds.BRICK_WALL, BlockItemIds.PRISMARINE_WALL, BlockItemIds.RED_SANDSTONE_WALL, BlockItemIds.MOSSY_STONE_BRICK_WALL, BlockItemIds.GRANITE_WALL, BlockItemIds.STONE_BRICK_WALL, BlockItemIds.NETHER_BRICK_WALL, BlockItemIds.ANDESITE_WALL, BlockItemIds.RED_NETHER_BRICK_WALL, BlockItemIds.SANDSTONE_WALL, BlockItemIds.END_STONE_BRICK_WALL, BlockItemIds.DIORITE_WALL, BlockItemIds.BLACKSTONE_WALL, BlockItemIds.POLISHED_BLACKSTONE_BRICK_WALL, BlockItemIds.POLISHED_BLACKSTONE_WALL, BlockItemIds.COBBLED_DEEPSLATE_WALL, BlockItemIds.POLISHED_DEEPSLATE_WALL, BlockItemIds.DEEPSLATE_TILE_WALL, BlockItemIds.DEEPSLATE_BRICK_WALL, BlockItemIds.MUD_BRICK_WALL, BlockItemIds.TUFF_WALL, BlockItemIds.POLISHED_TUFF_WALL, BlockItemIds.TUFF_BRICK_WALL, BlockItemIds.RESIN_BRICK_WALL, BlockItemIds.CINNABAR_WALL, BlockItemIds.POLISHED_CINNABAR_WALL, BlockItemIds.CINNABAR_BRICK_WALL, BlockItemIds.SULFUR_WALL, BlockItemIds.POLISHED_SULFUR_WALL, BlockItemIds.SULFUR_BRICK_WALL, BlockItemIds.PACKED_ICE_BRICK_WALL).addTag((TagKey) BlockTags.STONE_BUTTONS).addTag((TagKey) BlockTags.SHULKER_BOXES).addTag((TagKey) BlockTags.ANVIL).addTag((TagKey) BlockTags.CAULDRONS).addTag((TagKey) BlockTags.RAILS).add(BlockItemIds.CONDUIT).add(BlockItemIds.MUD_BRICKS).add(BlockItemIds.MUD_BRICK_STAIRS).add(BlockItemIds.MUD_BRICK_SLAB).add(BlockItemIds.PACKED_MUD).add(BlockItemIds.CRAFTER, BlockItemIds.TUFF_SLAB, BlockItemIds.TUFF_STAIRS, BlockItemIds.CHISELED_TUFF, BlockItemIds.POLISHED_TUFF, BlockItemIds.POLISHED_TUFF_SLAB, BlockItemIds.POLISHED_TUFF_STAIRS, BlockItemIds.TUFF_BRICKS, BlockItemIds.TUFF_BRICK_SLAB, BlockItemIds.TUFF_BRICK_STAIRS, BlockItemIds.CHISELED_TUFF_BRICKS, BlockItemIds.HEAVY_CORE, BlockItemIds.RESIN_BRICKS, BlockItemIds.RESIN_BRICK_SLAB, BlockItemIds.RESIN_BRICK_STAIRS, BlockItemIds.CHISELED_RESIN_BRICKS, BlockItemIds.CINNABAR, BlockItemIds.CINNABAR_SLAB, BlockItemIds.CINNABAR_STAIRS, BlockItemIds.POLISHED_CINNABAR, BlockItemIds.POLISHED_CINNABAR_SLAB, BlockItemIds.POLISHED_CINNABAR_STAIRS, BlockItemIds.CINNABAR_BRICKS, BlockItemIds.CINNABAR_BRICK_SLAB, BlockItemIds.CINNABAR_BRICK_STAIRS, BlockItemIds.CHISELED_CINNABAR, BlockItemIds.SULFUR, BlockItemIds.POTENT_SULFUR, BlockItemIds.SULFUR_SLAB, BlockItemIds.SULFUR_STAIRS, BlockItemIds.POLISHED_SULFUR, BlockItemIds.POLISHED_SULFUR_SLAB, BlockItemIds.POLISHED_SULFUR_STAIRS, BlockItemIds.SULFUR_BRICKS, BlockItemIds.SULFUR_BRICK_SLAB, BlockItemIds.SULFUR_BRICK_STAIRS, BlockItemIds.CHISELED_SULFUR).addTag((TagKey) BlockTags.COPPER_CHESTS).addTag((TagKey) BlockTags.COPPER_GOLEM_STATUES).addTag((TagKey) BlockTags.LIGHTNING_RODS).addTag((TagKey) BlockTags.LANTERNS).addTag((TagKey) BlockTags.CHAINS).addTag((TagKey) BlockTags.BARS).addAllBlockItems(BlockItemIds.COPPER_BLOCK).addAllBlockItems(BlockItemIds.COPPER_BULB).addAllBlockItems(BlockItemIds.CUT_COPPER).addAllBlockItems(BlockItemIds.CHISELED_COPPER).addAllBlockItems(BlockItemIds.CUT_COPPER_STAIRS).addAllBlockItems(BlockItemIds.CUT_COPPER_SLAB).addAllBlockItems(BlockItemIds.COPPER_DOOR).addAllBlockItems(BlockItemIds.COPPER_TRAPDOOR).addAllBlockItems(BlockItemIds.COPPER_GRATE).addAllBlockItems(BlockItemIds.GLAZED_TERRACOTTA).addAllBlockItems(BlockItemIds.DYED_TERRACOTTA).addAllBlockItems(BlockItemIds.CONCRETE).addTag((TagKey) BlockTags.SPELEOTHEMS).addAllBlockItems(BlockItemIds.CONCRETE_STAIRS).addAllBlockItems(BlockItemIds.CONCRETE_SLAB).add(BlockItemIds.ICE_CRYSTAL).add(BlockItemIds.BRITTLE_ICE).add(BlockItemIds.CALCITE_PILLAR, BlockItemIds.CALCITE_SLAB, BlockItemIds.CALCITE_STAIRS, BlockItemIds.CALCITE_WALL, BlockItemIds.POLISHED_CALCITE, BlockItemIds.POLISHED_CALCITE_SLAB, BlockItemIds.POLISHED_CALCITE_STAIRS, BlockItemIds.POLISHED_CALCITE_WALL, BlockItemIds.POLISHED_CALCITE_BRICKS, BlockItemIds.POLISHED_CALCITE_BRICK_SLAB, BlockItemIds.POLISHED_CALCITE_BRICK_STAIRS, BlockItemIds.POLISHED_CALCITE_BRICK_WALL).add(BlockItemIds.CHISELED_SOULSHALE);
        tag2(BlockTags.MINEABLE_WITH_SHOVEL).add(BlockItemIds.CLAY, BlockItemIds.DIRT, BlockItemIds.COARSE_DIRT, BlockItemIds.PODZOL, BlockItemIds.FARMLAND, BlockItemIds.GRASS_BLOCK, BlockItemIds.GRAVEL, BlockItemIds.MYCELIUM, BlockItemIds.SAND, BlockItemIds.RED_SAND, BlockItemIds.SNOW_BLOCK, BlockItemIds.SNOW, BlockItemIds.SNOW_BRICKS, BlockItemIds.SNOW_BRICK_SLAB, BlockItemIds.SNOW_BRICK_WALL, BlockItemIds.SNOW_BRICK_STAIRS, BlockItemIds.SOUL_SAND, BlockItemIds.DIRT_PATH, BlockItemIds.SOUL_SOIL, BlockItemIds.ROOTED_DIRT, BlockItemIds.MUDDY_MANGROVE_ROOTS, BlockItemIds.MUD, BlockItemIds.SUSPICIOUS_SAND, BlockItemIds.SUSPICIOUS_GRAVEL).addTag((TagKey) BlockTags.CONCRETE_POWDERS);
        tag2(BlockTags.SWORD_EFFICIENT).addTag(BlockTags.LEAVES).add(BlockItemIds.VINE, BlockItemIds.GLOW_LICHEN).add(BlockItemIds.PUMPKIN, BlockItemIds.CARVED_PUMPKIN, BlockItemIds.JACK_O_LANTERN, BlockItemIds.MELON, BlockItemIds.COCOA_CROP, BlockItemIds.BIG_DRIPLEAF).add((ResourceKey) BlockIds.BIG_DRIPLEAF_STEM).add(BlockItemIds.CHORUS_PLANT, BlockItemIds.CHORUS_FLOWER);
        tag2(BlockTags.SWORD_INSTANTLY_MINES).add(BlockItemIds.BAMBOO).add((ResourceKey) BlockIds.BAMBOO_SAPLING);
        tag2(BlockTags.SHEARS_EXTREME_BREAKING_SPEED).addTag(BlockTags.LEAVES);
        tag2(BlockTags.SHEARS_MAJOR_BREAKING_SPEED).addTag(BlockTags.WOOL).addTag((TagKey) BlockTags.WOOL_SLABS).addTag((TagKey) BlockTags.WOOL_STAIRS);
        tag2(BlockTags.SHEARS_MINOR_BREAKING_SPEED).add(BlockItemIds.GLOW_LICHEN, BlockItemIds.VINE);
        tag2(BlockTags.TURNS_INTO_DIRT_PATH).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.DIRT, BlockItemIds.PODZOL, BlockItemIds.COARSE_DIRT, BlockItemIds.MYCELIUM, BlockItemIds.ROOTED_DIRT);
        tag2(BlockTags.TURNS_INTO_FARMLAND).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.DIRT_PATH, BlockItemIds.DIRT);
        tag2(BlockTags.NEEDS_DIAMOND_TOOL).add(BlockItemIds.OBSIDIAN, BlockItemIds.CRYING_OBSIDIAN, BlockItemIds.NETHERITE_BLOCK, BlockItemIds.RESPAWN_ANCHOR, BlockItemIds.ANCIENT_DEBRIS);
        tag2(BlockTags.NEEDS_IRON_TOOL).add(BlockItemIds.DIAMOND_BLOCK, BlockItemIds.DIAMOND_ORE, BlockItemIds.DEEPSLATE_DIAMOND_ORE, BlockItemIds.EMERALD_ORE, BlockItemIds.DEEPSLATE_EMERALD_ORE, BlockItemIds.EMERALD_BLOCK, BlockItemIds.GOLD_BLOCK, BlockItemIds.RAW_GOLD_BLOCK, BlockItemIds.GOLD_ORE, BlockItemIds.DEEPSLATE_GOLD_ORE, BlockItemIds.REDSTONE_ORE, BlockItemIds.DEEPSLATE_REDSTONE_ORE);
        tag2(BlockTags.NEEDS_STONE_TOOL).add(BlockItemIds.IRON_BLOCK, BlockItemIds.RAW_IRON_BLOCK, BlockItemIds.IRON_ORE, BlockItemIds.DEEPSLATE_IRON_ORE, BlockItemIds.LAPIS_BLOCK, BlockItemIds.LAPIS_ORE, BlockItemIds.DEEPSLATE_LAPIS_ORE, BlockItemIds.RAW_COPPER_BLOCK, BlockItemIds.COPPER_ORE, BlockItemIds.DEEPSLATE_COPPER_ORE, BlockItemIds.CRAFTER).addTag((TagKey) BlockTags.COPPER_CHESTS).addTag((TagKey) BlockTags.LIGHTNING_RODS).addAllBlockItems(BlockItemIds.COPPER_BLOCK).addAllBlockItems(BlockItemIds.COPPER_BULB).addAllBlockItems(BlockItemIds.CUT_COPPER).addAllBlockItems(BlockItemIds.CHISELED_COPPER).addAllBlockItems(BlockItemIds.CUT_COPPER_STAIRS).addAllBlockItems(BlockItemIds.CUT_COPPER_SLAB).addAllBlockItems(BlockItemIds.COPPER_TRAPDOOR).addAllBlockItems(BlockItemIds.COPPER_GRATE);
        tag2(BlockTags.INCORRECT_FOR_NETHERITE_TOOL);
        tag2(BlockTags.INCORRECT_FOR_DIAMOND_TOOL);
        tag2(BlockTags.INCORRECT_FOR_IRON_TOOL).addTag(BlockTags.NEEDS_DIAMOND_TOOL);
        tag2(BlockTags.INCORRECT_FOR_STONE_TOOL).addTag(BlockTags.NEEDS_DIAMOND_TOOL).addTag((TagKey) BlockTags.NEEDS_IRON_TOOL);
        tag2(BlockTags.INCORRECT_FOR_COPPER_TOOL).addTag(BlockTags.NEEDS_DIAMOND_TOOL).addTag((TagKey) BlockTags.NEEDS_IRON_TOOL);
        tag2(BlockTags.INCORRECT_FOR_GOLD_TOOL).addTag(BlockTags.NEEDS_DIAMOND_TOOL).addTag((TagKey) BlockTags.NEEDS_IRON_TOOL).addTag((TagKey) BlockTags.NEEDS_STONE_TOOL);
        tag2(BlockTags.INCORRECT_FOR_WOODEN_TOOL).addTag(BlockTags.NEEDS_DIAMOND_TOOL).addTag((TagKey) BlockTags.NEEDS_IRON_TOOL).addTag((TagKey) BlockTags.NEEDS_STONE_TOOL);
        tag2(BlockTags.FEATURES_CANNOT_REPLACE).add(BlockItemIds.BEDROCK, BlockItemIds.SPAWNER, BlockItemIds.CHEST, BlockItemIds.END_PORTAL_FRAME, BlockItemIds.REINFORCED_DEEPSLATE, BlockItemIds.TRIAL_SPAWNER, BlockItemIds.VAULT);
        tag2(BlockTags.LAVA_POOL_STONE_CANNOT_REPLACE).addTag(BlockTags.FEATURES_CANNOT_REPLACE).addTag((TagKey) BlockTags.LEAVES).addTag((TagKey) BlockTags.LOGS);
        tag2(BlockTags.GEODE_INVALID_BLOCKS).add(BlockItemIds.BEDROCK).add(BlockIds.WATER, BlockIds.LAVA).add(BlockItemIds.ICE, BlockItemIds.PACKED_ICE, BlockItemIds.BLUE_ICE);
        tag2(BlockTags.ANIMALS_SPAWNABLE_ON).add(BlockItemIds.GRASS_BLOCK);
        tag2(BlockTags.ARMADILLO_SPAWNABLE_ON).addTag(BlockTags.ANIMALS_SPAWNABLE_ON).addTag((TagKey) BlockTags.BADLANDS_TERRACOTTA).add(BlockItemIds.RED_SAND, BlockItemIds.COARSE_DIRT);
        tag2(BlockTags.AXOLOTLS_SPAWNABLE_ON).add(BlockItemIds.CLAY);
        tag2(BlockTags.GOATS_SPAWNABLE_ON).addTag(BlockTags.ANIMALS_SPAWNABLE_ON).add(BlockItemIds.STONE, BlockItemIds.SNOW, BlockItemIds.SNOW_BLOCK, BlockItemIds.PACKED_ICE, BlockItemIds.GRAVEL);
        tag2(BlockTags.MOOSHROOMS_SPAWNABLE_ON).add(BlockItemIds.MYCELIUM);
        tag2(BlockTags.PARROTS_SPAWNABLE_ON).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.AIR).addTag((TagKey) BlockTags.LEAVES).addTag((TagKey) BlockTags.LOGS);
        tag2(BlockTags.POLAR_BEARS_SPAWNABLE_ON_ALTERNATE).add(BlockItemIds.ICE);
        tag2(BlockTags.RABBITS_SPAWNABLE_ON).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.SNOW, BlockItemIds.SNOW_BLOCK, BlockItemIds.SAND);
        tag2(BlockTags.FOXES_SPAWNABLE_ON).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.SNOW, BlockItemIds.SNOW_BLOCK, BlockItemIds.PODZOL, BlockItemIds.COARSE_DIRT);
        tag2(BlockTags.WOLVES_SPAWNABLE_ON).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.SNOW, BlockItemIds.SNOW_BLOCK, BlockItemIds.COARSE_DIRT, BlockItemIds.PODZOL);
        tag2(BlockTags.FROGS_SPAWNABLE_ON).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.MUD, BlockItemIds.MANGROVE_ROOTS, BlockItemIds.MUDDY_MANGROVE_ROOTS);
        tag2(BlockTags.BATS_SPAWNABLE_ON).addTag(BlockTags.BASE_STONE_OVERWORLD);
        tag2(BlockTags.CAMELS_SPAWNABLE_ON).addTag(BlockTags.SAND);
        tag2(BlockTags.BADLANDS_TERRACOTTA).add(BlockItemIds.TERRACOTTA).add(BlockItemIds.DYED_TERRACOTTA.white(), BlockItemIds.DYED_TERRACOTTA.yellow(), BlockItemIds.DYED_TERRACOTTA.orange(), BlockItemIds.DYED_TERRACOTTA.red(), BlockItemIds.DYED_TERRACOTTA.brown(), BlockItemIds.DYED_TERRACOTTA.lightGray());
        tag2(BlockTags.AZALEA_GROWS_ON).addTag(BlockTags.SUBSTRATE_OVERWORLD).addTag((TagKey) BlockTags.SAND).addTag((TagKey) BlockTags.TERRACOTTA).add(BlockItemIds.SNOW_BLOCK).add(BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.FROG_PREFER_JUMP_TO).add(BlockItemIds.LILY_PAD, BlockItemIds.BIG_DRIPLEAF);
        tag2(BlockTags.SCULK_GROWTH_INHIBITORS).add(BlockItemIds.SCULK_SENSOR, BlockItemIds.SCULK_SHRIEKER);
        tag2(BlockTags.SCULK_REPLACEABLE).addTag(BlockTags.BASE_STONE_OVERWORLD).addTag((TagKey) BlockTags.SUBSTRATE_OVERWORLD).addTag((TagKey) BlockTags.TERRACOTTA).addTag((TagKey) BlockTags.NYLIUM).addTag((TagKey) BlockTags.BASE_STONE_NETHER).add(BlockItemIds.SAND, BlockItemIds.RED_SAND).add(BlockItemIds.GRAVEL).add(BlockItemIds.SOUL_SAND).add(BlockItemIds.SOUL_SOIL).add(BlockItemIds.CALCITE).add(BlockItemIds.SMOOTH_BASALT).add(BlockItemIds.CLAY).add(BlockItemIds.DRIPSTONE_BLOCK).add(BlockItemIds.END_STONE).add(BlockItemIds.RED_SANDSTONE).add(BlockItemIds.SANDSTONE).add(BlockItemIds.SULFUR, BlockItemIds.CINNABAR);
        tag2(BlockTags.SCULK_REPLACEABLE_WORLD_GEN).addTag(BlockTags.SCULK_REPLACEABLE).add(BlockItemIds.DEEPSLATE_BRICKS).add(BlockItemIds.DEEPSLATE_TILES).add(BlockItemIds.COBBLED_DEEPSLATE).add(BlockItemIds.CRACKED_DEEPSLATE_BRICKS).add(BlockItemIds.CRACKED_DEEPSLATE_TILES).add(BlockItemIds.POLISHED_DEEPSLATE);
        tag2(BlockTags.VIBRATION_RESONATORS).add(BlockItemIds.AMETHYST_BLOCK);
        tag2(BlockTags.CONVERTIBLE_TO_MUD).add(BlockItemIds.DIRT, BlockItemIds.COARSE_DIRT, BlockItemIds.ROOTED_DIRT);
        tag2(BlockTags.ANCIENT_CITY_REPLACEABLE).add(BlockItemIds.DEEPSLATE).add(BlockItemIds.DEEPSLATE_BRICKS).add(BlockItemIds.DEEPSLATE_TILES).add(BlockItemIds.DEEPSLATE_BRICK_SLAB).add(BlockItemIds.DEEPSLATE_TILE_SLAB).add(BlockItemIds.DEEPSLATE_BRICK_STAIRS).add(BlockItemIds.DEEPSLATE_TILE_WALL).add(BlockItemIds.DEEPSLATE_BRICK_WALL).add(BlockItemIds.COBBLED_DEEPSLATE).add(BlockItemIds.CRACKED_DEEPSLATE_BRICKS).add(BlockItemIds.CRACKED_DEEPSLATE_TILES).add(BlockItemIds.WOOL.gray());
        tag2(BlockTags.MANGROVE_LOGS_CAN_GROW_THROUGH).add(BlockItemIds.MUD, BlockItemIds.MUDDY_MANGROVE_ROOTS, BlockItemIds.MANGROVE_ROOTS, BlockItemIds.MANGROVE_LEAVES, BlockItemIds.MANGROVE_LOG, BlockItemIds.MANGROVE_PROPAGULE, BlockItemIds.MOSS_CARPET, BlockItemIds.VINE);
        tag2(BlockTags.MANGROVE_ROOTS_CAN_GROW_THROUGH).add(BlockItemIds.MUD, BlockItemIds.MUDDY_MANGROVE_ROOTS, BlockItemIds.MANGROVE_ROOTS, BlockItemIds.MOSS_CARPET, BlockItemIds.VINE, BlockItemIds.MANGROVE_PROPAGULE, BlockItemIds.SNOW);
        tag2(BlockTags.REPLACEABLE_BY_TREES).addTag(BlockTags.LEAVES).addTag((TagKey) BlockTags.SMALL_FLOWERS).add(BlockItemIds.PALE_MOSS_CARPET).add(BlockItemIds.SHORT_GRASS, BlockItemIds.FERN, BlockItemIds.DEAD_BUSH, BlockItemIds.VINE, BlockItemIds.GLOW_LICHEN, BlockItemIds.SUNFLOWER, BlockItemIds.LILAC, BlockItemIds.ROSE_BUSH, BlockItemIds.PEONY, BlockItemIds.TALL_GRASS, BlockItemIds.LARGE_FERN, BlockItemIds.HANGING_ROOTS, BlockItemIds.PITCHER_PLANT).add((ResourceKey) BlockIds.WATER).add(BlockItemIds.SEAGRASS).add((ResourceKey) BlockIds.TALL_SEAGRASS).add(BlockItemIds.BUSH, BlockItemIds.FIREFLY_BUSH).add(BlockItemIds.WARPED_ROOTS, BlockItemIds.NETHER_SPROUTS, BlockItemIds.CRIMSON_ROOTS, BlockItemIds.LEAF_LITTER, BlockItemIds.SHORT_DRY_GRASS, BlockItemIds.TALL_DRY_GRASS, BlockItemIds.SHELF_MUSHROOM);
        tag2(BlockTags.REPLACEABLE_BY_MUSHROOMS).addTag(BlockTags.LEAVES).addTag((TagKey) BlockTags.SMALL_FLOWERS).add(BlockItemIds.PALE_MOSS_CARPET).add(BlockItemIds.SHORT_GRASS, BlockItemIds.FERN, BlockItemIds.DEAD_BUSH, BlockItemIds.VINE, BlockItemIds.GLOW_LICHEN, BlockItemIds.SUNFLOWER, BlockItemIds.LILAC, BlockItemIds.ROSE_BUSH, BlockItemIds.PEONY, BlockItemIds.TALL_GRASS, BlockItemIds.LARGE_FERN, BlockItemIds.HANGING_ROOTS, BlockItemIds.PITCHER_PLANT).add((ResourceKey) BlockIds.WATER).add(BlockItemIds.SEAGRASS).add((ResourceKey) BlockIds.TALL_SEAGRASS).add(BlockItemIds.BROWN_MUSHROOM, BlockItemIds.RED_MUSHROOM, BlockItemIds.BROWN_MUSHROOM_BLOCK, BlockItemIds.RED_MUSHROOM_BLOCK).add(BlockItemIds.WARPED_ROOTS, BlockItemIds.NETHER_SPROUTS, BlockItemIds.CRIMSON_ROOTS, BlockItemIds.LEAF_LITTER, BlockItemIds.SHORT_DRY_GRASS, BlockItemIds.TALL_DRY_GRASS, BlockItemIds.BUSH, BlockItemIds.RED_SHRUB, BlockItemIds.FIREFLY_BUSH);
        tag2(BlockTags.ENABLES_BUBBLE_COLUMN_DRAG_DOWN).add(BlockItemIds.MAGMA_BLOCK);
        tag2(BlockTags.ENABLES_BUBBLE_COLUMN_PUSH_UP).add(BlockItemIds.SOUL_SAND);
        tag2(BlockTags.PREVENTS_NEARBY_LEAF_DECAY).addTag(BlockTags.LOGS);
        tag2(BlockTags.CATS_CAN_SIT_ON).add(BlockItemIds.FURNACE, BlockItemIds.CHEST).addTag((TagKey) BlockItemTags.BEDS.block());
        tag2(BlockTags.CATS_CAN_LIE_ON).addTag(BlockItemTags.BEDS.block());
        tag2(BlockTags.VILLAGERS_CAN_SLEEP_ON_BED).addTag(BlockItemTags.BEDS.block());
        tag2(BlockTags.VILLAGER_BABIES_CAN_JUMP_ON_BED).addTag(BlockItemTags.BEDS.block());
        tag2(BlockTags.SPEEDS_UP_ZOMBIE_VILLAGER_CURING).add(BlockItemIds.IRON_BARS).addTag((TagKey) BlockItemTags.BEDS.block());
        tag2(BlockTags.SUPPORTS_VEGETATION).addTag(BlockTags.SUBSTRATE_OVERWORLD).add(BlockItemIds.FARMLAND);
        tag2(BlockTags.SUPPORTS_DRY_VEGETATION).addTag(BlockTags.SAND).addTag((TagKey) BlockTags.TERRACOTTA).addTag((TagKey) BlockTags.SUPPORTS_VEGETATION);
        tag2(BlockTags.SUPPORTS_CROPS).add(BlockItemIds.FARMLAND);
        tag2(BlockTags.SUPPORTS_STEM_CROPS).addTag(BlockTags.SUPPORTS_CROPS);
        tag2(BlockTags.SUPPORTS_STEM_FRUIT).addTag(BlockTags.SUPPORTS_VEGETATION);
        tag2(BlockTags.SUPPORTS_PUMPKIN_STEM).addTag(BlockTags.SUPPORTS_STEM_CROPS);
        tag2(BlockTags.SUPPORTS_MELON_STEM).addTag(BlockTags.SUPPORTS_STEM_CROPS);
        tag2(BlockTags.SUPPORTS_PUMPKIN_STEM_FRUIT).addTag(BlockTags.SUPPORTS_STEM_FRUIT);
        tag2(BlockTags.SUPPORTS_MELON_STEM_FRUIT).addTag(BlockTags.SUPPORTS_STEM_FRUIT);
        tag2(BlockTags.SUPPORTS_SUGAR_CANE).addTag(BlockTags.SUBSTRATE_OVERWORLD).addTag((TagKey) BlockTags.SAND);
        tag2(BlockTags.SUPPORTS_SUGAR_CANE_ADJACENTLY).add(BlockIds.FROSTED_ICE);
        tag2(BlockTags.SUPPORTS_BAMBOO).addTag(BlockTags.SAND).addTag((TagKey) BlockTags.SUBSTRATE_OVERWORLD).add(BlockItemIds.BAMBOO).add((ResourceKey) BlockIds.BAMBOO_SAPLING).add(BlockItemIds.GRAVEL, BlockItemIds.SUSPICIOUS_GRAVEL);
        tag2(BlockTags.SUPPORTS_SMALL_DRIPLEAF).add(BlockItemIds.CLAY).add(BlockItemIds.MOSS_BLOCK);
        tag2(BlockTags.SUPPORTS_BIG_DRIPLEAF).addTag(BlockTags.SUPPORTS_SMALL_DRIPLEAF).add(BlockItemIds.DIRT, BlockItemIds.GRASS_BLOCK, BlockItemIds.PODZOL, BlockItemIds.COARSE_DIRT, BlockItemIds.MYCELIUM, BlockItemIds.ROOTED_DIRT, BlockItemIds.MOSS_BLOCK, BlockItemIds.MUD, BlockItemIds.MUDDY_MANGROVE_ROOTS, BlockItemIds.FARMLAND);
        tag2(BlockTags.SUPPORTS_CACTUS).addTag(BlockTags.SAND);
        tag2(BlockTags.SUPPORTS_CHORUS_PLANT).add(BlockItemIds.END_STONE);
        tag2(BlockTags.SUPPORTS_CHORUS_FLOWER).add(BlockItemIds.END_STONE);
        tag2(BlockTags.SUPPORTS_NETHER_SPROUTS).addTag(BlockTags.SUPPORTS_VEGETATION).addTag((TagKey) BlockTags.NYLIUM).add(BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.SUPPORTS_AZALEA).addTag(BlockTags.SUPPORTS_VEGETATION).add(BlockItemIds.CLAY);
        tag2(BlockTags.SUPPORTS_WARPED_FUNGUS).addTag(BlockTags.SUPPORTS_VEGETATION).addTag((TagKey) BlockTags.NYLIUM).add(BlockItemIds.MYCELIUM).add(BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.SUPPORTS_CRIMSON_FUNGUS).addTag(BlockTags.SUPPORTS_WARPED_FUNGUS);
        tag2(BlockTags.SUPPORTS_MANGROVE_PROPAGULE).addTag(BlockTags.SUPPORTS_VEGETATION).add(BlockItemIds.CLAY);
        tag2(BlockTags.SUPPORTS_HANGING_MANGROVE_PROPAGULE).add(BlockItemIds.MANGROVE_LEAVES);
        tag2(BlockTags.SUPPORTS_NETHER_WART).add(BlockItemIds.SOUL_SAND);
        tag2(BlockTags.SUPPORTS_WARPED_ROOTS).addTag(BlockTags.SUPPORTS_VEGETATION).addTag((TagKey) BlockTags.NYLIUM).add(BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.SUPPORTS_CRIMSON_ROOTS).addTag(BlockTags.SUPPORTS_WARPED_ROOTS);
        tag2(BlockTags.SUPPORTS_WITHER_ROSE).addTag(BlockTags.SUPPORTS_VEGETATION).add(BlockItemIds.NETHERRACK).add(BlockItemIds.SOUL_SAND).add(BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.SUPPORTS_COCOA).addTag(BlockTags.JUNGLE_LOGS);
        tag2(BlockTags.SUPPORTS_LILY_PAD).add(BlockItemIds.ICE, BlockItemIds.BRITTLE_ICE).add((ResourceKey) BlockIds.FROSTED_ICE);
        tag2(BlockTags.SUPPORTS_FROGSPAWN);
        tag2(BlockTags.SUPPORT_OVERRIDE_CACTUS_FLOWER).add(BlockItemIds.CACTUS).add(BlockItemIds.FARMLAND);
        tag2(BlockTags.SUPPORT_OVERRIDE_SNOW_LAYER).add(BlockItemIds.HONEY_BLOCK).add(BlockItemIds.SOUL_SAND).add(BlockItemIds.MUD);
        tag2(BlockTags.CANNOT_SUPPORT_SEAGRASS).add(BlockItemIds.MAGMA_BLOCK);
        tag2(BlockTags.CANNOT_SUPPORT_KELP).add(BlockItemIds.MAGMA_BLOCK);
        tag2(BlockTags.CANNOT_SUPPORT_SNOW_LAYER).add(BlockItemIds.ICE).add(BlockItemIds.BARRIER);
        tag2(BlockTags.OVERRIDES_MUSHROOM_LIGHT_REQUIREMENT).add(BlockItemIds.MYCELIUM).add(BlockItemIds.PODZOL).add(BlockItemIds.CRIMSON_NYLIUM).add(BlockItemIds.WARPED_NYLIUM);
        tag2(BlockTags.GROWS_CROPS).add(BlockItemIds.FARMLAND);
        tag2(BlockTags.SNAPS_GOAT_HORN).addTag(BlockTags.OVERWORLD_NATURAL_LOGS).add(BlockItemIds.STONE).add(BlockItemIds.PACKED_ICE).add(BlockItemIds.IRON_ORE).add(BlockItemIds.COAL_ORE).add(BlockItemIds.COPPER_ORE).add(BlockItemIds.EMERALD_ORE);
        tag2(BlockTags.INVALID_SPAWN_INSIDE).add(BlockIds.END_PORTAL, BlockIds.END_GATEWAY);
        tag2(BlockTags.TRAIL_RUINS_REPLACEABLE).add(BlockItemIds.GRAVEL);
        tag2(BlockTags.SNIFFER_DIGGABLE_BLOCK).addTag(BlockTags.DIRT).addTag((TagKey) BlockTags.MUD).addTag((TagKey) BlockTags.MOSS_BLOCKS).add(BlockItemIds.GRASS_BLOCK, BlockItemIds.PODZOL);
        tag2(BlockTags.SNIFFER_EGG_HATCH_BOOST).add(BlockItemIds.MOSS_BLOCK);
        tag2(BlockTags.REPLACEABLE).addAll(registries.lookupOrThrow((ResourceKey) Registries.BLOCK).listElements().filter(b -> {
            return ((Block) b.value()).defaultBlockState().canBeReplaced();
        }).map((v0) -> {
            return v0.key();
        }));
        tag2(BlockTags.ENCHANTMENT_POWER_PROVIDER).add(BlockItemIds.BOOKSHELF);
        tag2(BlockTags.ENCHANTMENT_POWER_TRANSMITTER).addTag(BlockTags.REPLACEABLE);
        tag2(BlockTags.MAINTAINS_FARMLAND).add(BlockItemIds.PUMPKIN_CROP).add((ResourceKey) BlockIds.ATTACHED_PUMPKIN_STEM).add(BlockItemIds.MELON_CROP).add((ResourceKey) BlockIds.ATTACHED_MELON_STEM).add(BlockItemIds.BEETROOT_CROP, BlockItemIds.CARROT_CROP, BlockItemIds.POTATO_CROP, BlockItemIds.TORCHFLOWER_CROP, BlockItemIds.TORCHFLOWER, BlockItemIds.PITCHER_CROP, BlockItemIds.WHEAT_CROP).add((ResourceKey) BlockIds.MOVING_PISTON).addTag((TagKey) BlockTags.FENCE_GATES);
        tag2(BlockTags.CAMEL_SAND_STEP_SOUND_BLOCKS).addTag(BlockTags.SAND).addTag((TagKey) BlockTags.CONCRETE_POWDERS);
        tag2(BlockTags.HAPPY_GHAST_AVOIDS).add(BlockItemIds.SWEET_BERRY_CROP, BlockItemIds.CACTUS, BlockItemIds.WITHER_ROSE, BlockItemIds.MAGMA_BLOCK).add((ResourceKey) BlockIds.FIRE).addTag((TagKey) BlockTags.SPELEOTHEMS);
        tag2(BlockTags.DOES_NOT_BLOCK_HOPPERS).addTag(BlockTags.BEEHIVES);
        tag2(BlockTags.SUPPRESSES_BOUNCE).add(BlockItemIds.HONEY_BLOCK);
        tag2(BlockTags.BLOCKS_WIND_CHARGE_EXPLOSIONS).add(BlockItemIds.BARRIER, BlockItemIds.BEDROCK);
        tag2(BlockTags.TRIGGERS_AMBIENT_DESERT_SAND_BLOCK_SOUNDS).add(BlockItemIds.SAND, BlockItemIds.RED_SAND);
        tag2(BlockTags.TRIGGERS_AMBIENT_DESERT_DRY_VEGETATION_BLOCK_SOUNDS).addTag(BlockTags.TERRACOTTA).add(BlockItemIds.SAND, BlockItemIds.RED_SAND);
        tag2(BlockTags.TRIGGERS_AMBIENT_DRIED_GHAST_BLOCK_SOUNDS).add(BlockItemIds.SOUL_SAND, BlockItemIds.SOUL_SOIL);
        tag2(BlockTags.TRIGGERS_AMBIENT_ICE_BLOCK_SOUNDS).add(BlockItemIds.ICE);
        tag2(BlockTags.TRIGGERS_AMBIENT_ICE_CRYSTAL_SOUNDS).add(BlockItemIds.PACKED_ICE);
        tag2(BlockTags.REQUIRED_FOR_POPLAR_LEAF_AMBIENCE).addTag(BlockTags.OVERWORLD_NATURAL_LOGS);
        tag2(BlockTags.SPELEOTHEMS).add(BlockItemIds.ICICLE, BlockItemIds.POINTED_DRIPSTONE, BlockItemIds.SULFUR_SPIKE);
        tag2(BlockTags.SULFUR_SPIKE_REPLACEABLE).add(BlockItemIds.SULFUR, BlockItemIds.CINNABAR);
        tag2(BlockTags.CUSHION_USES_COLLISION_SHAPE).addTag(BlockTags.CAULDRONS).add(BlockItemIds.HOPPER).add(BlockItemIds.COMPOSTER);
        tag2(BlockTags.FOX_IMMUNE_TO).add(BlockItemIds.SWEET_BERRY_CROP);
        tag2(BlockTags.POLAR_BEAR_IMMUNE_TO).add(BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.SNOW_GOLEM_IMMUNE_TO).add(BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.STRAY_IMMUNE_TO).add(BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.WITHER_IMMUNE_TO).add(BlockItemIds.WITHER_ROSE);
        tag2(BlockTags.WITHER_SKELETON_IMMUNE_TO).add(BlockItemIds.WITHER_ROSE);
        tag2(BlockTags.DEFAULT_IMMUNE_TO);
        tag2(BlockTags.BLOCKS_MOTION_NO_LEAVES).addTag(BlockTags.ALL_HANGING_SIGNS).addTag((TagKey) BlockTags.CHAINS).addTag((TagKey) BlockTags.BANNERS).addTag((TagKey) BlockTags.SHULKER_BOXES).addTag((TagKey) BlockTags.LANTERNS).addTag((TagKey) BlockTags.CANDLE_CAKES).addTag((TagKey) BlockTags.LIGHTNING_RODS).addTag((TagKey) BlockTags.BEDS).addTag((TagKey) BlockTags.WOOL).addTag((TagKey) BlockTags.BARS).addTag((TagKey) BlockTags.CAULDRONS).addTag((TagKey) BlockTags.TERRACOTTA).addTag((TagKey) BlockTags.GLAZED_TERRACOTTA).addTag((TagKey) BlockTags.CONCRETE).addTag((TagKey) BlockTags.CONCRETE_POWDERS).addTag((TagKey) BlockTags.COPPER).addTag((TagKey) BlockTags.COPPER_CHESTS).addTag((TagKey) BlockTags.PRESSURE_PLATES).addTag((TagKey) BlockTags.FENCES).addTag((TagKey) BlockTags.FENCE_GATES).addTag((TagKey) BlockTags.WALLS).addTag((TagKey) BlockTags.CORAL_BLOCKS).addTag((TagKey) BlockTags.PLANKS).addTag((TagKey) BlockTags.LOGS).addTag((TagKey) BlockTags.BAMBOO_BLOCKS).addTag((TagKey) BlockTags.WOODEN_SHELVES).addTag((TagKey) BlockTags.STAIRS).addTag((TagKey) BlockTags.SLABS).addTag((TagKey) BlockTags.DOORS).addTag((TagKey) BlockTags.TRAPDOORS).addTag((TagKey) BlockTags.ORES).addTag((TagKey) BlockTags.SPELEOTHEMS).addTag((TagKey) BlockTags.GRASS_BLOCKS).addTag((TagKey) BlockTags.DIRT).addTag((TagKey) BlockTags.SAND).addTag((TagKey) BlockTags.ICE).addTag((TagKey) BlockTags.STONE_BRICKS).addTag((TagKey) BlockTags.ANVIL).addAllBlockItems(BlockItemIds.STAINED_GLASS).addAllBlockItems(BlockItemIds.STAINED_GLASS_PANE).addAllBlockItems(BlockItemIds.CUT_COPPER).addAllBlockItems(BlockItemIds.CHISELED_COPPER).addAllBlockItems(BlockItemIds.COPPER_GRATE).addAllBlockItems(BlockItemIds.COPPER_BULB).add(BlockIds.DEAD_TUBE_CORAL_WALL_FAN, BlockIds.DEAD_BRAIN_CORAL_WALL_FAN, BlockIds.DEAD_BUBBLE_CORAL_WALL_FAN, BlockIds.DEAD_FIRE_CORAL_WALL_FAN, BlockIds.DEAD_HORN_CORAL_WALL_FAN, BlockIds.MOVING_PISTON, BlockIds.PISTON_HEAD).add(BlockItemIds.CAKE, BlockItemIds.TURTLE_EGG, BlockItemIds.DRIED_GHAST, BlockItemIds.DEAD_TUBE_CORAL_BLOCK, BlockItemIds.DEAD_BRAIN_CORAL_BLOCK, BlockItemIds.DEAD_BUBBLE_CORAL_BLOCK, BlockItemIds.DEAD_FIRE_CORAL_BLOCK, BlockItemIds.DEAD_HORN_CORAL_BLOCK, BlockItemIds.DEAD_TUBE_CORAL, BlockItemIds.DEAD_BRAIN_CORAL, BlockItemIds.DEAD_BUBBLE_CORAL, BlockItemIds.DEAD_FIRE_CORAL, BlockItemIds.DEAD_HORN_CORAL, BlockItemIds.DEAD_TUBE_CORAL_FAN, BlockItemIds.DEAD_BRAIN_CORAL_FAN, BlockItemIds.DEAD_BUBBLE_CORAL_FAN, BlockItemIds.DEAD_FIRE_CORAL_FAN, BlockItemIds.DEAD_HORN_CORAL_FAN, BlockItemIds.CONDUIT, BlockItemIds.BAMBOO, BlockItemIds.BELL, BlockItemIds.AMETHYST_CLUSTER, BlockItemIds.LARGE_AMETHYST_BUD, BlockItemIds.MEDIUM_AMETHYST_BUD, BlockItemIds.SMALL_AMETHYST_BUD, BlockItemIds.SCULK_VEIN, BlockItemIds.STONE, BlockItemIds.GRANITE, BlockItemIds.POLISHED_GRANITE, BlockItemIds.DIORITE, BlockItemIds.POLISHED_DIORITE, BlockItemIds.ANDESITE, BlockItemIds.POLISHED_ANDESITE, BlockItemIds.COBBLESTONE, BlockItemIds.BAMBOO_MOSAIC, BlockItemIds.BEDROCK, BlockItemIds.GRAVEL, BlockItemIds.SUSPICIOUS_GRAVEL, BlockItemIds.MANGROVE_ROOTS, BlockItemIds.MUDDY_MANGROVE_ROOTS, BlockItemIds.SPONGE, BlockItemIds.WET_SPONGE, BlockItemIds.GLASS, BlockItemIds.LAPIS_BLOCK, BlockItemIds.DISPENSER, BlockItemIds.SANDSTONE, BlockItemIds.CHISELED_SANDSTONE, BlockItemIds.CUT_SANDSTONE, BlockItemIds.NOTE_BLOCK, BlockItemIds.STICKY_PISTON, BlockItemIds.PISTON, BlockItemIds.GOLD_BLOCK, BlockItemIds.IRON_BLOCK, BlockItemIds.BRICKS, BlockItemIds.TNT, BlockItemIds.BOOKSHELF, BlockItemIds.CHISELED_BOOKSHELF, BlockItemIds.MOSSY_COBBLESTONE, BlockItemIds.OBSIDIAN, BlockItemIds.SPAWNER, BlockItemIds.CREAKING_HEART, BlockItemIds.CHEST, BlockItemIds.DIAMOND_BLOCK, BlockItemIds.CRAFTING_TABLE, BlockItemIds.FARMLAND, BlockItemIds.FURNACE, BlockItemIds.SNOW_BLOCK, BlockItemIds.SNOW_BRICKS, BlockItemIds.CACTUS, BlockItemIds.CLAY, BlockItemIds.JUKEBOX, BlockItemIds.NETHERRACK, BlockItemIds.SOUL_SAND, BlockItemIds.SOUL_SOIL, BlockItemIds.BASALT, BlockItemIds.POLISHED_BASALT, BlockItemIds.GLOWSTONE, BlockItemIds.CARVED_PUMPKIN, BlockItemIds.JACK_O_LANTERN, BlockItemIds.PACKED_MUD, BlockItemIds.MUD_BRICKS, BlockItemIds.INFESTED_STONE, BlockItemIds.INFESTED_COBBLESTONE, BlockItemIds.INFESTED_STONE_BRICKS, BlockItemIds.INFESTED_MOSSY_STONE_BRICKS, BlockItemIds.INFESTED_CRACKED_STONE_BRICKS, BlockItemIds.INFESTED_CHISELED_STONE_BRICKS, BlockItemIds.BROWN_MUSHROOM_BLOCK, BlockItemIds.RED_MUSHROOM_BLOCK, BlockItemIds.MUSHROOM_STEM, BlockItemIds.GLASS_PANE, BlockItemIds.PUMPKIN, BlockItemIds.MELON, BlockItemIds.RESIN_BLOCK, BlockItemIds.RESIN_BRICKS, BlockItemIds.CHISELED_RESIN_BRICKS, BlockItemIds.NETHER_BRICKS, BlockItemIds.ENCHANTING_TABLE, BlockItemIds.BREWING_STAND, BlockItemIds.END_PORTAL_FRAME, BlockItemIds.END_STONE, BlockItemIds.DRAGON_EGG, BlockItemIds.REDSTONE_LAMP, BlockItemIds.ENDER_CHEST, BlockItemIds.EMERALD_BLOCK, BlockItemIds.COMMAND_BLOCK, BlockItemIds.BEACON, BlockItemIds.TRAPPED_CHEST, BlockItemIds.DAYLIGHT_DETECTOR, BlockItemIds.REDSTONE_BLOCK, BlockItemIds.HOPPER, BlockItemIds.QUARTZ_BLOCK, BlockItemIds.CHISELED_QUARTZ_BLOCK, BlockItemIds.QUARTZ_PILLAR, BlockItemIds.DROPPER, BlockItemIds.SLIME_BLOCK, BlockItemIds.BARRIER, BlockItemIds.PRISMARINE, BlockItemIds.PRISMARINE_BRICKS, BlockItemIds.DARK_PRISMARINE, BlockItemIds.SEA_LANTERN, BlockItemIds.HAY_BLOCK, BlockItemIds.COAL_BLOCK, BlockItemIds.RED_SANDSTONE, BlockItemIds.CHISELED_RED_SANDSTONE, BlockItemIds.CUT_RED_SANDSTONE, BlockItemIds.SMOOTH_STONE, BlockItemIds.SMOOTH_SANDSTONE, BlockItemIds.SMOOTH_QUARTZ, BlockItemIds.SMOOTH_RED_SANDSTONE, BlockItemIds.PURPUR_BLOCK, BlockItemIds.PURPUR_PILLAR, BlockItemIds.END_STONE_BRICKS, BlockItemIds.DIRT_PATH, BlockItemIds.REPEATING_COMMAND_BLOCK, BlockItemIds.CHAIN_COMMAND_BLOCK, BlockItemIds.MAGMA_BLOCK, BlockItemIds.NETHER_WART_BLOCK, BlockItemIds.RED_NETHER_BRICKS, BlockItemIds.BONE_BLOCK, BlockItemIds.OBSERVER, BlockItemIds.DRIED_KELP_BLOCK, BlockItemIds.SNIFFER_EGG, BlockItemIds.LOOM, BlockItemIds.BARREL, BlockItemIds.SMOKER, BlockItemIds.BLAST_FURNACE, BlockItemIds.CARTOGRAPHY_TABLE, BlockItemIds.FLETCHING_TABLE, BlockItemIds.GRINDSTONE, BlockItemIds.LECTERN, BlockItemIds.SMITHING_TABLE, BlockItemIds.STONECUTTER, BlockItemIds.CAMPFIRE, BlockItemIds.SOUL_CAMPFIRE, BlockItemIds.WARPED_NYLIUM, BlockItemIds.WARPED_WART_BLOCK, BlockItemIds.CRIMSON_NYLIUM, BlockItemIds.SHROOMLIGHT, BlockItemIds.STRUCTURE_BLOCK, BlockItemIds.JIGSAW, BlockItemIds.TEST_BLOCK, BlockItemIds.TEST_INSTANCE_BLOCK, BlockItemIds.COMPOSTER, BlockItemIds.TARGET, BlockItemIds.BEE_NEST, BlockItemIds.BEEHIVE, BlockItemIds.HONEY_BLOCK, BlockItemIds.HONEYCOMB_BLOCK, BlockItemIds.NETHERITE_BLOCK, BlockItemIds.ANCIENT_DEBRIS, BlockItemIds.CRYING_OBSIDIAN, BlockItemIds.RESPAWN_ANCHOR, BlockItemIds.LODESTONE, BlockItemIds.BLACKSTONE, BlockItemIds.POLISHED_BLACKSTONE, BlockItemIds.POLISHED_BLACKSTONE_BRICKS, BlockItemIds.CRACKED_POLISHED_BLACKSTONE_BRICKS, BlockItemIds.CHISELED_POLISHED_BLACKSTONE, BlockItemIds.GILDED_BLACKSTONE, BlockItemIds.CHISELED_NETHER_BRICKS, BlockItemIds.CRACKED_NETHER_BRICKS, BlockItemIds.QUARTZ_BRICKS, BlockItemIds.AMETHYST_BLOCK, BlockItemIds.BUDDING_AMETHYST, BlockItemIds.TUFF, BlockItemIds.POLISHED_TUFF, BlockItemIds.CHISELED_TUFF, BlockItemIds.TUFF_BRICKS, BlockItemIds.CHISELED_TUFF_BRICKS, BlockItemIds.SULFUR, BlockItemIds.POTENT_SULFUR, BlockItemIds.POLISHED_SULFUR, BlockItemIds.SULFUR_BRICKS, BlockItemIds.CHISELED_SULFUR, BlockItemIds.CINNABAR, BlockItemIds.POLISHED_CINNABAR, BlockItemIds.CINNABAR_BRICKS, BlockItemIds.CHISELED_CINNABAR, BlockItemIds.CALCITE, BlockItemIds.CALCITE_PILLAR, BlockItemIds.POLISHED_CALCITE, BlockItemIds.POLISHED_CALCITE_BRICKS, BlockItemIds.TINTED_GLASS, BlockItemIds.SCULK_SENSOR, BlockItemIds.CALIBRATED_SCULK_SENSOR, BlockItemIds.SCULK, BlockItemIds.SCULK_CATALYST, BlockItemIds.SCULK_SHRIEKER, BlockItemIds.DRIPSTONE_BLOCK, BlockItemIds.MOSS_BLOCK, BlockItemIds.MUD, BlockItemIds.DEEPSLATE, BlockItemIds.COBBLED_DEEPSLATE, BlockItemIds.POLISHED_DEEPSLATE, BlockItemIds.DEEPSLATE_TILES, BlockItemIds.DEEPSLATE_BRICKS, BlockItemIds.CHISELED_DEEPSLATE, BlockItemIds.CRACKED_DEEPSLATE_BRICKS, BlockItemIds.CRACKED_DEEPSLATE_TILES, BlockItemIds.INFESTED_DEEPSLATE, BlockItemIds.SMOOTH_BASALT, BlockItemIds.RAW_IRON_BLOCK, BlockItemIds.RAW_COPPER_BLOCK, BlockItemIds.RAW_GOLD_BLOCK, BlockItemIds.OCHRE_FROGLIGHT, BlockItemIds.VERDANT_FROGLIGHT, BlockItemIds.PEARLESCENT_FROGLIGHT, BlockItemIds.REINFORCED_DEEPSLATE, BlockItemIds.DECORATED_POT, BlockItemIds.CRAFTER, BlockItemIds.TRIAL_SPAWNER, BlockItemIds.CHISELED_SOULSHALE, BlockItemIds.VAULT, BlockItemIds.PALE_MOSS_BLOCK, BlockItemIds.STRAW_BED);
        tag2(BlockTags.BLOCKS_MOTION).addTag(BlockTags.BLOCKS_MOTION_NO_LEAVES).addTag((TagKey) BlockTags.LEAVES);
        tag2(BlockTags.ENTITIES_CAN_TELEPORT_TO).addTag(BlockTags.BLOCKS_MOTION);
        tag2(BlockTags.BLOCKS_DOLPHIN_JUMP).addTag(BlockTags.BLOCKS_MOTION);
        tag2(BlockTags.ICE_MELTS_WHEN_DESTROYED_ABOVE).addTag(BlockTags.BLOCKS_MOTION);
        tag2(BlockTags.MELTS_ICICLE_ABOVE).add(BlockItemIds.MAGMA_BLOCK);
        tag2(BlockTags.CAUSES_SUFFOCATION).addTag(BlockTags.BLOCKS_MOTION);
        tag2(BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP).addTag(BlockTags.BLOCKS_MOTION);
        tag2(BlockTags.BLOCKS_MOTION_IN_HEIGHTMAP_NO_LEAVES).addTag(BlockTags.BLOCKS_MOTION_NO_LEAVES);
        tag2(BlockTags.BLOCKS_LAVA_FIRE_SPREAD).addTag(BlockTags.BLOCKS_MOTION);
        tag2(BlockTags.BLOCKS_FLUID_FLOW).addTag(BlockTags.BLOCKS_MOTION).addTag((TagKey) BlockTags.ALL_SIGNS);
        tag2(BlockTags.WASHED_AWAY_BY_FLUIDS).addTag(BlockTags.FIRE).addTag((TagKey) BlockTags.SAPLINGS).addTag((TagKey) BlockTags.CORALS).addTag((TagKey) BlockTags.WALL_CORALS).addTag((TagKey) BlockTags.AIR).addTag((TagKey) BlockTags.FLOWER_POTS).addTag((TagKey) BlockTags.BUTTONS).addTag((TagKey) BlockTags.WOOL_CARPETS).addTag((TagKey) BlockTags.CANDLES).addTag((TagKey) BlockTags.RAILS).addTag((TagKey) BlockTags.SKULLS).addAllBlockItems(BlockItemIds.COPPER_GOLEM_STATUE).add(BlockIds.WATER, BlockIds.LAVA, BlockIds.TALL_SEAGRASS, BlockIds.WALL_TORCH, BlockIds.REDSTONE_WALL_TORCH, BlockIds.SOUL_WALL_TORCH, BlockIds.COPPER_WALL_TORCH, BlockIds.ATTACHED_PUMPKIN_STEM, BlockIds.ATTACHED_MELON_STEM, BlockIds.KELP_PLANT, BlockIds.WEEPING_VINES_PLANT, BlockIds.TWISTING_VINES_PLANT, BlockIds.CAVE_VINES_PLANT, BlockIds.BIG_DRIPLEAF_STEM, BlockIds.SKELETON_WALL_SKULL, BlockIds.WITHER_SKELETON_WALL_SKULL, BlockIds.ZOMBIE_WALL_HEAD, BlockIds.PLAYER_WALL_HEAD, BlockIds.CREEPER_WALL_HEAD, BlockIds.DRAGON_WALL_HEAD, BlockIds.PIGLIN_WALL_HEAD, BlockIds.BAMBOO_SAPLING).add(BlockItemIds.COBWEB, BlockItemIds.SNOW, BlockItemIds.END_ROD, BlockItemIds.CHORUS_PLANT, BlockItemIds.CHORUS_FLOWER, BlockItemIds.BIG_DRIPLEAF, BlockItemIds.SCAFFOLDING, BlockItemIds.POWDER_SNOW, BlockItemIds.SHORT_GRASS, BlockItemIds.FERN, BlockItemIds.DEAD_BUSH, BlockItemIds.BUSH, BlockItemIds.SHORT_DRY_GRASS, BlockItemIds.TALL_DRY_GRASS, BlockItemIds.SEAGRASS, BlockItemIds.DANDELION, BlockItemIds.GOLDEN_DANDELION, BlockItemIds.TORCHFLOWER, BlockItemIds.POPPY, BlockItemIds.BLUE_ORCHID, BlockItemIds.ALLIUM, BlockItemIds.AZURE_BLUET, BlockItemIds.RED_TULIP, BlockItemIds.ORANGE_TULIP, BlockItemIds.WHITE_TULIP, BlockItemIds.PINK_TULIP, BlockItemIds.OXEYE_DAISY, BlockItemIds.CORNFLOWER, BlockItemIds.WITHER_ROSE, BlockItemIds.LILY_OF_THE_VALLEY, BlockItemIds.BROWN_MUSHROOM, BlockItemIds.RED_MUSHROOM, BlockItemIds.TORCH, BlockItemIds.REDSTONE_DUST, BlockItemIds.WHEAT_CROP, BlockItemIds.LEVER, BlockItemIds.REDSTONE_TORCH, BlockItemIds.CACTUS_FLOWER, BlockItemIds.SOUL_TORCH, BlockItemIds.COPPER_TORCH, BlockItemIds.PUMPKIN_CROP, BlockItemIds.MELON_CROP, BlockItemIds.VINE, BlockItemIds.GLOW_LICHEN, BlockItemIds.RESIN_CLUMP, BlockItemIds.NETHER_WART, BlockItemIds.TRIPWIRE_HOOK, BlockItemIds.TRIPWIRE, BlockItemIds.CARROT_CROP, BlockItemIds.POTATO_CROP, BlockItemIds.LIGHT, BlockItemIds.SUNFLOWER, BlockItemIds.LILAC, BlockItemIds.ROSE_BUSH, BlockItemIds.PEONY, BlockItemIds.TALL_GRASS, BlockItemIds.LARGE_FERN, BlockItemIds.TORCHFLOWER_CROP, BlockItemIds.PITCHER_CROP, BlockItemIds.PITCHER_PLANT, BlockItemIds.BEETROOT_CROP, BlockItemIds.KELP, BlockItemIds.SWEET_BERRY_CROP, BlockItemIds.WARPED_FUNGUS, BlockItemIds.WARPED_ROOTS, BlockItemIds.NETHER_SPROUTS, BlockItemIds.CRIMSON_FUNGUS, BlockItemIds.WEEPING_VINES, BlockItemIds.TWISTING_VINES, BlockItemIds.CRIMSON_ROOTS, BlockItemIds.GLOW_BERRY_CROP, BlockItemIds.SPORE_BLOSSOM, BlockItemIds.PINK_PETALS, BlockItemIds.WILDFLOWERS, BlockItemIds.LEAF_LITTER, BlockItemIds.SMALL_DRIPLEAF, BlockItemIds.HANGING_ROOTS, BlockItemIds.FROGSPAWN, BlockItemIds.PALE_HANGING_MOSS, BlockItemIds.OPEN_EYEBLOSSOM, BlockItemIds.CLOSED_EYEBLOSSOM, BlockItemIds.FIREFLY_BUSH, BlockItemIds.REPEATER, BlockItemIds.LILY_PAD, BlockItemIds.COCOA_CROP, BlockItemIds.COMPARATOR, BlockItemIds.SEA_PICKLE, BlockItemIds.MOSS_CARPET, BlockItemIds.HEAVY_CORE, BlockItemIds.PALE_MOSS_CARPET, BlockItemIds.RED_SHRUB, BlockItemIds.SHELF_MUSHROOM, BlockItemIds.STRAW_BED);
        tag2(BlockTags.AIR).add(BlockItemIds.AIR).add(BlockIds.VOID_AIR, BlockIds.CAVE_AIR);
        tag2(BlockTags.DANGEROUS_FOR_TELEPORTATION).add(BlockIds.FIRE, BlockIds.SOUL_FIRE, BlockIds.LAVA_CAULDRON).add(BlockItemIds.CAMPFIRE, BlockItemIds.SOUL_CAMPFIRE, BlockItemIds.CACTUS, BlockItemIds.MAGMA_BLOCK, BlockItemIds.SWEET_BERRY_CROP, BlockItemIds.WITHER_ROSE, BlockItemIds.POINTED_DRIPSTONE, BlockItemIds.POWDER_SNOW, BlockItemIds.SULFUR_SPIKE, BlockItemIds.ICICLE);
        tag2(BlockTags.CAT_DOES_NOT_TELEPORT_TO).addTag(BlockTags.DANGEROUS_FOR_TELEPORTATION);
        tag2(BlockTags.ENDERMAN_DOES_NOT_TELEPORT_TO).addTag(BlockTags.DANGEROUS_FOR_TELEPORTATION).add(BlockItemIds.BEDROCK);
        tag2(BlockTags.SHULKER_DOES_NOT_TELEPORT_TO).add(BlockItemIds.BEDROCK);
        tag2(BlockTags.PATHFINDING_AVOID_IN_AIR).add(BlockItemIds.COCOA_CROP);
        tag2(BlockTags.PATHFINDING_DAMAGE_CAUTIOUS).add(BlockItemIds.WITHER_ROSE).addTag((TagKey) BlockTags.SPELEOTHEMS);
        tag2(BlockTags.PATHFINDING_DAMAGING).add(BlockItemIds.CACTUS).add(BlockItemIds.SWEET_BERRY_CROP);
        tag2(BlockTags.PATHFINDING_DROP_DOWN).addTag(BlockTags.TRAPDOORS).add(BlockItemIds.LILY_PAD).add(BlockItemIds.BIG_DRIPLEAF);
        tag2(BlockTags.PATHFINDING_LEAVES).addTag(BlockTags.LEAVES);
        tag2(BlockTags.PATHFINDING_POWDER_SNOW).add(BlockItemIds.POWDER_SNOW);
        tag2(BlockTags.PATHFINDING_OPEN).addTag(BlockTags.AIR);
        tag2(BlockTags.PATHFINDING_RAILS).addTag(BlockTags.RAILS);
        tag2(BlockTags.PATHFINDING_STICKY).add(BlockItemIds.HONEY_BLOCK);
    }
}
