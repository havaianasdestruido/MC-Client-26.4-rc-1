package net.minecraft.data;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.block.Block;

/* loaded from: client (1).jar:net/minecraft/data/BlockFamily.class */
public class BlockFamily {
    private final Block baseBlock;
    private final Map<Variant, Block> variants = new HashMap();
    private boolean generateModel = true;
    private boolean generateCraftingRecipe = true;
    private boolean generateSmeltingRecipe = true;
    private boolean generateStonecutterRecipe = false;
    private String recipeGroupPrefix;
    private String recipeUnlockedBy;

    /* loaded from: client (1).jar:net/minecraft/data/BlockFamily$Variant.class */
    public enum Variant {
        BUTTON("button"),
        CARPET("carpet"),
        CHISELED("chiseled") { // from class: net.minecraft.data.BlockFamily.Variant.1
            @Override // net.minecraft.data.BlockFamily.Variant
            public Variant getBaseVariantForCrafting() {
                return SLAB;
            }
        },
        CRACKED("cracked"),
        CUT("cut") { // from class: net.minecraft.data.BlockFamily.Variant.2
            @Override // net.minecraft.data.BlockFamily.Variant
            public String getPrefixedRecipeGroup(final String prefix) {
                return prefix;
            }
        },
        DOOR("door"),
        CUSTOM_FENCE("fence"),
        FENCE("fence"),
        CUSTOM_FENCE_GATE("fence_gate"),
        FENCE_GATE("fence_gate"),
        CUSTOM_HANGING_SIGN("hanging_sign") { // from class: net.minecraft.data.BlockFamily.Variant.3
            @Override // net.minecraft.data.BlockFamily.Variant
            public Variant getBaseVariantForCrafting() {
                return STRIPPED_LOG;
            }
        },
        HANGING_SIGN("hanging_sign") { // from class: net.minecraft.data.BlockFamily.Variant.4
            @Override // net.minecraft.data.BlockFamily.Variant
            public Variant getBaseVariantForCrafting() {
                return STRIPPED_LOG;
            }
        },
        LOG("log"),
        STRIPPED_LOG("stripped_log"),
        MOSAIC("mosaic"),
        SIGN("sign"),
        SLAB("slab"),
        STAIRS("stairs"),
        PRESSURE_PLATE("pressure_plate"),
        POLISHED("polished"),
        TRAPDOOR("trapdoor"),
        WALL("wall"),
        WALL_SIGN("wall_sign"),
        CUSTOM_WALL_HANGING_SIGN("wall_hanging_sign"),
        WALL_HANGING_SIGN("wall_hanging_sign"),
        BRICKS("bricks"),
        COBBLED("cobbled"),
        TILES("tiles"),
        PILLAR("pillar");
        
        private final String recipeGroup;

        Variant(final String recipeGroup) {
            this.recipeGroup = recipeGroup;
        }

        public String getRecipeGroup() {
            return this.recipeGroup;
        }

        public String getPrefixedRecipeGroup(final String prefix) {
            return prefix + "_" + getRecipeGroup();
        }

        public Variant getBaseVariantForCrafting() {
            return null;
        }
    }

    private BlockFamily(final Block baseBlock) {
        this.baseBlock = baseBlock;
    }

    public Block getBaseBlock() {
        return this.baseBlock;
    }

    public Map<Variant, Block> getVariants() {
        return this.variants;
    }

    public Block get(final Variant variant) {
        return this.variants.get(variant);
    }

    public boolean shouldGenerateModel() {
        return this.generateModel;
    }

    public boolean shouldGenerateCraftingRecipe() {
        return this.generateCraftingRecipe;
    }

    public boolean shouldGenerateSmeltingRecipe() {
        return this.generateSmeltingRecipe;
    }

    public boolean shouldGenerateStonecutterRecipe() {
        return this.generateStonecutterRecipe;
    }

    public Optional<String> getRecipeGroupPrefix() {
        if (StringUtil.isBlank(this.recipeGroupPrefix)) {
            return Optional.empty();
        }
        return Optional.of(this.recipeGroupPrefix);
    }

    public Optional<String> getRecipeUnlockedBy() {
        if (StringUtil.isBlank(this.recipeUnlockedBy)) {
            return Optional.empty();
        }
        return Optional.of(this.recipeUnlockedBy);
    }

    /* loaded from: client (1).jar:net/minecraft/data/BlockFamily$Builder.class */
    public static class Builder {
        private final BlockFamily family;

        public Builder(final Block baseBlock) {
            this.family = new BlockFamily(baseBlock);
        }

        public BlockFamily getFamily() {
            return this.family;
        }

        public Builder button(final Block button) {
            this.family.variants.put(Variant.BUTTON, button);
            return this;
        }

        public Builder carpet(final Block carpet) {
            this.family.variants.put(Variant.CARPET, carpet);
            return this;
        }

        public Builder chiseled(final Block chiseled) {
            this.family.variants.put(Variant.CHISELED, chiseled);
            return this;
        }

        public Builder mosaic(final Block mosaic) {
            this.family.variants.put(Variant.MOSAIC, mosaic);
            return this;
        }

        public Builder cracked(final Block cracked) {
            this.family.variants.put(Variant.CRACKED, cracked);
            return this;
        }

        public Builder tiles(final Block tiles) {
            this.family.variants.put(Variant.TILES, tiles);
            return this;
        }

        public Builder pillar(final Block pillar) {
            this.family.variants.put(Variant.PILLAR, pillar);
            return this;
        }

        public Builder cut(final Block cut) {
            this.family.variants.put(Variant.CUT, cut);
            return this;
        }

        public Builder door(final Block door) {
            this.family.variants.put(Variant.DOOR, door);
            return this;
        }

        public Builder customFence(final Block fence) {
            this.family.variants.put(Variant.CUSTOM_FENCE, fence);
            return this;
        }

        public Builder fence(final Block fence) {
            this.family.variants.put(Variant.FENCE, fence);
            return this;
        }

        public Builder customFenceGate(final Block fenceGate) {
            this.family.variants.put(Variant.CUSTOM_FENCE_GATE, fenceGate);
            return this;
        }

        public Builder fenceGate(final Block fenceGate) {
            this.family.variants.put(Variant.FENCE_GATE, fenceGate);
            return this;
        }

        public Builder sign(final Block sign, final Block wallSign) {
            this.family.variants.put(Variant.SIGN, sign);
            this.family.variants.put(Variant.WALL_SIGN, wallSign);
            return this;
        }

        public Builder customHangingSign(final Block sign, final Block wallSign) {
            this.family.variants.put(Variant.CUSTOM_HANGING_SIGN, sign);
            this.family.variants.put(Variant.CUSTOM_WALL_HANGING_SIGN, wallSign);
            return this;
        }

        public Builder hangingSign(final Block sign, final Block wallSign) {
            this.family.variants.put(Variant.HANGING_SIGN, sign);
            this.family.variants.put(Variant.WALL_HANGING_SIGN, wallSign);
            return this;
        }

        public Builder log(final Block log) {
            this.family.variants.put(Variant.LOG, log);
            return this;
        }

        public Builder strippedLog(final Block strippedLog) {
            this.family.variants.put(Variant.STRIPPED_LOG, strippedLog);
            return this;
        }

        public Builder slab(final Block slab) {
            this.family.variants.put(Variant.SLAB, slab);
            return this;
        }

        public Builder stairs(final Block stairs) {
            this.family.variants.put(Variant.STAIRS, stairs);
            return this;
        }

        public Builder pressurePlate(final Block pressurePlate) {
            this.family.variants.put(Variant.PRESSURE_PLATE, pressurePlate);
            return this;
        }

        public Builder polished(final Block polished) {
            this.family.variants.put(Variant.POLISHED, polished);
            return this;
        }

        public Builder trapdoor(final Block trapdoor) {
            this.family.variants.put(Variant.TRAPDOOR, trapdoor);
            return this;
        }

        public Builder wall(final Block wall) {
            this.family.variants.put(Variant.WALL, wall);
            return this;
        }

        public Builder cobbled(final Block cobble) {
            this.family.variants.put(Variant.COBBLED, cobble);
            return this;
        }

        public Builder bricks(final Block bricks) {
            this.family.variants.put(Variant.BRICKS, bricks);
            return this;
        }

        public Builder dontGenerateModel() {
            this.family.generateModel = false;
            return this;
        }

        public Builder dontGenerateCraftingRecipe() {
            this.family.generateCraftingRecipe = false;
            return this;
        }

        public Builder dontGenerateSmeltingRecipe() {
            this.family.generateSmeltingRecipe = false;
            return this;
        }

        public Builder generateStonecutterRecipe() {
            this.family.generateStonecutterRecipe = true;
            return this;
        }

        public Builder recipeGroupPrefix(final String recipeGroupPrefix) {
            this.family.recipeGroupPrefix = recipeGroupPrefix;
            return this;
        }

        public Builder recipeUnlockedBy(final String recipeUnlockedBy) {
            this.family.recipeUnlockedBy = recipeUnlockedBy;
            return this;
        }
    }
}
