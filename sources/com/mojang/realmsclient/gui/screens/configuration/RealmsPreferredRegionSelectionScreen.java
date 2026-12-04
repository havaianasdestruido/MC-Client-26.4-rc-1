package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.dto.RealmsRegion;
import com.mojang.realmsclient.dto.RegionSelectionPreference;
import com.mojang.realmsclient.dto.ServiceQuality;
import com.mojang.realmsclient.gui.screens.configuration.RealmsSettingsTab;
import java.util.Map;
import java.util.Objects;
import java.util.function.BiConsumer;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPreferredRegionSelectionScreen.class */
public class RealmsPreferredRegionSelectionScreen extends Screen {
    private static final Component REGION_SELECTION_LABEL = Component.translatable("mco.configure.world.region_preference.title");
    private static final int SPACING = 8;
    private final HeaderAndFooterLayout layout;
    private final Screen parent;
    private final BiConsumer<RegionSelectionPreference, RealmsRegion> applySettings;
    private final Map<RealmsRegion, ServiceQuality> regionServiceQuality;
    private RegionSelectionList list;
    private RealmsSettingsTab.RegionSelection selection;
    private Button doneButton;

    public RealmsPreferredRegionSelectionScreen(final Screen parent, final BiConsumer<RegionSelectionPreference, RealmsRegion> applySettings, final Map<RealmsRegion, ServiceQuality> regionServiceQuality, final RealmsSettingsTab.RegionSelection currentSelection) {
        super(REGION_SELECTION_LABEL);
        this.layout = new HeaderAndFooterLayout(this);
        this.parent = parent;
        this.applySettings = applySettings;
        this.regionServiceQuality = regionServiceQuality;
        this.selection = currentSelection;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(8));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(getTitle(), this.font));
        this.list = (RegionSelectionList) this.layout.addToContents(new RegionSelectionList(this));
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        this.doneButton = (Button) footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            onDone();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).build());
        this.list.setSelected((RegionSelectionList.Entry) this.list.children().stream().filter(e -> {
            return Objects.equals(e.regionSelection, this.selection);
        }).findFirst().orElse(null));
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
        if (this.list != null) {
            this.list.updateSize(this.width, this.layout);
        }
    }

    private void onDone() {
        this.applySettings.accept(this.selection.preference(), this.selection.region());
        onClose();
    }

    private void updateButtonValidity() {
        if (this.doneButton != null && this.list != null) {
            this.doneButton.active = this.list.getSelected() != 0;
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPreferredRegionSelectionScreen$RegionSelectionList.class */
    public class RegionSelectionList extends ObjectSelectionList<Entry> {
        final /* synthetic */ RealmsPreferredRegionSelectionScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private RegionSelectionList(final RealmsPreferredRegionSelectionScreen this$0) {
            super(this$0.minecraft, this$0.width, this$0.height - 77, 40, 16);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            addEntry(new Entry(this, RegionSelectionPreference.AUTOMATIC_PLAYER, null));
            addEntry(new Entry(this, RegionSelectionPreference.AUTOMATIC_OWNER, null));
            this$0.regionServiceQuality.keySet().stream().map(region -> {
                return new Entry(this, RegionSelectionPreference.MANUAL, region);
            }).forEach(x$0 -> {
                this.addEntry(x$0);
            });
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList
        public void setSelected(final Entry selected) {
            super.setSelected((RegionSelectionList) selected);
            if (selected != null) {
                this.this$0.selection = selected.regionSelection;
            }
            this.this$0.updateButtonValidity();
        }

        /* JADX INFO: Access modifiers changed from: private */
        /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsPreferredRegionSelectionScreen$RegionSelectionList$Entry.class */
        public class Entry extends ObjectSelectionList.Entry<Entry> {
            private final RealmsSettingsTab.RegionSelection regionSelection;
            private final Component name;
            final /* synthetic */ RegionSelectionList this$1;

            public Entry(final RegionSelectionList this$1, final RegionSelectionPreference preference, final RealmsRegion region) {
                this(this$1, new RealmsSettingsTab.RegionSelection(preference, region));
            }

            public Entry(final RegionSelectionList this$1, final RealmsSettingsTab.RegionSelection regionSelection) {
                Objects.requireNonNull(this$1);
                this.this$1 = this$1;
                this.regionSelection = regionSelection;
                if (regionSelection.preference() == RegionSelectionPreference.MANUAL) {
                    if (regionSelection.region() != null) {
                        this.name = Component.translatable(regionSelection.region().translationKey);
                        return;
                    } else {
                        this.name = Component.empty();
                        return;
                    }
                }
                this.name = Component.translatable(regionSelection.preference().translationKey);
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
            public Component getNarration() {
                return Component.translatable("narrator.select", this.name);
            }

            @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
            public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
                graphics.text(this.this$1.this$0.font, this.name, getContentX() + 5, getContentY() + 2, -1);
                if (this.regionSelection.region() != null && this.this$1.this$0.regionServiceQuality.containsKey(this.regionSelection.region())) {
                    ServiceQuality serviceQuality = this.this$1.this$0.regionServiceQuality.getOrDefault(this.regionSelection.region(), ServiceQuality.UNKNOWN);
                    graphics.blitSprite(GuiPipeline.TEXTURED, serviceQuality.getIcon(), getContentRight() - 18, getContentY() + 2, 10, 8);
                }
            }

            @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry, net.minecraft.client.gui.components.events.GuiEventListener
            public boolean mouseClicked(final MouseButtonEvent event, final boolean doubleClick) {
                if (event.isLeftMouse()) {
                    this.this$1.setSelected(this);
                    if (doubleClick) {
                        this.this$1.playDownSound(this.this$1.minecraft.getSoundManager());
                        this.this$1.this$0.onDone();
                        return true;
                    }
                    return true;
                }
                return false;
            }

            @Override // net.minecraft.client.gui.components.events.GuiEventListener
            public boolean keyPressed(final KeyEvent event) {
                if (event.isSelection()) {
                    this.this$1.playDownSound(this.this$1.minecraft.getSoundManager());
                    this.this$1.this$0.onDone();
                    return true;
                }
                return super.keyPressed(event);
            }
        }
    }
}
