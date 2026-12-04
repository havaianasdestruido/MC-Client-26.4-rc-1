package net.minecraft.client.gui.screens.worldselection;

import com.google.common.collect.Lists;
import it.unimi.dsi.fastutil.objects.Object2BooleanLinkedOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2BooleanMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.Layout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SwitchGrid;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackRepository;
import net.minecraft.server.packs.repository.PackSource;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/worldselection/ExperimentsScreen.class */
public class ExperimentsScreen extends Screen {
    private static final Component TITLE = Component.translatable("selectWorld.experiments");
    private static final Component INFO = Component.translatable("selectWorld.experiments.info").withStyle(ChatFormatting.RED);
    private static final int MAIN_CONTENT_WIDTH = 310;
    private static final int SCROLL_AREA_MIN_HEIGHT = 130;
    private final HeaderAndFooterLayout layout;
    private final Screen parent;
    private final PackRepository packRepository;
    private final Consumer<PackRepository> output;
    private final Object2BooleanMap<Pack> packs;
    private ScrollableLayout scrollArea;

    public ExperimentsScreen(final Screen parent, final PackRepository packRepository, final Consumer<PackRepository> output) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.packs = new Object2BooleanLinkedOpenHashMap();
        this.parent = parent;
        this.packRepository = packRepository;
        this.output = output;
        for (Pack pack : packRepository.getAvailablePacks()) {
            if (pack.getPackSource() == PackSource.FEATURE) {
                this.packs.put(pack, packRepository.getSelectedPacks().contains(pack));
            }
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        LinearLayout content = (LinearLayout) this.layout.addToContents(LinearLayout.vertical());
        content.addChild((LinearLayout) new MultiLineTextWidget(INFO, this.font).setMaxWidth(310), s -> {
            s.paddingBottom(15);
        });
        SwitchGrid.Builder switchGridBuilder = SwitchGrid.builder(299).withInfoUnderneath(2, true).withRowSpacing(4);
        this.packs.forEach(pack, selected -> {
            switchGridBuilder.addSwitch(getHumanReadableTitle(pack), () -> {
                return this.packs.getBoolean(pack);
            }, newSelected -> {
                this.packs.put(pack, newSelected.booleanValue());
            }).withInfo(pack.getDescription());
        });
        Layout switchGridLayout = switchGridBuilder.build().layout();
        this.scrollArea = new ScrollableLayout(this.minecraft, switchGridLayout, SCROLL_AREA_MIN_HEIGHT);
        this.scrollArea.setMinWidth(310);
        content.addChild(this.scrollArea);
        LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
        footer.addChild(Button.builder(CommonComponents.GUI_DONE, button -> {
            onDone();
        }).build());
        footer.addChild(Button.builder(CommonComponents.GUI_CANCEL, button2 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    private static Component getHumanReadableTitle(final Pack pack) {
        String translationKey = "dataPack." + pack.getId() + ".name";
        return Language.getInstance().has(translationKey) ? Component.translatable(translationKey) : pack.getTitle();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.scrollArea.setMaxHeight(SCROLL_AREA_MIN_HEIGHT);
        this.layout.arrangeElements();
        int availableExtraHeight = (this.height - this.layout.getFooterHeight()) - this.scrollArea.getRectangle().bottom();
        this.scrollArea.setMaxHeight(this.scrollArea.getHeight() + availableExtraHeight);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), INFO);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.parent);
    }

    private void onDone() {
        List<Pack> selectedPacks = new ArrayList<>(this.packRepository.getSelectedPacks());
        List<Pack> selectedFeatures = new ArrayList<>();
        this.packs.forEach(pack, selected -> {
            selectedPacks.remove(pack);
            if (selected) {
                selectedFeatures.add(pack);
            }
        });
        selectedPacks.addAll(Lists.reverse(selectedFeatures));
        this.packRepository.setSelected(selectedPacks.stream().map((v0) -> {
            return v0.getId();
        }).toList());
        this.output.accept(this.packRepository);
    }
}
