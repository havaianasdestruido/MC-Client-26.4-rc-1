package com.mojang.realmsclient.gui.screens;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.client.worldupload.RealmsCreateWorldFlow;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.WorldTemplate;
import com.mojang.realmsclient.dto.WorldTemplatePaginatedList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.util.task.LongRunningTask;
import com.mojang.realmsclient.util.task.RealmCreationTask;
import com.mojang.realmsclient.util.task.ResettingTemplateWorldTask;
import com.mojang.realmsclient.util.task.SwitchSlotTask;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.layouts.SpacerElement;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.CommonColors;
import org.slf4j.Logger;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsResetWorldScreen.class */
public class RealmsResetWorldScreen extends RealmsScreen {
    private final Screen lastScreen;
    private final RealmsServer serverData;
    private final Component subtitle;
    private final Component resetTaskTitle;
    private WorldTemplatePaginatedList templates;
    private WorldTemplatePaginatedList adventuremaps;
    private WorldTemplatePaginatedList experiences;
    private WorldTemplatePaginatedList inspirations;
    public final int slot;
    private final RealmCreationTask realmCreationTask;
    private final Runnable resetWorldRunnable;
    private final HeaderAndFooterLayout layout;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Component CREATE_REALM_TITLE = Component.translatable("mco.selectServer.create");
    private static final Component CREATE_REALM_SUBTITLE = Component.translatable("mco.selectServer.create.subtitle").withColor(CommonColors.LIGHT_GRAY);
    private static final Component CREATE_WORLD_TITLE = Component.translatable("mco.configure.world.switch.slot");
    private static final Component CREATE_WORLD_SUBTITLE = Component.translatable("mco.configure.world.switch.slot.subtitle").withColor(CommonColors.LIGHT_GRAY);
    private static final Component GENERATE_NEW_WORLD = Component.translatable("mco.reset.world.generate");
    private static final Component RESET_WORLD_TITLE = Component.translatable("mco.reset.world.title");
    private static final Component RESET_WORLD_SUBTITLE = Component.translatable("mco.reset.world.warning").withColor(CommonColors.RED);
    public static final Component CREATE_WORLD_RESET_TASK_TITLE = Component.translatable("mco.create.world.reset.title");
    private static final Component RESET_WORLD_RESET_TASK_TITLE = Component.translatable("mco.reset.world.resetting.screen.title");
    private static final Component WORLD_TEMPLATES_TITLE = Component.translatable("mco.reset.world.template");
    private static final Component ADVENTURES_TITLE = Component.translatable("mco.reset.world.adventure");
    private static final Component EXPERIENCES_TITLE = Component.translatable("mco.reset.world.experience");
    private static final Component INSPIRATION_TITLE = Component.translatable("mco.reset.world.inspiration");
    private static final Identifier UPLOAD_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/upload.png");
    private static final Identifier ADVENTURE_MAP_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/adventure.png");
    private static final Identifier SURVIVAL_SPAWN_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/survival_spawn.png");
    private static final Identifier NEW_WORLD_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/new_world.png");
    private static final Identifier EXPERIENCE_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/experience.png");
    private static final Identifier INSPIRATION_LOCATION = Identifier.withDefaultNamespace("textures/gui/realms/inspiration.png");

    private RealmsResetWorldScreen(final Screen lastScreen, final RealmsServer serverData, final int slot, final Component title, final Component subtitle, final Component resetTaskTitle, final Runnable resetWorldRunnable) {
        this(lastScreen, serverData, slot, title, subtitle, resetTaskTitle, null, resetWorldRunnable);
    }

    public RealmsResetWorldScreen(final Screen lastScreen, final RealmsServer serverData, final int slot, final Component title, final Component subtitle, final Component resetTaskTitle, final RealmCreationTask realmCreationTask, final Runnable resetWorldRunnable) {
        super(title);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.serverData = serverData;
        this.slot = slot;
        this.subtitle = subtitle;
        this.resetTaskTitle = resetTaskTitle;
        this.realmCreationTask = realmCreationTask;
        this.resetWorldRunnable = resetWorldRunnable;
    }

    public static RealmsResetWorldScreen forNewRealm(final Screen lastScreen, final RealmsServer serverData, final RealmCreationTask realmCreationTask, final Runnable resetWorldRunnable) {
        return new RealmsResetWorldScreen(lastScreen, serverData, serverData.activeSlot, CREATE_REALM_TITLE, CREATE_REALM_SUBTITLE, CREATE_WORLD_RESET_TASK_TITLE, realmCreationTask, resetWorldRunnable);
    }

    public static RealmsResetWorldScreen forEmptySlot(final Screen lastScreen, final int slot, final RealmsServer serverData, final Runnable resetWorldRunnable) {
        return new RealmsResetWorldScreen(lastScreen, serverData, slot, CREATE_WORLD_TITLE, CREATE_WORLD_SUBTITLE, CREATE_WORLD_RESET_TASK_TITLE, resetWorldRunnable);
    }

    public static RealmsResetWorldScreen forResetSlot(final Screen lastScreen, final RealmsServer serverData, final Runnable resetWorldRunnable) {
        return new RealmsResetWorldScreen(lastScreen, serverData, serverData.activeSlot, RESET_WORLD_TITLE, RESET_WORLD_SUBTITLE, RESET_WORLD_RESET_TASK_TITLE, resetWorldRunnable);
    }

    /* JADX WARN: Type inference failed for: r0v11, types: [com.mojang.realmsclient.gui.screens.RealmsResetWorldScreen$1] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout header = (LinearLayout) this.layout.addToHeader(LinearLayout.vertical());
        LayoutSettings defaultCellSetting = header.defaultCellSetting();
        Objects.requireNonNull(this.font);
        defaultCellSetting.padding(9 / 3);
        header.addChild((LinearLayout) new StringWidget(this.title, this.font), (v0) -> {
            v0.alignHorizontallyCenter();
        });
        header.addChild((LinearLayout) new StringWidget(this.subtitle, this.font), (v0) -> {
            v0.alignHorizontallyCenter();
        });
        new Thread(this, "Realms-reset-world-fetcher") { // from class: com.mojang.realmsclient.gui.screens.RealmsResetWorldScreen.1
            final /* synthetic */ RealmsResetWorldScreen this$0;

            {
                Objects.requireNonNull(this);
                this.this$0 = this;
            }

            @Override // java.lang.Thread, java.lang.Runnable
            public void run() {
                RealmsClient client = RealmsClient.getOrCreate();
                try {
                    WorldTemplatePaginatedList templates = client.fetchWorldTemplates(1, 10, RealmsServer.WorldType.NORMAL);
                    WorldTemplatePaginatedList adventuremaps = client.fetchWorldTemplates(1, 10, RealmsServer.WorldType.ADVENTUREMAP);
                    WorldTemplatePaginatedList experiences = client.fetchWorldTemplates(1, 10, RealmsServer.WorldType.EXPERIENCE);
                    WorldTemplatePaginatedList inspirations = client.fetchWorldTemplates(1, 10, RealmsServer.WorldType.INSPIRATION);
                    this.this$0.minecraft.execute(() -> {
                        this.this$0.templates = templates;
                        this.this$0.adventuremaps = adventuremaps;
                        this.this$0.experiences = experiences;
                        this.this$0.inspirations = inspirations;
                    });
                } catch (RealmsServiceException e) {
                    RealmsResetWorldScreen.LOGGER.error("Couldn't fetch templates in reset world", e);
                }
            }
        }.start();
        GridLayout grid = (GridLayout) this.layout.addToContents(new GridLayout());
        GridLayout.RowHelper helper = grid.createRowHelper(3);
        helper.defaultCellSetting().paddingHorizontal(16);
        helper.addChild(new FrameButton(this, this.minecraft.font, GENERATE_NEW_WORLD, NEW_WORLD_LOCATION, button -> {
            RealmsCreateWorldFlow.createWorld(this.minecraft, this.lastScreen, this, this.slot, this.serverData, this.realmCreationTask);
        }));
        helper.addChild(new FrameButton(this, this.minecraft.font, RealmsSelectFileToUploadScreen.TITLE, UPLOAD_LOCATION, button2 -> {
            this.minecraft.gui.setScreen(new RealmsSelectFileToUploadScreen(this.realmCreationTask, this.serverData.id, this.slot, this));
        }));
        helper.addChild(new FrameButton(this, this.minecraft.font, WORLD_TEMPLATES_TITLE, SURVIVAL_SPAWN_LOCATION, button3 -> {
            this.minecraft.gui.setScreen(new RealmsSelectWorldTemplateScreen(WORLD_TEMPLATES_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.NORMAL, this.templates));
        }));
        helper.addChild((GridLayout.RowHelper) SpacerElement.height(16), 3);
        helper.addChild(new FrameButton(this, this.minecraft.font, ADVENTURES_TITLE, ADVENTURE_MAP_LOCATION, button4 -> {
            this.minecraft.gui.setScreen(new RealmsSelectWorldTemplateScreen(ADVENTURES_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.ADVENTUREMAP, this.adventuremaps));
        }));
        helper.addChild(new FrameButton(this, this.minecraft.font, EXPERIENCES_TITLE, EXPERIENCE_LOCATION, button5 -> {
            this.minecraft.gui.setScreen(new RealmsSelectWorldTemplateScreen(EXPERIENCES_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.EXPERIENCE, this.experiences));
        }));
        helper.addChild(new FrameButton(this, this.minecraft.font, INSPIRATION_TITLE, INSPIRATION_LOCATION, button6 -> {
            this.minecraft.gui.setScreen(new RealmsSelectWorldTemplateScreen(INSPIRATION_TITLE, this::templateSelectionCallback, RealmsServer.WorldType.INSPIRATION, this.inspirations));
        }));
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button7 -> {
            onClose();
        }).build());
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(getTitle(), this.subtitle);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    private void templateSelectionCallback(final WorldTemplate template) {
        this.minecraft.gui.setScreen(this);
        if (template != null) {
            runResetTasks(new ResettingTemplateWorldTask(template, this.serverData.id, this.resetTaskTitle, this.resetWorldRunnable));
        }
        RealmsMainScreen.refreshServerList();
    }

    private void runResetTasks(final LongRunningTask resetTask) {
        List<LongRunningTask> tasks = new ArrayList<>();
        if (this.realmCreationTask != null) {
            tasks.add(this.realmCreationTask);
        }
        if (this.slot != this.serverData.activeSlot) {
            tasks.add(new SwitchSlotTask(this.serverData.id, this.slot, () -> {
            }));
        }
        tasks.add(resetTask);
        this.minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(this.lastScreen, (LongRunningTask[]) tasks.toArray(new LongRunningTask[0])));
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsResetWorldScreen$FrameButton.class */
    private class FrameButton extends Button {
        private static final Identifier SLOT_FRAME_SPRITE = Identifier.withDefaultNamespace("widget/slot_frame");
        private static final int FRAME_SIZE = 60;
        private static final int FRAME_WIDTH = 2;
        private static final int IMAGE_SIZE = 56;
        private final Identifier image;
        final /* synthetic */ RealmsResetWorldScreen this$0;

        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        private FrameButton(final RealmsResetWorldScreen this$0, final Font font, final Component text, final Identifier image, final Button.OnPress onPress) {
            super(0, 0, 60, 60 + 9, text, onPress, DEFAULT_NARRATION);
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            Objects.requireNonNull(font);
            this.image = image;
        }

        @Override // net.minecraft.client.gui.components.AbstractButton
        public void extractContents(final GuiGraphicsExtractor graphics) {
            boolean isHighlighted = isHighlighted();
            int color = -1;
            if (isHighlighted) {
                color = ARGB.colorFromFloat(1.0f, 0.56f, 0.56f, 0.56f);
            }
            int x = getX();
            int y = getY();
            graphics.blit(GuiPipeline.TEXTURED, this.image, x + 2, y + 2, 0.0f, 0.0f, 56, 56, 56, 56, 56, 56, color);
            graphics.blitSprite(GuiPipeline.TEXTURED, SLOT_FRAME_SPRITE, x, y, 60, 60, color);
            int textColor = isHighlighted ? CommonColors.LIGHT_GRAY : -1;
            graphics.centeredText(this.this$0.font, getMessage(), x + 28, y - 14, textColor);
        }
    }
}
