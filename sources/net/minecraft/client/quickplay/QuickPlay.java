package net.minecraft.client.quickplay;

import com.mojang.logging.LogUtils;
import com.mojang.realmsclient.RealmsMainScreen;
import com.mojang.realmsclient.client.RealmsClient;
import com.mojang.realmsclient.dto.RealmsServer;
import com.mojang.realmsclient.dto.RealmsServerList;
import com.mojang.realmsclient.exception.RealmsServiceException;
import com.mojang.realmsclient.gui.screens.RealmsLongRunningMcoTaskScreen;
import com.mojang.realmsclient.util.task.GetServerDetailsTask;
import java.util.List;
import java.util.concurrent.ExecutionException;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.gui.screens.multiplayer.JoinMultiplayerScreen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.ServerList;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringUtil;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.LevelSummary;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/quickplay/QuickPlay.class */
public class QuickPlay {
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final Component ERROR_TITLE = Component.translatable("quickplay.error.title");
    private static final Component INVALID_IDENTIFIER = Component.translatable("quickplay.error.invalid_identifier");
    private static final Component REALM_CONNECT = Component.translatable("quickplay.error.realm_connect");
    private static final Component REALM_PERMISSION = Component.translatable("quickplay.error.realm_permission");
    private static final Component TO_TITLE = Component.translatable("gui.toTitle");
    private static final Component TO_WORLD_LIST = Component.translatable("gui.toWorld");
    private static final Component TO_REALMS_LIST = Component.translatable("gui.toRealms");

    /*  JADX ERROR: Dependency scan failed at insn: 0x002F: INVOKE_CUSTOM
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInsn(UsageInfoVisitor.java:127)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.lambda$processInstructions$0(UsageInfoVisitor.java:84)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processInstructions(UsageInfoVisitor.java:82)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processMethod(UsageInfoVisitor.java:67)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.processClass(UsageInfoVisitor.java:56)
        	at jadx.core.dex.visitors.usage.UsageInfoVisitor.init(UsageInfoVisitor.java:41)
        	at jadx.core.dex.nodes.RootNode.runPreDecompileStage(RootNode.java:282)
        */
    /*  JADX ERROR: Failed to decode insn: 0x002F: INVOKE_CUSTOM, method: net.minecraft.client.quickplay.QuickPlay.connect(net.minecraft.client.Minecraft, net.minecraft.client.main.GameConfig$QuickPlayVariant, com.mojang.realmsclient.client.RealmsClient):void
        jadx.plugins.input.java.utils.JavaClassParseException: Can't encode constant CLASS as encoded value
        	at jadx.plugins.input.java.data.ConstPoolReader.readAsEncodedValue(ConstPoolReader.java:230)
        	at jadx.plugins.input.java.data.ConstPoolReader.resolveMethodCallSite(ConstPoolReader.java:117)
        	at jadx.plugins.input.java.data.ConstPoolReader.getCallSite(ConstPoolReader.java:97)
        	at jadx.plugins.input.java.data.code.JavaInsnData.getIndexAsCallSite(JavaInsnData.java:168)
        	at jadx.plugins.input.java.data.code.decoders.InvokeDecoder.decode(InvokeDecoder.java:32)
        	at jadx.plugins.input.java.data.code.JavaInsnData.decode(JavaInsnData.java:46)
        	at jadx.core.dex.instructions.InsnDecoder.lambda$process$0(InsnDecoder.java:52)
        	at jadx.plugins.input.java.data.code.JavaCodeReader.visitInstructions(JavaCodeReader.java:82)
        	at jadx.core.dex.instructions.InsnDecoder.process(InsnDecoder.java:48)
        	at jadx.core.dex.nodes.MethodNode.load(MethodNode.java:148)
        	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:409)
        	at jadx.core.ProcessClass.process(ProcessClass.java:67)
        	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
        	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
        	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
        */
    public static void connect(net.minecraft.client.Minecraft r5, net.minecraft.client.main.GameConfig.QuickPlayVariant r6, com.mojang.realmsclient.client.RealmsClient r7) {
        /*
            r0 = r6
            boolean r0 = r0.isEnabled()
            if (r0 != 0) goto L22
            org.slf4j.Logger r0 = net.minecraft.client.quickplay.QuickPlay.LOGGER
            java.lang.String r1 = "Quick play disabled"
            r0.error(r1)
            r0 = r5
            net.minecraft.client.gui.Gui r0 = r0.gui
            net.minecraft.client.gui.screens.TitleScreen r1 = new net.minecraft.client.gui.screens.TitleScreen
            r2 = r1
            r2.<init>()
            r0.setScreen(r1)
            return
            r0 = r6
            r1 = r0
            java.lang.Object r1 = java.util.Objects.requireNonNull(r1)
            r8 = r0
            r0 = 0
            r9 = r0
            r0 = r8
            r1 = r9
            // decode failed: Can't encode constant CLASS as encoded value
            r2 = r7
            r3 = 0
            r4 = r5
            r6 = r4
            r1[r2] = r3
            float r0 = -r0
            java.lang.MatchException r1 = new java.lang.MatchException
            r2 = r1
            r3 = 0
            r4 = 0
            r2.<init>(r3, r4)
            throw r1
            r0 = r8
            net.minecraft.client.main.GameConfig$QuickPlayMultiplayerData r0 = (net.minecraft.client.main.GameConfig.QuickPlayMultiplayerData) r0
            r10 = r0
            r0 = r5
            r1 = r10
            java.lang.String r1 = r1.serverAddress()
            joinMultiplayerWorld(r0, r1)
            goto Lc4
            r0 = r8
            net.minecraft.client.main.GameConfig$QuickPlayRealmsData r0 = (net.minecraft.client.main.GameConfig.QuickPlayRealmsData) r0
            r11 = r0
            r0 = r5
            r1 = r7
            r2 = r11
            java.lang.String r2 = r2.realmId()
            joinRealmsWorld(r0, r1, r2)
            goto Lc4
            r0 = r8
            net.minecraft.client.main.GameConfig$QuickPlaySinglePlayerData r0 = (net.minecraft.client.main.GameConfig.QuickPlaySinglePlayerData) r0
            r12 = r0
            r0 = r12
            java.lang.String r0 = r0.worldId()
            r13 = r0
            r0 = r13
            boolean r0 = net.minecraft.util.StringUtil.isBlank(r0)
            if (r0 == 0) goto L9d
            r0 = r5
            net.minecraft.world.level.storage.LevelStorageSource r0 = r0.getLevelSource()
            java.lang.String r0 = getLatestSingleplayerWorld(r0)
            r13 = r0
            r0 = r5
            r1 = r13
            joinSingleplayerWorld(r0, r1)
            goto Lc4
            r0 = r8
            net.minecraft.client.main.GameConfig$QuickPlayDisabled r0 = (net.minecraft.client.main.GameConfig.QuickPlayDisabled) r0
            r13 = r0
            org.slf4j.Logger r0 = net.minecraft.client.quickplay.QuickPlay.LOGGER
            java.lang.String r1 = "Quick play disabled"
            r0.error(r1)
            r0 = r5
            net.minecraft.client.gui.Gui r0 = r0.gui
            net.minecraft.client.gui.screens.TitleScreen r1 = new net.minecraft.client.gui.screens.TitleScreen
            r2 = r1
            r2.<init>()
            r0.setScreen(r1)
            return
            r0 = 0
        */
        throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.quickplay.QuickPlay.connect(net.minecraft.client.Minecraft, net.minecraft.client.main.GameConfig$QuickPlayVariant, com.mojang.realmsclient.client.RealmsClient):void");
    }

    private static String getLatestSingleplayerWorld(final LevelStorageSource levelSource) {
        try {
            List<LevelSummary> levels = levelSource.loadLevelSummaries(levelSource.findLevelCandidates()).get();
            if (levels.isEmpty()) {
                LOGGER.warn("no latest singleplayer world found");
                return null;
            }
            return ((LevelSummary) levels.getFirst()).getLevelId();
        } catch (InterruptedException | ExecutionException e) {
            LOGGER.error("failed to load singleplayer world summaries", e);
            return null;
        }
    }

    private static void joinSingleplayerWorld(final Minecraft minecraft, final String identifier) {
        if (StringUtil.isBlank(identifier) || !minecraft.getLevelSource().levelExists(identifier)) {
            Screen parent = new SelectWorldScreen(new TitleScreen());
            minecraft.gui.setScreen(new DisconnectedScreen(parent, ERROR_TITLE, INVALID_IDENTIFIER, TO_WORLD_LIST));
            return;
        }
        minecraft.createWorldOpenFlows().openWorld(identifier, () -> {
            minecraft.gui.setScreen(new TitleScreen());
        });
    }

    private static void joinMultiplayerWorld(final Minecraft minecraft, final String serverAddressString) {
        ServerList servers = new ServerList(minecraft);
        servers.load();
        ServerData serverData = servers.get(serverAddressString);
        if (serverData == null) {
            serverData = new ServerData(I18n.get("selectServer.defaultName", new Object[0]), serverAddressString, ServerData.Type.OTHER);
            servers.add(serverData, true);
            servers.save();
        }
        ServerAddress serverAddress = ServerAddress.parseString(serverAddressString);
        ConnectScreen.startConnecting(new JoinMultiplayerScreen(new TitleScreen()), minecraft, serverAddress, serverData, true, null);
    }

    private static void joinRealmsWorld(final Minecraft minecraft, final RealmsClient realmsClient, final String identifier) {
        try {
            long realmId = Long.parseLong(identifier);
            RealmsServerList realmsServerList = realmsClient.listRealms();
            RealmsServer server = realmsServerList.servers().stream().filter(realmsServer -> {
                return realmsServer.id == realmId;
            }).findFirst().orElse(null);
            if (server == null) {
                Screen parent = new RealmsMainScreen(new TitleScreen());
                minecraft.gui.setScreen(new DisconnectedScreen(parent, ERROR_TITLE, REALM_PERMISSION, TO_REALMS_LIST));
                return;
            }
            TitleScreen titleScreen = new TitleScreen();
            minecraft.gui.setScreen(new RealmsLongRunningMcoTaskScreen(titleScreen, new GetServerDetailsTask(titleScreen, server)));
        } catch (RealmsServiceException e) {
            Screen parent2 = new TitleScreen();
            minecraft.gui.setScreen(new DisconnectedScreen(parent2, ERROR_TITLE, REALM_CONNECT, TO_TITLE));
        } catch (NumberFormatException e2) {
            Screen parent3 = new RealmsMainScreen(new TitleScreen());
            minecraft.gui.setScreen(new DisconnectedScreen(parent3, ERROR_TITLE, INVALID_IDENTIFIER, TO_REALMS_LIST));
        }
    }
}
