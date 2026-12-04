package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsSelectFileToUploadScreen.class */
public class RealmsSelectFileToUploadScreen extends RealmsScreen {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Component TITLE = Component.translatable("mco.upload.select.world.title");
    private static final Component UNABLE_TO_LOAD_WORLD = Component.translatable("selectWorld.unable_to_load");
    private final RealmCreationTask realmCreationTask;
    private final RealmsResetWorldScreen lastScreen;
    private final long realmId;
    private final int slotId;
    private final HeaderAndFooterLayout layout;
    protected EditBox searchBox;
    private WorldSelectionList list;
    private Button uploadButton;

    public RealmsSelectFileToUploadScreen(final RealmCreationTask realmCreationTask, final long realmId, final int slotId, final RealmsResetWorldScreen lastScreen) {
        super(TITLE);
        Objects.requireNonNull(Minecraft.getInstance().font);
        this.layout = new HeaderAndFooterLayout(this, 8 + 9 + 8 + 20 + 4, 33);
        this.realmCreationTask = realmCreationTask;
        this.lastScreen = lastScreen;
        this.realmId = realmId;
        this.slotId = slotId;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical().spacing(4));
        header.defaultCellSetting().alignHorizontallyCenter();
        header.addChild(new StringWidget(this.title, this.font));
        this.searchBox = (EditBox) header.addChild(new EditBox(this.font, (this.width / 2) - 100, 22, 200, 20, this.searchBox, Component.translatable("selectWorld.search")));
        this.searchBox.setResponder(value -> {
            if (this.list != null) {
                this.list.updateFilter(value);
            }
        });
        try {
            this.list = (WorldSelectionList) this.layout.addToContents(new WorldSelectionList.Builder(this.minecraft, this).width(this.width).height(this.layout.getContentHeight()).filter(this.searchBox.getValue()).oldList(this.list).uploadWorld().onEntrySelect(this::updateButtonState).onEntryInteract(this::upload).build());
            LinearLayout footer = (LinearLayout) this.layout.addToFooter(LinearLayout.horizontal().spacing(8));
            footer.defaultCellSetting().alignHorizontallyCenter();
            this.uploadButton = (Button) footer.addChild(Button.builder(Component.translatable("mco.upload.button.name"), button -> {
                this.list.getSelectedOpt().ifPresent(this::upload);
            }).build());
            footer.addChild(Button.builder(CommonComponents.GUI_BACK, button2 -> {
                onClose();
            }).build());
            updateButtonState(null);
            this.layout.visitWidgets(x$0 -> {
                this.addRenderableWidget(x$0);
            });
            repositionElements();
        } catch (Exception e) {
            LOGGER.error("Couldn't load level list", e);
            this.minecraft.gui.setScreen(new RealmsGenericErrorScreen(UNABLE_TO_LOAD_WORLD, Component.nullToEmpty(e.getMessage()), this.lastScreen));
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.list != null) {
            this.list.updateSize(this.width, this.layout);
        }
        this.layout.arrangeElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        setInitialFocus(this.searchBox);
    }

    private void updateButtonState(final LevelSummary ignored) {
        if (this.list != null && this.uploadButton != null) {
            this.uploadButton.active = this.list.getSelected() != 0;
        }
    }

    private void upload(final WorldSelectionList.WorldListEntry worldListEntry) {
        this.minecraft.gui.setScreen(new RealmsUploadScreen(this.realmCreationTask, this.realmId, this.slotId, this.lastScreen, worldListEntry.getLevelSummary()));
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void added() {
        if (this.list != null) {
            this.list.children().forEach((v0) -> {
                v0.reopen();
            });
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void removed() {
        if (this.list != null) {
            this.list.children().forEach((v0) -> {
                v0.close();
            });
        }
    }
}
