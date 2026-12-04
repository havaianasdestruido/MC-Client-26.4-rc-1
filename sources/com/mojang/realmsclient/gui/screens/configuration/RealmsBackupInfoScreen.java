package com.mojang.realmsclient.gui.screens.configuration;

import com.mojang.realmsclient.dto.Backup;
import com.mojang.realmsclient.dto.RealmsServer;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.ObjectSelectionList;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.realms.RealmsScreen;
import net.minecraft.util.CommonColors;
import net.minecraft.world.level.block.entity.JigsawBlockEntity;

/* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsBackupInfoScreen.class */
public class RealmsBackupInfoScreen extends RealmsScreen {
    private static final Component TITLE = Component.translatable("mco.backup.info.title");
    private static final Component UNKNOWN = Component.translatable("mco.backup.unknown");
    private final Screen lastScreen;
    private final Backup backup;
    private final HeaderAndFooterLayout layout;
    private BackupInfoList backupInfoList;

    public RealmsBackupInfoScreen(final Screen lastScreen, final Backup backup) {
        super(TITLE);
        this.layout = new HeaderAndFooterLayout(this);
        this.lastScreen = lastScreen;
        this.backup = backup;
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void init() {
        this.layout.addTitleHeader(TITLE, this.font);
        this.backupInfoList = (BackupInfoList) this.layout.addToContents(new BackupInfoList(this, this.minecraft));
        this.layout.addToFooter(Button.builder(CommonComponents.GUI_BACK, button -> {
            onClose();
        }).build());
        repositionElements();
        this.layout.visitWidgets(x$0 -> {
            this.addRenderableWidget(x$0);
        });
    }

    @Override // net.minecraft.client.gui.screens.Screen
    protected void repositionElements() {
        this.backupInfoList.updateSize(this.width, this.layout);
        this.layout.arrangeElements();
    }

    @Override // net.minecraft.client.gui.screens.Screen
    public void onClose() {
        this.minecraft.gui.setScreen(this.lastScreen);
    }

    private Component checkForSpecificMetadata(final String key, final String value) {
        String k = key.toLowerCase(Locale.ROOT);
        if (k.contains("game") && k.contains("mode")) {
            return gameModeMetadata(value);
        }
        if (k.contains("game") && k.contains("difficulty")) {
            return gameDifficultyMetadata(value);
        }
        if (key.equals("world_type")) {
            return parseWorldType(value);
        }
        return Component.literal(value);
    }

    private Component gameDifficultyMetadata(final String value) {
        try {
            return RealmsSlotOptionsScreen.DIFFICULTIES.get(Integer.parseInt(value)).getDisplayName();
        } catch (Exception e) {
            return UNKNOWN;
        }
    }

    private Component gameModeMetadata(final String value) {
        try {
            return RealmsSlotOptionsScreen.GAME_MODES.get(Integer.parseInt(value)).getShortDisplayName();
        } catch (Exception e) {
            return UNKNOWN;
        }
    }

    private Component parseWorldType(final String value) {
        try {
            return RealmsServer.WorldType.valueOf(value.toUpperCase(Locale.ROOT)).getDisplayName();
        } catch (Exception e) {
            return RealmsServer.WorldType.UNKNOWN.getDisplayName();
        }
    }

    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsBackupInfoScreen$BackupInfoListEntry.class */
    private class BackupInfoListEntry extends ObjectSelectionList.Entry<BackupInfoListEntry> {
        private static final Component TEMPLATE_NAME = Component.translatable("mco.backup.entry.templateName");
        private static final Component GAME_DIFFICULTY = Component.translatable("mco.backup.entry.gameDifficulty");
        private static final Component NAME = Component.translatable("mco.backup.entry.name");
        private static final Component GAME_SERVER_VERSION = Component.translatable("mco.backup.entry.gameServerVersion");
        private static final Component UPLOADED = Component.translatable("mco.backup.entry.uploaded");
        private static final Component ENABLED_PACK = Component.translatable("mco.backup.entry.enabledPack");
        private static final Component DESCRIPTION = Component.translatable("mco.backup.entry.description");
        private static final Component GAME_MODE = Component.translatable("mco.backup.entry.gameMode");
        private static final Component SEED = Component.translatable("mco.backup.entry.seed");
        private static final Component WORLD_TYPE = Component.translatable("mco.backup.entry.worldType");
        private static final Component UNDEFINED = Component.translatable("mco.backup.entry.undefined");
        private final String key;
        private final String value;
        private final Component keyComponent;
        private final Component valueComponent;
        final /* synthetic */ RealmsBackupInfoScreen this$0;

        public BackupInfoListEntry(final RealmsBackupInfoScreen this$0, final String key, final String value) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.key = key;
            this.value = value;
            this.keyComponent = translateKey(key);
            this.valueComponent = this$0.checkForSpecificMetadata(key, value);
        }

        @Override // net.minecraft.client.gui.components.AbstractSelectionList.Entry
        public void extractContent(final GuiGraphicsExtractor graphics, final boolean hovered) {
            graphics.text(this.this$0.font, this.keyComponent, getContentX(), getContentY(), CommonColors.LIGHT_GRAY);
            graphics.text(this.this$0.font, this.valueComponent, getContentX(), getContentY() + 12, -1);
        }

        private Component translateKey(final String key) {
            boolean z = true;
            switch (key.hashCode()) {
                case -1846444087:
                    if (key.equals("game_server_version")) {
                        z = true;
                        break;
                    }
                    break;
                case -1724546052:
                    if (key.equals("description")) {
                        z = true;
                        break;
                    }
                    break;
                case -180214992:
                    if (key.equals("template_name")) {
                        z = false;
                        break;
                    }
                    break;
                case 3373707:
                    if (key.equals(JigsawBlockEntity.NAME)) {
                        z = true;
                        break;
                    }
                    break;
                case 3526257:
                    if (key.equals("seed")) {
                        z = true;
                        break;
                    }
                    break;
                case 18576936:
                    if (key.equals("game_difficulty")) {
                        z = true;
                        break;
                    }
                    break;
                case 458004423:
                    if (key.equals("world_type")) {
                        z = true;
                        break;
                    }
                    break;
                case 837065468:
                    if (key.equals("enabled_packs")) {
                        z = true;
                        break;
                    }
                    break;
                case 1000951248:
                    if (key.equals("game_mode")) {
                        z = true;
                        break;
                    }
                    break;
                case 1563991648:
                    if (key.equals("uploaded")) {
                        z = true;
                        break;
                    }
                    break;
            }
            switch (z) {
                case false:
                    return TEMPLATE_NAME;
                case true:
                    return GAME_DIFFICULTY;
                case true:
                    return NAME;
                case true:
                    return GAME_SERVER_VERSION;
                case true:
                    return UPLOADED;
                case true:
                    return ENABLED_PACK;
                case true:
                    return DESCRIPTION;
                case true:
                    return GAME_MODE;
                case true:
                    return SEED;
                case true:
                    return WORLD_TYPE;
                default:
                    return UNDEFINED;
            }
        }

        @Override // net.minecraft.client.gui.components.ObjectSelectionList.Entry
        public Component getNarration() {
            return Component.translatable("narrator.select", this.key + " " + this.value);
        }
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:com/mojang/realmsclient/gui/screens/configuration/RealmsBackupInfoScreen$BackupInfoList.class */
    public class BackupInfoList extends ObjectSelectionList<BackupInfoListEntry> {
        /* JADX WARN: 'super' call moved to the top of the method (can break code semantics) */
        public BackupInfoList(final RealmsBackupInfoScreen this$0, final Minecraft minecraft) {
            super(minecraft, this$0.width, this$0.layout.getContentHeight(), this$0.layout.getHeaderHeight(), 36);
            Objects.requireNonNull(this$0);
            if (this$0.backup.changeList != null) {
                this$0.backup.changeList.forEach(key, value -> {
                    addEntry(new BackupInfoListEntry(this$0, key, value));
                });
            }
        }
    }
}
