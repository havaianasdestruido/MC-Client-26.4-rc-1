package net.minecraft.client.gui.screens;

import com.google.common.base.Splitter;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.FlatLevelGeneratorPresetTags;
import net.minecraft.util.CommonColors;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorPreset;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;
import net.minecraft.world.level.levelgen.placement.PlacedFeature;
import net.minecraft.world.level.levelgen.structure.StructureSet;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/PresetFlatWorldScreen.class */
public class PresetFlatWorldScreen extends Screen {
    private static final int SLOT_BG_SIZE = 18;
    private static final int SLOT_STAT_HEIGHT = 20;
    private static final int SLOT_BG_X = 1;
    private static final int SLOT_BG_Y = 1;
    private static final int SLOT_FG_X = 2;
    private static final int SLOT_FG_Y = 2;
    private final CreateFlatWorldScreen parent;
    private Component shareText;
    private Component listText;
    private PresetsList list;
    private Button selectButton;
    private EditBox export;
    private FlatLevelGeneratorSettings settings;
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ResourceKey<Biome> DEFAULT_BIOME = Biomes.PLAINS;
    public static final Component UNKNOWN_PRESET = Component.translatable("flat_world_preset.unknown");

    public PresetFlatWorldScreen(final CreateFlatWorldScreen parent) {
        super(Component.translatable("createWorld.customize.presets.title"));
        this.parent = parent;
    }

    private static FlatLayerInfo getLayerInfoFromString(final HolderGetter<Block> blocks, final String input, final int firstFree) {
        String blockId;
        int height;
        List<String> parts = Splitter.on('*').limit(2).splitToList(input);
        if (parts.size() == 2) {
            blockId = parts.get(1);
            try {
                height = Math.max(Integer.parseInt(parts.get(0)), 0);
            } catch (NumberFormatException e) {
                LOGGER.error("Error while parsing flat world string", e);
                return null;
            }
        } else {
            blockId = parts.get(0);
            height = 1;
        }
        int firstAbove = Math.min(firstFree + height, DimensionType.Y_SIZE);
        int actualHeight = firstAbove - firstFree;
        try {
            Optional<Holder.Reference<Block>> block = blocks.get(ResourceKey.create(Registries.BLOCK, Identifier.parse(blockId)));
            if (block.isEmpty()) {
                LOGGER.error("Error while parsing flat world string => Unknown block, {}", blockId);
                return null;
            }
            return new FlatLayerInfo(actualHeight, block.get());
        } catch (Exception e2) {
            LOGGER.error("Error while parsing flat world string", e2);
            return null;
        }
    }

    private static List<FlatLayerInfo> getLayersInfoFromString(final HolderGetter<Block> blocks, final String input) {
        List<FlatLayerInfo> result = new ArrayList<>();
        String[] depths = input.split(",");
        int firstFree = 0;
        for (String depth : depths) {
            FlatLayerInfo layer = getLayerInfoFromString(blocks, depth, firstFree);
            if (layer == null) {
                return Collections.emptyList();
            }
            int maxHeight = DimensionType.Y_SIZE - firstFree;
            if (maxHeight > 0) {
                result.add(layer.heightLimited(maxHeight));
                firstFree += layer.getHeight();
            }
        }
        return result;
    }

    /* JADX WARN: Multi-variable type inference failed */
    public static FlatLevelGeneratorSettings fromString(final HolderGetter<Block> blocks, final HolderGetter<Biome> biomes, final HolderGetter<StructureSet> structureSets, final HolderGetter<PlacedFeature> placedFeatures, final String definition, final FlatLevelGeneratorSettings settings) {
        Iterator<String> parts = Splitter.on(';').split(definition).iterator();
        if (!parts.hasNext()) {
            return FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
        }
        List<FlatLayerInfo> layers = getLayersInfoFromString(blocks, parts.next());
        if (layers.isEmpty()) {
            return FlatLevelGeneratorSettings.getDefault(biomes, structureSets, placedFeatures);
        }
        Holder.Reference<Biome> defaultBiome = biomes.getOrThrow(DEFAULT_BIOME);
        Holder<Biome> biome = defaultBiome;
        if (parts.hasNext()) {
            String biomeName = parts.next();
            Optional map = Optional.ofNullable(Identifier.tryParse(biomeName)).map(id -> {
                return ResourceKey.create(Registries.BIOME, id);
            });
            Objects.requireNonNull(biomes);
            biome = (Holder) map.flatMap(this::get).orElseGet(() -> {
                LOGGER.warn("Invalid biome: {}", biomeName);
                return defaultBiome;
            });
        }
        return settings.withBiomeAndLayers(layers, settings.structureOverrides(), biome);
    }

    private static String save(final FlatLevelGeneratorSettings settings) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < settings.getLayersInfo().size(); i++) {
            if (i > 0) {
                builder.append(",");
            }
            builder.append(settings.getLayersInfo().get(i));
        }
        builder.append(";");
        builder.append(settings.getBiome().unwrapKey().map((v0) -> {
            return v0.identifier();
        }).orElseThrow(() -> {
            return new IllegalStateException("Biome not registered");
        }));
        return builder.toString();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r1v28, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r2v5, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.shareText = Component.translatable("createWorld.customize.presets.share");
        this.listText = Component.translatable("createWorld.customize.presets.list");
        this.export = new EditBox(this.font, 50, 40, this.width - 100, 20, this.shareText);
        this.export.setMaxLength(1230);
        WorldCreationContext worldCreatingContext = this.parent.parent.getUiState().getSettings();
        HolderLookup.Provider registryAccess = worldCreatingContext.worldgenLoadContext();
        FeatureFlagSet enabledFeatures = worldCreatingContext.dataConfiguration().enabledFeatures();
        HolderGetter<Biome> biomes = registryAccess.lookupOrThrow((ResourceKey) Registries.BIOME);
        HolderGetter<StructureSet> structureSets = registryAccess.lookupOrThrow((ResourceKey) Registries.STRUCTURE_SET);
        HolderGetter<PlacedFeature> placedFeatures = registryAccess.lookupOrThrow((ResourceKey) Registries.PLACED_FEATURE);
        HolderGetter<Block> blocks = registryAccess.lookupOrThrow((ResourceKey) Registries.BLOCK).filterFeatures(enabledFeatures);
        this.export.setValue(save(this.parent.settings()));
        this.settings = this.parent.settings();
        addWidget(this.export);
        this.list = (PresetsList) addRenderableWidget(new PresetsList(this, registryAccess, enabledFeatures));
        this.selectButton = (Button) addRenderableWidget(Button.builder(Component.translatable("createWorld.customize.presets.select"), button -> {
            FlatLevelGeneratorSettings generator = fromString(blocks, biomes, structureSets, placedFeatures, this.export.getValue(), this.settings);
            this.parent.setConfig(generator);
            this.minecraft.gui.setScreen(this.parent);
        }).bounds((this.width / 2) - 155, this.height - 28, 150, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            this.minecraft.gui.setScreen(this.parent);
        }).bounds((this.width / 2) + 5, this.height - 28, 150, 20).build());
        updateButtonValidity(this.list.getSelected() != 0);
    }

    @Override // net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean mouseScrolled(final double x, final double y, final double scrollX, final double scrollY) {
        return this.list.mouseScrolled(x, y, scrollX, scrollY);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void resize(final int width, final int height) {
        String oldEdit = this.export.getValue();
        init(width, height);
        this.export.setValue(oldEdit);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        graphics.centeredText(this.font, this.title, this.width / 2, 8, -1);
        graphics.text(this.font, this.shareText, 51, 30, CommonColors.LIGHT_GRAY);
        graphics.text(this.font, this.listText, 51, 68, CommonColors.LIGHT_GRAY);
        this.export.extractRenderState(graphics);
    }

    public void updateButtonValidity(final boolean hasSelected) {
        this.selectButton.active = hasSelected || this.export.getValue().length() > 1;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/PresetFlatWorldScreen$PresetsList.class */
    public class PresetsList extends ObjectSelectionList<Entry> {
        final /* synthetic */ PresetFlatWorldScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public PresetsList(final PresetFlatWorldScreen this$0, final HolderGetter.Provider access, final FeatureFlagSet enabledFeatures) {
            super(this$0.minecraft, this$0.width, this$0.height - InputConstants.KEYCODE_U, 80, 24);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            for (Holder<FlatLevelGeneratorPreset> preset : access.lookupOrThrow(Registries.FLAT_LEVEL_GENERATOR_PRESET).getTagOrEmpty(FlatLevelGeneratorPresetTags.VISIBLE)) {
                Set<Block> disabledBlocks = (Set) preset.value().settings().getLayersInfo().stream().map(p -> {
                    return p.getBlockState().getBlock();
                }).filter(b -> {
                    return !b.isEnabled(enabledFeatures);
                }).collect(Collectors.toSet());
                if (!disabledBlocks.isEmpty()) {
                    PresetFlatWorldScreen.LOGGER.info("Discarding flat world preset {} since it contains experimental blocks {}", preset.unwrapKey().map(e -> {
                        return e.identifier().toString();
                    }).orElse("<unknown>"), disabledBlocks);
                } else {
                    addEntry(new Entry(this, preset));
                }
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((PresetsList) selected);
            this.this$0.updateButtonValidity(selected != null);
        }

        @Override // net.minecraft.client.gui.components.events.GuiEventListener
        public boolean keyPressed(final KeyEvent event) {
            if (super.keyPressed(event)) {
                return true;
            }
            if (event.isSelection() && getSelected() != 0) {
                ((Entry) getSelected()).select();
                return false;
            }
            return false;
        }

        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/PresetFlatWorldScreen$PresetsList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final FlatLevelGeneratorPreset preset;
            private final Component name;
            final /* synthetic */ PresetsList this$1;

            public Entry(final PresetsList this$1, final Holder<FlatLevelGeneratorPreset> preset) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.preset = preset.value();
                this.name = (Component) preset.unwrapKey().map(key -> {
                    return Component.translatable(key.identifier().toLanguageKey("flat_world_preset"));
                }).orElse(PresetFlatWorldScreen.UNKNOWN_PRESET);
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                blitSlot(graphics, getContentX(), getContentY(), this.preset.displayItem().value());
                graphics.text(this.this$1.this$0.font, this.name, getContentX() + 18 + 5, getContentY() + 6, -1);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    select();
                    return true;
                }
                return false;
            }

            private void select() {
                this.this$1.setSelected(this);
                this.this$1.this$0.settings = this.preset.settings();
                this.this$1.this$0.export.setValue(PresetFlatWorldScreen.save(this.this$1.this$0.settings));
                this.this$1.this$0.export.moveCursorToStart(false);
            }

            private void blitSlot(final GuiGraphicsExtractor graphics, final int x, final int y, final Item item) {
                blitSlotBg(graphics, x + 1, y + 1);
                graphics.fakeItem(new ItemStack(item), x + 2, y + 2);
            }

            private void blitSlotBg(final GuiGraphicsExtractor graphics, final int x, final int y) {
                graphics.blitSprite(GuiPipeline.TEXTURED, PresetFlatWorldScreen.SLOT_SPRITE, x, y, 18, 18);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", this.name);
            }
        }
    }
}
