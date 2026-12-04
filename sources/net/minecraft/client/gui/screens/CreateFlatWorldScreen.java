package net.minecraft.client.gui.screens;

import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.flat.FlatLayerInfo;
import net.minecraft.world.level.levelgen.flat.FlatLevelGeneratorSettings;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateFlatWorldScreen.class */
public class CreateFlatWorldScreen extends Screen {
    private static final Component TITLE = Component.translatable("createWorld.customize.flat.title");
    private static final Identifier SLOT_SPRITE = Identifier.withDefaultNamespace("container/slot");
    private static final int SLOT_BG_SIZE = 18;
    private static final int SLOT_STAT_HEIGHT = 20;
    private static final int SLOT_BG_X = 1;
    private static final int SLOT_BG_Y = 1;
    private static final int SLOT_FG_X = 2;
    private static final int SLOT_FG_Y = 2;
    private final HeaderAndFooterLayout layout;
    protected final CreateWorldScreen parent;
    private final Consumer<FlatLevelGeneratorSettings> applySettings;
    private FlatLevelGeneratorSettings generator;
    private DetailsList list;
    private Button deleteLayerButton;

    public CreateFlatWorldScreen(final CreateWorldScreen parent, final Consumer<FlatLevelGeneratorSettings> applySettings, final FlatLevelGeneratorSettings generator) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this, 33, 64);
        this.parent = parent;
        this.applySettings = applySettings;
        this.generator = generator;
    }

    public FlatLevelGeneratorSettings settings() {
        return this.generator;
    }

    public void setConfig(final FlatLevelGeneratorSettings generator) {
        this.generator = generator;
        if (this.list != null) {
            this.list.resetRows();
            updateButtonValidity();
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(this.title, this.font);
        this.list = (DetailsList) this.layout.addToContents(new DetailsList(this));
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.vertical().spacing(4));
        footer.defaultCellSetting().alignVerticallyMiddle();
        LinearLayout topFooterButtons = (LinearLayout) footer.addChild(LinearLayout.horizontal().spacing(8));
        LinearLayout bottomFooterButtons = (LinearLayout) footer.addChild(LinearLayout.horizontal().spacing(8));
        this.deleteLayerButton = (Button) topFooterButtons.addChild(Button.builder(Component.translatable("createWorld.customize.flat.removeLayer"), button -> {
            if (this.list != null) {
                E selected = this.list.getSelected();
                if (selected instanceof DetailsList.LayerEntry) {
                    DetailsList.LayerEntry selectedLayerEntry = (DetailsList.LayerEntry) selected;
                    this.list.deleteLayer(selectedLayerEntry);
                }
            }
        }).build());
        topFooterButtons.addChild(Button.builder(Component.translatable("createWorld.customize.presets"), button2 -> {
            this.minecraft.gui.setScreen(new PresetFlatWorldScreen(this));
            this.generator.updateLayers();
            updateButtonValidity();
        }).build());
        bottomFooterButtons.addChild(Button.builder(CommonComponents.GUI_DONE, button3 -> {
            this.applySettings.accept(this.generator);
            onClose();
            this.generator.updateLayers();
        }).build());
        bottomFooterButtons.addChild(Button.builder(CommonComponents.GUI_CANCEL, button4 -> {
            onClose();
            this.generator.updateLayers();
        }).build());
        this.generator.updateLayers();
        updateButtonValidity();
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.list != null) {
            this.list.updateSize(this.width, this.layout);
        }
        this.layout.arrangeElements();
    }

    private void updateButtonValidity() {
        if (this.deleteLayerButton != null) {
            this.deleteLayerButton.active = hasValidSelection();
        }
    }

    private boolean hasValidSelection() {
        return this.list != null && (this.list.getSelected() instanceof DetailsList.LayerEntry);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateFlatWorldScreen$DetailsList.class */
    public class DetailsList extends ObjectSelectionList<Entry> {
        private static final Component LAYER_MATERIAL_TITLE = Component.translatable("createWorld.customize.flat.tile").withStyle(ChatFormatting.UNDERLINE);
        private static final Component HEIGHT_TITLE = Component.translatable("createWorld.customize.flat.height").withStyle(ChatFormatting.UNDERLINE);
        final /* synthetic */ CreateFlatWorldScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public DetailsList(final CreateFlatWorldScreen this$0) {
            super(this$0.minecraft, this$0.width, this$0.height - 103, 43, 24);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            populateList();
        }

        private void populateList() {
            HeaderEntry headerEntry = new HeaderEntry(this.this$0.font);
            Objects.requireNonNull(this.this$0.font);
            addEntry(headerEntry, (int) (9.0d * 1.5d));
            List<FlatLayerInfo> layersInfo = this.this$0.generator.getLayersInfo().reversed();
            for (int i = 0; i < layersInfo.size(); i++) {
                addEntry(new LayerEntry(this, layersInfo.get(i), i));
            }
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((DetailsList) selected);
            this.this$0.updateButtonValidity();
        }

        public void resetRows() {
            int index = children().indexOf(getSelected());
            clearEntries();
            populateList();
            List<E> children = children();
            if (index >= 0 && index < children.size()) {
                setSelected((Entry) children.get(index));
            }
        }

        private void deleteLayer(final LayerEntry selectedLayerEntry) {
            List<FlatLayerInfo> layersInfo = this.this$0.generator.getLayersInfo();
            int deletedLayerIndex = children().indexOf(selectedLayerEntry);
            removeEntry(selectedLayerEntry);
            layersInfo.remove(selectedLayerEntry.layerInfo);
            setSelected(layersInfo.isEmpty() ? null : (Entry) children().get(Math.min(deletedLayerIndex, layersInfo.size())));
            this.this$0.generator.updateLayers();
            resetRows();
            this.this$0.updateButtonValidity();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateFlatWorldScreen$DetailsList$Entry.class */
        public static abstract class Entry extends ObjectSelectionList.Entry<Entry> {
            private Entry() {
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateFlatWorldScreen$DetailsList$LayerEntry.class */
        public class LayerEntry extends Entry {
            private final FlatLayerInfo layerInfo;
            private final int index;
            final /* synthetic */ DetailsList this$1;

            public LayerEntry(final DetailsList this$1, final FlatLayerInfo layerInfo, final int index) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.layerInfo = layerInfo;
                this.index = index;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                Component height;
                BlockState blockState = this.layerInfo.getBlockState();
                ItemStack itemStack = getDisplayItem(blockState);
                blitSlot(graphics, getContentX(), getContentY(), itemStack);
                int contentYMiddle = getContentYMiddle();
                Objects.requireNonNull(this.this$1.this$0.font);
                int y = contentYMiddle - (9 / 2);
                graphics.text(this.this$1.this$0.font, itemStack.getHoverName(), getContentX() + 18 + 5, y, -1);
                if (this.index == 0) {
                    height = Component.translatable("createWorld.customize.flat.layer.top", Integer.valueOf(this.layerInfo.getHeight()));
                } else if (this.index == this.this$1.this$0.generator.getLayersInfo().size() - 1) {
                    height = Component.translatable("createWorld.customize.flat.layer.bottom", Integer.valueOf(this.layerInfo.getHeight()));
                } else {
                    height = Component.translatable("createWorld.customize.flat.layer", Integer.valueOf(this.layerInfo.getHeight()));
                }
                graphics.text(this.this$1.this$0.font, height, getContentRight() - this.this$1.this$0.font.width(height), y, -1);
            }

            private ItemStack getDisplayItem(final BlockState blockState) {
                Item item = blockState.getBlock().asItem();
                if (item == Items.AIR) {
                    if (blockState.is((BlockState) Blocks.WATER)) {
                        item = Items.WATER_BUCKET;
                    } else if (blockState.is((BlockState) Blocks.LAVA)) {
                        item = Items.LAVA_BUCKET;
                    }
                }
                return new ItemStack(item);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                ItemStack itemStack = getDisplayItem(this.layerInfo.getBlockState());
                if (!itemStack.isEmpty()) {
                    return CommonComponents.joinForNarration(Component.translatable("narrator.select", itemStack.getHoverName()), DetailsList.HEIGHT_TITLE, Component.literal(String.valueOf(this.layerInfo.getHeight())));
                }
                return CommonComponents.EMPTY;
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    this.this$1.setSelected((Entry) this);
                    return true;
                }
                return false;
            }

            private void blitSlot(final GuiGraphicsExtractor graphics, final int x, final int y, final ItemStack itemStack) {
                blitSlotBg(graphics, x + 1, y + 1);
                if (!itemStack.isEmpty()) {
                    graphics.fakeItem(itemStack, x + 2, y + 2);
                }
            }

            private void blitSlotBg(final GuiGraphicsExtractor graphics, final int x, final int y) {
                graphics.blitSprite(GuiPipeline.TEXTURED, CreateFlatWorldScreen.SLOT_SPRITE, x, y, 18, 18);
            }
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateFlatWorldScreen$DetailsList$HeaderEntry.class */
        public static class HeaderEntry extends Entry {
            private final Font font;

            public HeaderEntry(final Font font) {
                this.font = font;
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                graphics.text(this.font, DetailsList.LAYER_MATERIAL_TITLE, getContentX(), getContentY(), -1);
                graphics.text(this.font, DetailsList.HEIGHT_TITLE, getContentRight() - this.font.width(DetailsList.HEIGHT_TITLE), getContentY(), -1);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return CommonComponents.joinForNarration(DetailsList.LAYER_MATERIAL_TITLE, DetailsList.HEIGHT_TITLE);
            }
        }
    }
}
