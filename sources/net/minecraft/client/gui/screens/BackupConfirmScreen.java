package net.minecraft.client.gui.screens;

import java.util.Objects;
import net.minecraft.client.gui.ActiveTextCollector;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.TextAlignment;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.MultiLineLabel;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/BackupConfirmScreen.class */
public class BackupConfirmScreen extends Screen {
    private static final Component SKIP_AND_JOIN = Component.translatable("selectWorld.backupJoinSkipButton");
    public static final Component BACKUP_AND_JOIN = Component.translatable("selectWorld.backupJoinConfirmButton");
    private final Runnable onCancel;
    protected final Listener onProceed;
    private final Component description;
    private final boolean promptForCacheErase;
    private MultiLineLabel message;
    private final Component confirmation;
    protected int id;
    private Checkbox eraseCache;

    /* loaded from: client (1).jar:net/minecraft/client/gui/screens/BackupConfirmScreen$Listener.class */
    public interface Listener {
        void proceed(final boolean backup, final boolean eraseCache);
    }

    public BackupConfirmScreen(final Runnable onCancel, final Listener onProceed, final Component title, final Component description, final boolean promptForCacheErase) {
        this(onCancel, onProceed, title, description, BACKUP_AND_JOIN, promptForCacheErase);
    }

    public BackupConfirmScreen(final Runnable onCancel, final Listener onProceed, final Component title, final Component description, final Component confirmation, final boolean promptForCacheErase) {
        super(title);
        this.message = MultiLineLabel.EMPTY;
        this.onCancel = onCancel;
        this.onProceed = onProceed;
        this.description = description;
        this.promptForCacheErase = promptForCacheErase;
        this.confirmation = confirmation;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(super.getNarrationMessage(), this.description);
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r0v14, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v17, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r1v29, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        this.message = MultiLineLabel.create(this.font, this.description, this.width - 50);
        Objects.requireNonNull(this.font);
        int textSize = (this.message.getLineCount() + 1) * 9;
        this.eraseCache = Checkbox.builder(Component.translatable("selectWorld.backupEraseCache").withColor(-2039584), this.font).pos(((this.width / 2) - 155) + 80, 76 + textSize).build();
        if (this.promptForCacheErase) {
            addRenderableWidget(this.eraseCache);
        }
        addRenderableWidget(Button.builder(this.confirmation, button -> {
            this.onProceed.proceed(true, this.eraseCache.selected());
        }).bounds((this.width / 2) - 155, 100 + textSize, 150, 20).build());
        Button skipAndJoinButton = Button.builder(SKIP_AND_JOIN, button2 -> {
            this.onProceed.proceed(false, this.eraseCache.selected());
        }).bounds(((this.width / 2) - 155) + 160, 100 + textSize, 150, 20).build();
        addRenderableWidget(skipAndJoinButton);
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button3 -> {
            this.onCancel.run();
        }).bounds(((this.width / 2) - 155) + 80, 124 + textSize, 150, 20).build());
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        super.extractRenderState(graphics);
        ActiveTextCollector textRenderer = graphics.textRenderer();
        graphics.centeredText(this.font, this.title, this.width / 2, 50, -1);
        Objects.requireNonNull(this.font);
        this.message.visitLines(TextAlignment.CENTER, this.width / 2, 70, 9, textRenderer);
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }

    @Override // net.minecraft.client.gui.screens.Screen, net.minecraft.client.gui.components.events.ContainerEventHandler, net.minecraft.client.gui.components.events.GuiEventListener
    public boolean keyPressed(final KeyEvent event) {
        if (event.isEscape()) {
            this.onCancel.run();
            return true;
        }
        return super.keyPressed(event);
    }
}
