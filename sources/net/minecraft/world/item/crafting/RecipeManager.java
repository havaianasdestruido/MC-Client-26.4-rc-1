package net.minecraft.world.item.crafting;

import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.crafting.SelectableRecipe;
import net.minecraft.world.item.crafting.display.RecipeDisplay;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeManager.class */
public class RecipeManager implements RecipeAccess {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Map<ResourceKey<RecipePropertySet>, IngredientExtractor> RECIPE_PROPERTY_SETS = Map.of(RecipePropertySet.SMITHING_ADDITION, recipe -> {
        if (recipe instanceof SmithingRecipe) {
            SmithingRecipe smithingRecipe = (SmithingRecipe) recipe;
            return smithingRecipe.additionIngredient();
        }
        return Optional.empty();
    }, RecipePropertySet.SMITHING_BASE, recipe2 -> {
        if (recipe2 instanceof SmithingRecipe) {
            SmithingRecipe smithingRecipe = (SmithingRecipe) recipe2;
            return Optional.of(smithingRecipe.baseIngredient());
        }
        return Optional.empty();
    }, RecipePropertySet.SMITHING_TEMPLATE, recipe3 -> {
        if (recipe3 instanceof SmithingRecipe) {
            SmithingRecipe smithingRecipe = (SmithingRecipe) recipe3;
            return smithingRecipe.templateIngredient();
        }
        return Optional.empty();
    }, RecipePropertySet.FURNACE_INPUT, forSingleInput(RecipeType.SMELTING), RecipePropertySet.BLAST_FURNACE_INPUT, forSingleInput(RecipeType.BLASTING), RecipePropertySet.SMOKER_INPUT, forSingleInput(RecipeType.SMOKING), RecipePropertySet.CAMPFIRE_INPUT, forSingleInput(RecipeType.CAMPFIRE_COOKING), RecipePropertySet.BREWING_INPUTS, recipe4 -> {
        if (recipe4 instanceof BrewingRecipe) {
            BrewingRecipe brewingRecipe = (BrewingRecipe) recipe4;
            return Optional.of(brewingRecipe.getInput().ingredient());
        }
        return Optional.empty();
    }, RecipePropertySet.BREWING_REAGENTS, recipe5 -> {
        if (recipe5 instanceof BrewingRecipe) {
            BrewingRecipe brewingRecipe = (BrewingRecipe) recipe5;
            return Optional.of(brewingRecipe.getReagent().ingredient());
        }
        return Optional.empty();
    });
    private final RecipeMap recipes;
    private Map<ResourceKey<RecipePropertySet>, RecipePropertySet> propertySets = Map.of();
    private SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes = SelectableRecipe.SingleInputSet.empty();
    private List<ServerDisplayInfo> allDisplays = List.of();
    private Map<ResourceKey<Recipe<?>>, List<ServerDisplayInfo>> recipeToDisplay = Map.of();
    private final Collection<RecipeHolder<?>> learnableRecipes;

    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeManager$CachedCheck.class */
    public interface CachedCheck<I extends RecipeInput, T extends Recipe<I>> {
        Optional<RecipeHolder<T>> getRecipeFor(I input, ServerLevel level);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeManager$IngredientExtractor.class */
    public interface IngredientExtractor {
        Optional<Ingredient> apply(Recipe<?> recipe);
    }

    public RecipeManager(final HolderLookup.Provider registries) {
        HolderLookup.RegistryLookup<Recipe<?>> recipeRegistries = registries.lookupOrThrow((ResourceKey) Registries.RECIPE);
        this.recipes = RecipeMap.create(recipeRegistries);
        this.learnableRecipes = (Collection) this.recipes.values().stream().filter(r -> {
            return !r.value().isSpecial();
        }).collect(Collectors.toUnmodifiableList());
    }

    public void finalizeRecipeLoading(final FeatureFlagSet enabledFlags) {
        List<SelectableRecipe.SingleInputEntry<StonecutterRecipe>> stonecutterRecipes = new ArrayList<>();
        List<IngredientCollector> propertySetCollectors = RECIPE_PROPERTY_SETS.entrySet().stream().map(e -> {
            return new IngredientCollector((ResourceKey) e.getKey(), (IngredientExtractor) e.getValue());
        }).toList();
        this.recipes.values().forEach(recipeHolder -> {
            Recipe<?> recipe = recipeHolder.value();
            if (!recipe.isSpecial() && recipe.placementInfo().isImpossibleToPlace()) {
                LOGGER.warn("Recipe {} can't be placed due to empty ingredients and will be ignored", recipeHolder.id().identifier());
                return;
            }
            propertySetCollectors.forEach(c -> {
                c.accept((Recipe<?>) recipe);
            });
            if (recipe instanceof StonecutterRecipe) {
                StonecutterRecipe stonecutterRecipe = (StonecutterRecipe) recipe;
                if (isIngredientEnabled(enabledFlags, stonecutterRecipe.input()) && stonecutterRecipe.resultDisplay().isEnabled(enabledFlags)) {
                    stonecutterRecipes.add(new SelectableRecipe.SingleInputEntry(stonecutterRecipe.input(), new SelectableRecipe(stonecutterRecipe.resultDisplay(), Optional.of(recipeHolder))));
                }
            }
        });
        this.propertySets = (Map) propertySetCollectors.stream().collect(Collectors.toUnmodifiableMap(c -> {
            return c.key;
        }, c2 -> {
            return c2.asPropertySet(enabledFlags);
        }));
        this.stonecutterRecipes = new SelectableRecipe.SingleInputSet<>(stonecutterRecipes);
        this.allDisplays = unpackRecipeInfo(this.recipes.values(), enabledFlags);
        this.recipeToDisplay = (Map) this.allDisplays.stream().collect(Collectors.groupingBy(r -> {
            return r.parent.id();
        }, IdentityHashMap::new, Collectors.toList()));
    }

    private static List<Ingredient> filterDisabled(final FeatureFlagSet enabledFlags, final List<Ingredient> ingredients) {
        ingredients.removeIf(e -> {
            return !isIngredientEnabled(enabledFlags, e);
        });
        return ingredients;
    }

    private static boolean isIngredientEnabled(final FeatureFlagSet enabledFlags, final Ingredient ingredient) {
        return ingredient.items().allMatch(i -> {
            return ((Item) i.value()).isEnabled(enabledFlags);
        });
    }

    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(final RecipeType<T> type, final I input, final Level level, final ResourceKey<Recipe<?>> recipeHint) {
        RecipeHolder<T> hintedRecipe = recipeHint != null ? byKeyTyped(type, recipeHint) : null;
        return getRecipeFor(type, (RecipeType<T>) input, level, hintedRecipe);
    }

    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(final RecipeType<T> type, final I input, final Level level, final RecipeHolder<T> recipeHint) {
        if (recipeHint != null && recipeHint.value().matches(input, level)) {
            return Optional.of(recipeHint);
        }
        return getRecipeFor(type, input, level);
    }

    public <I extends RecipeInput, T extends Recipe<I>> Optional<RecipeHolder<T>> getRecipeFor(final RecipeType<T> type, final I input, final Level level) {
        return this.recipes.getRecipesFor(type, input, level).findFirst();
    }

    public Optional<RecipeHolder<?>> byKey(final ResourceKey<Recipe<?>> recipeId) {
        return Optional.ofNullable(this.recipes.byKey(recipeId));
    }

    private <T extends Recipe<?>> RecipeHolder<T> byKeyTyped(final RecipeType<T> type, final ResourceKey<Recipe<?>> recipeId) {
        RecipeHolder<T> recipeHolder = (RecipeHolder<T>) this.recipes.byKey(recipeId);
        if (recipeHolder != null && recipeHolder.value().getType().equals(type)) {
            return recipeHolder;
        }
        return null;
    }

    public Map<ResourceKey<RecipePropertySet>, RecipePropertySet> getSynchronizedItemProperties() {
        return this.propertySets;
    }

    public SelectableRecipe.SingleInputSet<StonecutterRecipe> getSynchronizedStonecutterRecipes() {
        return this.stonecutterRecipes;
    }

    @Override // net.minecraft.world.item.crafting.RecipeAccess
    public RecipePropertySet propertySet(final ResourceKey<RecipePropertySet> id) {
        return this.propertySets.getOrDefault(id, RecipePropertySet.EMPTY);
    }

    @Override // net.minecraft.world.item.crafting.RecipeAccess
    public SelectableRecipe.SingleInputSet<StonecutterRecipe> stonecutterRecipes() {
        return this.stonecutterRecipes;
    }

    public Collection<RecipeHolder<?>> getRecipes() {
        return this.recipes.values();
    }

    public Collection<RecipeHolder<?>> getLearnableRecipes() {
        return this.learnableRecipes;
    }

    public ServerDisplayInfo getRecipeFromDisplay(final RecipeDisplayId id) {
        int index = id.index();
        if (index < 0 || index >= this.allDisplays.size()) {
            return null;
        }
        return this.allDisplays.get(index);
    }

    public void listDisplaysForRecipe(final ResourceKey<Recipe<?>> id, final Consumer<RecipeDisplayEntry> output) {
        List<ServerDisplayInfo> recipes = this.recipeToDisplay.get(id);
        if (recipes != null) {
            recipes.forEach(e -> {
                output.accept(e.display);
            });
        }
    }

    public static <I extends RecipeInput, T extends Recipe<I>> CachedCheck<I, T> createCheck(final RecipeType<T> type) {
        return (CachedCheck<I, T>) new CachedCheck<I, T>() { // from class: net.minecraft.world.item.crafting.RecipeManager.1
            private ResourceKey<Recipe<?>> lastRecipe;

            /* JADX WARN: Incorrect types in method signature: (TI;Lnet/minecraft/server/level/ServerLevel;)Ljava/util/Optional<Lnet/minecraft/world/item/crafting/RecipeHolder<TT;>;>; */
            @Override // net.minecraft.world.item.crafting.RecipeManager.CachedCheck
            public Optional getRecipeFor(final RecipeInput input, final ServerLevel level) {
                RecipeManager recipeManager = level.recipeAccess();
                Optional<RecipeHolder<T>> result = recipeManager.getRecipeFor(RecipeType.this, (RecipeType) input, (Level) level, this.lastRecipe);
                if (result.isPresent()) {
                    RecipeHolder<T> unpackedResult = result.get();
                    this.lastRecipe = unpackedResult.id();
                    return Optional.of(unpackedResult);
                }
                return Optional.empty();
            }
        };
    }

    /* JADX WARN: Type inference failed for: r0v11, types: [net.minecraft.world.item.crafting.Recipe] */
    private static List<ServerDisplayInfo> unpackRecipeInfo(final Iterable<RecipeHolder<?>> recipes, final FeatureFlagSet enabledFeatures) {
        OptionalInt groupId;
        Optional<List<Ingredient>> placementCheck;
        List<ServerDisplayInfo> result = new ArrayList<>();
        Object2IntOpenHashMap object2IntOpenHashMap = new Object2IntOpenHashMap();
        for (RecipeHolder<?> recipeHolder : recipes) {
            ?? value = recipeHolder.value();
            if (value.group().isEmpty()) {
                groupId = OptionalInt.empty();
            } else {
                groupId = OptionalInt.of(object2IntOpenHashMap.computeIfAbsent(value.group(), id -> {
                    return object2IntOpenHashMap.size();
                }));
            }
            if (value.isSpecial()) {
                placementCheck = Optional.empty();
            } else {
                placementCheck = Optional.of(value.placementInfo().ingredients());
            }
            for (RecipeDisplay recipeDisplay : value.display()) {
                if (recipeDisplay.isEnabled(enabledFeatures)) {
                    int nextDisplayId = result.size();
                    RecipeDisplayId id2 = new RecipeDisplayId(nextDisplayId);
                    RecipeDisplayEntry entry = new RecipeDisplayEntry(id2, recipeDisplay, groupId, value.recipeBookCategory(), placementCheck);
                    result.add(new ServerDisplayInfo(entry, recipeHolder));
                }
            }
        }
        return result;
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeManager$ServerDisplayInfo.class */
    public static final class ServerDisplayInfo extends Record {
        private final RecipeDisplayEntry display;
        private final RecipeHolder<?> parent;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.crafting.RecipeManager.ServerDisplayInfo.toString():java.lang.String
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.crafting.RecipeManager.ServerDisplayInfo.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.world.item.crafting.RecipeManager.ServerDisplayInfo.hashCode():int
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.crafting.RecipeManager.ServerDisplayInfo.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
            	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
            	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
            */
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.world.item.crafting.RecipeManager.ServerDisplayInfo.equals(java.lang.Object):boolean
            jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
            	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
            	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
            	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
            	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
            	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
            	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
            	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
            	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
            	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
            	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.world.item.crafting.RecipeManager.ServerDisplayInfo.equals(java.lang.Object):boolean");
        }

        public ServerDisplayInfo(RecipeDisplayEntry display, RecipeHolder<?> parent) {
            this.display = display;
            this.parent = parent;
        }

        public RecipeDisplayEntry display() {
            return this.display;
        }

        public RecipeHolder<?> parent() {
            return this.parent;
        }
    }

    private static IngredientExtractor forSingleInput(final RecipeType<? extends SingleItemRecipe> type) {
        return recipe -> {
            if (recipe.getType() == type && (recipe instanceof SingleItemRecipe)) {
                SingleItemRecipe singleItemRecipe = (SingleItemRecipe) recipe;
                return Optional.of(singleItemRecipe.input());
            }
            return Optional.empty();
        };
    }

    /* loaded from: client (1).jar:net/minecraft/world/item/crafting/RecipeManager$IngredientCollector.class */
    public static class IngredientCollector implements Consumer<Recipe<?>> {
        private final ResourceKey<RecipePropertySet> key;
        private final IngredientExtractor extractor;
        private final List<Ingredient> ingredients = new ArrayList();

        protected IngredientCollector(final ResourceKey<RecipePropertySet> key, final IngredientExtractor extractor) {
            this.key = key;
            this.extractor = extractor;
        }

        @Override // java.util.function.Consumer
        public void accept(final Recipe<?> recipe) {
            Optional<Ingredient> apply = this.extractor.apply(recipe);
            List<Ingredient> list = this.ingredients;
            Objects.requireNonNull(list);
            apply.ifPresent((v1) -> {
                r1.add(v1);
            });
        }

        public RecipePropertySet asPropertySet(final FeatureFlagSet enabledFeatures) {
            return RecipePropertySet.create(RecipeManager.filterDisabled(enabledFeatures, this.ingredients));
        }
    }
}
