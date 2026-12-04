package net.minecraft.client.gui.screens;

import com.ibm.icu.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Consumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.WorldCreationContext;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateBuffetWorldScreen.class */
public class CreateBuffetWorldScreen extends Screen {
    private static final Component SEARCH_HINT = Component.translatable("createWorld.customize.buffet.search").withStyle(EditBox.SEARCH_HINT_STYLE);
    private static final int SPACING = 3;
    private static final int SEARCH_BOX_HEIGHT = 15;
    private final HeaderAndFooterLayout layout;
    private final Screen parent;
    private final Consumer<Holder<Biome>> applySettings;
    private final Registry<Biome> biomes;
    private BiomeList list;
    private Holder<Biome> biome;
    private Button doneButton;

    public CreateBuffetWorldScreen(final Screen parent, final WorldCreationContext settings, final Consumer<Holder<Biome>> applySettings) {
        super(Component.translatable("createWorld.customize.buffet.title"));
        this.parent = parent;
        this.applySettings = applySettings;
        Objects.requireNonNull(this.font);
        this.layout = new HeaderAndFooterLayout(this, 13 + 9 + 3 + 15, 33);
        this.biomes = settings.worldgenLoadContext().lookupOrThrow((ResourceKey) Registries.BIOME);
        Holder<Biome> defaultBiome = (Holder) this.biomes.get(Biomes.PLAINS).or(() -> {
            return this.biomes.listElements().findAny();
        }).orElseThrow();
        this.biome = settings.selectedDimensions().overworld().getBiomeSource().possibleBiomes().stream().findFirst().orElse(defaultBiome);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(3));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(getTitle(), this.font));
        EditBox search = (EditBox) header.addChild(new EditBox(this.font, 200, 15, SEARCH_HINT));
        BiomeList biomeList = new BiomeList(this);
        search.setHint(SEARCH_HINT);
        Objects.requireNonNull(biomeList);
        search.setResponder(this::filterEntries);
        this.list = (BiomeList) this.layout.addToContents(biomeList);
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        this.doneButton = (Button) footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            this.applySettings.accept(this.biome);
            onClose();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).build());
        this.list.setSelected((BiomeList.Entry) this.list.children().stream().filter(e -> {
            return Objects.equals(e.biome, this.biome);
        }).findFirst().orElse(null));
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        this.list.updateSize(this.width, this.layout);
    }

    private void updateButtonValidity() {
        this.doneButton.active = this.list.getSelected() != 0;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateBuffetWorldScreen$BiomeList.class */
    public class BiomeList extends ObjectSelectionList<Entry> {
        final /* synthetic */ CreateBuffetWorldScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private BiomeList(final CreateBuffetWorldScreen this$0) {
            super(this$0.minecraft, this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 15);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            filterEntries(LocalTime.ROOT_LOCALE);
        }

        private void filterEntries(final String filter) {
            Collator localeCollator = Collator.getInstance(Locale.getDefault());
            String lowercaseFilter = filter.toLowerCase(Locale.ROOT);
            List<Entry> list = this.this$0.biomes.listElements().map(x$0 -> {
                return new Entry(this, x$0);
            }).sorted(Comparator.comparing(e -> {
                return e.name.getString();
            }, localeCollator)).filter(entry -> {
                return filter.isEmpty() || entry.name.getString().toLowerCase(Locale.ROOT).contains(lowercaseFilter);
            }).toList();
            replaceEntries(list);
            refreshScrollAmount();
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((BiomeList) selected);
            if (selected != null) {
                this.this$0.biome = selected.biome;
            }
            this.this$0.updateButtonValidity();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:net/minecraft/client/gui/screens/CreateBuffetWorldScreen$BiomeList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final Holder.Reference<Biome> biome;
            private final Component name;
            final /* synthetic */ BiomeList this$1;

            public Entry(final BiomeList this$1, final Holder.Reference<Biome> biome) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.biome = biome;
                Identifier id = biome.key().identifier();
                String translationKey = id.toLanguageKey("biome");
                if (Language.getInstance().has(translationKey)) {
                    this.name = Component.translatable(translationKey);
                } else {
                    this.name = Component.literal(id.toString());
                }
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", this.name);
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                graphics.text(this.this$1.this$0.font, this.name, getContentX() + 5, getContentY() + 2, -1);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    this.this$1.setSelected(this);
                    return true;
                }
                return false;
            }
        }
    }
}
