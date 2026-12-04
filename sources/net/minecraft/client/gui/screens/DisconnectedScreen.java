package net.minecraft.client.gui.screens;

import com.mojang.blaze3d.Blaze3D;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.MultiLineTextWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/DisconnectedScreen.class */
public class DisconnectedScreen extends Screen {
    private static final Component TO_SERVER_LIST = Component.translatable("gui.toMenu");
    private static final Component TO_TITLE = Component.translatable("gui.toTitle");
    private static final Component REPORT_TO_SERVER_TITLE = Component.translatable("gui.report_to_server");
    private static final Component OPEN_REPORT_DIR_TITLE = Component.translatable("gui.open_report_dir");
    private final Screen parent;
    private final DisconnectionDetails details;
    private final Component buttonText;
    private final LinearLayout layout;

    public DisconnectedScreen(final Screen parent, final Component title, final Component reason) {
        this(parent, title, new DisconnectionDetails(reason));
    }

    public DisconnectedScreen(final Screen parent, final Component title, final Component reason, final Component buttonText) {
        this(parent, title, new DisconnectionDetails(reason), buttonText);
    }

    public DisconnectedScreen(final Screen parent, final Component title, final DisconnectionDetails details) {
        this(parent, title, details, TO_SERVER_LIST);
    }

    public DisconnectedScreen(final Screen parent, final Component title, final DisconnectionDetails details, final Component buttonText) {
        super(title);
        this.layout = LinearLayout.vertical();
        this.parent = parent;
        this.details = details;
        this.buttonText = buttonText;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Type inference failed for: r0v26, types: [net.minecraft.client.gui.components.Button$Builder] */
    /* JADX WARN: Type inference failed for: r0v39, types: [net.minecraft.client.gui.components.Button$Builder] */
    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        Button backButton;
        this.layout.defaultCellSetting().alignHorizontallyCenter().padding(10);
        this.layout.addChild(new StringWidget(this.title, this.font));
        this.layout.addChild(new MultiLineTextWidget(this.details.reason(), this.font).setMaxWidth(this.width - 50).setCentered(true));
        this.layout.defaultCellSetting().padding(2);
        this.details.bugReportLink().ifPresent(bugReportLink -> {
            this.layout.addChild(Button.builder(REPORT_TO_SERVER_TITLE, ConfirmLinkScreen.confirmLink(this, bugReportLink, false)).width(200).build());
        });
        this.details.report().ifPresent(report -> {
            this.layout.addChild(Button.builder(OPEN_REPORT_DIR_TITLE, button -> {
                Blaze3D.openPath(report.getParent());
            }).width(200).build());
        });
        if (this.minecraft.allowsMultiplayer()) {
            backButton = Button.builder(this.buttonText, button -> {
                this.minecraft.gui.setScreen(this.parent);
            }).width(200).build();
        } else {
            backButton = Button.builder(TO_TITLE, button2 -> {
                this.minecraft.gui.setScreen(new TitleScreen());
            }).width(200).build();
        }
        this.layout.addChild(backButton);
        this.layout.arrangeElements();
        this.layout.visitWidgets((v1) -> {
            addRenderableWidget(v1);
        });
        repositionElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        FrameLayout.centerInRectangle(this.layout, getRectangle());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public Component getNarrationMessage() {
        return CommonComponents.joinForNarration(this.title, this.details.reason());
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public boolean shouldCloseOnEsc() {
        return false;
    }
}
