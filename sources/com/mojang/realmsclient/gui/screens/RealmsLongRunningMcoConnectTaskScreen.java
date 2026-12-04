package com.mojang.realmsclient.gui.screens;

import com.mojang.realmsclient.dto.RealmsJoinInformation;
import com.mojang.realmsclient.dto.ServiceQuality;
import com.mojang.realmsclient.util.task.LongRunningTask;
import net.minecraft.client.gui.components.ImageWidget;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/RealmsLongRunningMcoConnectTaskScreen.class */
public class RealmsLongRunningMcoConnectTaskScreen extends RealmsLongRunningMcoTaskScreen {
    private final LongRunningTask task;
    private final RealmsJoinInformation serverAddress;
    private final LinearLayout footer;

    public RealmsLongRunningMcoConnectTaskScreen(final Screen lastScreen, final RealmsJoinInformation serverAddress, final LongRunningTask task) {
        super(lastScreen, task);
        this.footer = LinearLayout.vertical();
        this.task = task;
        this.serverAddress = serverAddress;
    }

    @Override // com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen, net.minecraft.client.gui.screens.Screen
    public void init() {
        super.init();
        if (this.serverAddress.regionData() == null || this.serverAddress.regionData().region() == null) {
            return;
        }
        LinearLayout regionInfo = LinearLayout.horizontal().spacing(10);
        StringWidget region = new StringWidget(Component.translatable("mco.connect.region", Component.translatable(this.serverAddress.regionData().region().translationKey)), this.font);
        regionInfo.addChild(region);
        Identifier icon = this.serverAddress.regionData().serviceQuality() != null ? this.serverAddress.regionData().serviceQuality().getIcon() : ServiceQuality.UNKNOWN.getIcon();
        regionInfo.addChild((LinearLayout) ImageWidget.sprite(10, 8, icon), (v0) -> {
            v0.alignVerticallyTop();
        });
        this.footer.addChild(regionInfo, layoutSettings -> {
            layoutSettings.paddingTop(40);
        });
        this.footer.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
        repositionElements();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen, net.minecraft.client.gui.screens.Screen
    public void repositionElements() {
        super.repositionElements();
        int contentBottom = this.layout.getY() + this.layout.getHeight();
        ScreenRectangle footerRectangle = new ScreenRectangle(0, contentBottom, this.width, this.height - contentBottom);
        this.footer.arrangeElements();
        FrameLayout.alignInRectangle(this.footer, footerRectangle, 0.5f, 0.0f);
    }

    @Override // com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen, net.minecraft.client.gui.screens.Screen
    public void tick() {
        super.tick();
        this.task.tick();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen
    public void cancel() {
        this.task.abortTask();
        super.cancel();
    }
}
