package net.minecraft.client.gui.screens;

import com.mojang.text2speech.Narrator;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CommonButtons;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.FocusableTextWidget;
import net.minecraft.client.gui.components.LogoRenderer;
import net.minecraft.client.gui.components.SpriteIconButton;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.options.AccessibilityOptionsScreen;
import net.minecraft.client.gui.screens.options.LanguageSelectScreen;
import net.minecraft.client.gui.screens.options.SoundOptionsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/AccessibilityOnboardingScreen.class */
public class AccessibilityOnboardingScreen extends Screen {
    private static final Component TITLE = Component.translatable("accessibility.onboarding.screen.title");
    private static final Component ONBOARDING_NARRATOR_MESSAGE = Component.translatable("accessibility.onboarding.screen.narrator");
    private static final int PADDING = 4;
    private static final int TITLE_PADDING = 16;
    private static final float FADE_OUT_TIME = 1000.0f;
    private static final int TEXT_WIDGET_WIDTH = 374;
    private final LogoRenderer logoRenderer;
    private final Options options;
    private final boolean narratorAvailable;
    private boolean hasNarrated;
    private float timer;
    private final Runnable onClose;
    private final HeaderAndFooterLayout layout;
    private FocusableTextWidget focusableTextWidget;
    private float fadeInStart;
    private boolean fadingIn;
    private float fadeOutStart;

    public AccessibilityOnboardingScreen(final Options options, final Runnable onClose) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this, initTitleYPos(), 33);
        this.fadingIn = true;
        this.options = options;
        this.onClose = onClose;
        this.logoRenderer = new LogoRenderer(true);
        this.narratorAvailable = Minecraft.getInstance().getNarrator().isActive();
        this.minecraft.gameRenderer.panorama().holdSpin();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        LinearLayout content = (LinearLayout) this.layout.addToContents(LinearLayout.vertical());
        content.defaultCellSetting().alignHorizontallyCenter().padding(4);
        this.focusableTextWidget = (FocusableTextWidget) content.addChild((LinearLayout) FocusableTextWidget.builder(this.title, this.font).maxWidth(TEXT_WIDGET_WIDTH).build(), w -> {
            w.padding(8);
        });
        GridLayout grid = (GridLayout) content.addChild(new GridLayout());
        grid.defaultCellSetting().padding(4);
        GridLayout.RowHelper rowHelper = grid.createRowHelper(2);
        AbstractWidget createButton = this.options.narrator().createButton(this.options);
        if (createButton instanceof CycleButton) {
            this.narratorButton = (CycleButton) createButton;
            this.narratorButton.active = this.narratorAvailable;
            rowHelper.addChild(this.narratorButton);
        }
        rowHelper.addChild(((SpriteIconButton.Builder) SpriteIconButton.builder((Component) Component.translatable("options.sounds"), button -> {
            closeAndSetScreen(new SoundOptionsScreen(this, this.options));
        }, false).width(150)).sprite(Identifier.withDefaultNamespace("icon/music_notes"), 16, 16).build());
        rowHelper.addChild(CommonButtons.accessibility(150, button2 -> {
            closeAndSetScreen(new AccessibilityOptionsScreen(this, this.minecraft.options));
        }, false));
        rowHelper.addChild(CommonButtons.language(150, button3 -> {
            closeAndSetScreen(new LanguageSelectScreen(this, this.minecraft.options, this.minecraft.getLanguageManager()));
        }, false));
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_CONTINUE, button4 -> {
            onClose();
        }).build());
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        if (this.focusableTextWidget != null) {
            this.focusableTextWidget.updateHeight();
        }
        this.layout.arrangeElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.client.gui.screens.Screen
    public void setInitialFocus() {
        if (this.narratorAvailable && this.narratorButton != null) {
            setInitialFocus(this.narratorButton);
        } else {
            super.setInitialFocus();
        }
    }

    private int initTitleYPos() {
        return 90;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        if (this.fadeOutStart == 0.0f) {
            this.fadeOutStart = (float) Util.getMillis();
        }
    }

    private void closeAndSetScreen(final Screen screen) {
        close(false, () -> {
            this.minecraft.gui.setScreen(screen);
        });
    }

    private void close(final boolean onboardingFinished, final Runnable runnable) {
        if (onboardingFinished) {
            this.options.onboardingAccessibilityFinished();
        }
        Narrator.getNarrator().clear();
        runnable.run();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        handleInitialNarrationDelay();
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Updatable
    public void update(final DeltaTracker deltaTracker) {
        super.update(deltaTracker);
        if (this.fadeInStart == 0.0f && this.fadingIn) {
            this.fadeInStart = (float) Util.getMillis();
        }
        if (this.fadeInStart > 0.0f) {
            float fade = (((float) Util.getMillis()) - this.fadeInStart) / 2000.0f;
            float widgetAlpha = 1.0f;
            if (fade >= 1.0f) {
                this.fadingIn = false;
                this.fadeInStart = 0.0f;
            } else {
                widgetAlpha = Mth.clampedMap(Math.clamp(fade, 0.0f, 1.0f), 0.5f, 1.0f, 0.0f, 1.0f);
            }
            fadeWidgets(widgetAlpha);
        }
        if (this.fadeOutStart > 0.0f) {
            float fade2 = 1.0f - ((((float) Util.getMillis()) - this.fadeOutStart) / FADE_OUT_TIME);
            float widgetAlpha2 = 0.0f;
            if (fade2 <= 0.0f) {
                this.fadeOutStart = 0.0f;
                close(true, this.onClose);
            } else {
                widgetAlpha2 = Mth.clampedMap(Math.clamp(fade2, 0.0f, 1.0f), 0.5f, 1.0f, 0.0f, 1.0f);
            }
            fadeWidgets(widgetAlpha2);
        }
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        this.logoRenderer.extractRenderState(graphics, this.width, 1.0f);
    }

    private void handleInitialNarrationDelay() {
        if (!this.hasNarrated && this.narratorAvailable) {
            if (this.timer < 40.0f) {
                this.timer += 1.0f;
            } else if (this.minecraft.isWindowActive()) {
                Narrator.getNarrator().say(ONBOARDING_NARRATOR_MESSAGE.getString(), true, this.minecraft.options.getFinalSoundSourceVolume(SoundSource.VOICE));
                this.hasNarrated = true;
            }
        }
    }
}
