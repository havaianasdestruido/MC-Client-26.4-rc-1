package net.minecraft.client.gui.components;

import com.mojang.authlib.GameProfile;
import it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;
import net.minecraft.ChatFormatting;
import net.minecraft.Optionull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.numbers.NumberFormat;
import net.minecraft.network.chat.numbers.StyledFormat;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.lighting.ChunkSkyLightSources;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.ReadOnlyScoreInfo;
import net.minecraft.world.scores.ScoreHolder;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.scores.criteria.ObjectiveCriteria;

/* loaded from: client (1).jar:net/minecraft/client/gui/components/PlayerTabOverlay.class */
public class PlayerTabOverlay implements Renderable {
    private static final Identifier PING_UNKNOWN_SPRITE = Identifier.withDefaultNamespace("icon/ping_unknown");
    private static final Identifier PING_1_SPRITE = Identifier.withDefaultNamespace("icon/ping_1");
    private static final Identifier PING_2_SPRITE = Identifier.withDefaultNamespace("icon/ping_2");
    private static final Identifier PING_3_SPRITE = Identifier.withDefaultNamespace("icon/ping_3");
    private static final Identifier PING_4_SPRITE = Identifier.withDefaultNamespace("icon/ping_4");
    private static final Identifier PING_5_SPRITE = Identifier.withDefaultNamespace("icon/ping_5");
    private static final Identifier HEART_CONTAINER_BLINKING_SPRITE = Identifier.withDefaultNamespace("hud/heart/container_blinking");
    private static final Identifier HEART_CONTAINER_SPRITE = Identifier.withDefaultNamespace("hud/heart/container");
    private static final Identifier HEART_FULL_BLINKING_SPRITE = Identifier.withDefaultNamespace("hud/heart/full_blinking");
    private static final Identifier HEART_HALF_BLINKING_SPRITE = Identifier.withDefaultNamespace("hud/heart/half_blinking");
    private static final Identifier HEART_ABSORBING_FULL_BLINKING_SPRITE = Identifier.withDefaultNamespace("hud/heart/absorbing_full_blinking");
    private static final Identifier HEART_FULL_SPRITE = Identifier.withDefaultNamespace("hud/heart/full");
    private static final Identifier HEART_ABSORBING_HALF_BLINKING_SPRITE = Identifier.withDefaultNamespace("hud/heart/absorbing_half_blinking");
    private static final Identifier HEART_HALF_SPRITE = Identifier.withDefaultNamespace("hud/heart/half");
    private static final Comparator<PlayerInfo> PLAYER_COMPARATOR = Comparator.comparingInt(p -> {
        return -p.getTabListOrder();
    }).thenComparingInt(p2 -> {
        return p2.getGameMode() == GameType.SPECTATOR ? 1 : 0;
    }).thenComparing(p3 -> {
        return (String) Optionull.mapOrDefault(p3.getTeam(), (v0) -> {
            return v0.getName();
        }, LocalTime.ROOT_LOCALE);
    }).thenComparing(p4 -> {
        return p4.getProfile().name();
    }, (v0, v1) -> {
        return v0.compareToIgnoreCase(v1);
    });
    public static final int MAX_ROWS_PER_COL = 20;
    private final Minecraft minecraft;
    private final Hud hud;
    private Component footer;
    private Component header;
    private boolean visible;
    private final Map<UUID, HealthState> healthStates = new Object2ObjectOpenHashMap();

    public PlayerTabOverlay(final Minecraft minecraft, final Hud hud) {
        this.minecraft = minecraft;
        this.hud = hud;
    }

    public Component getNameForDisplay(final PlayerInfo info) {
        if (info.getTabListDisplayName() != null) {
            return decorateName(info, info.getTabListDisplayName().copy());
        }
        return decorateName(info, PlayerTeam.formatNameForTeam(info.getTeam(), Component.literal(info.getProfile().name())));
    }

    private Component decorateName(final PlayerInfo info, final MutableComponent name) {
        return info.getGameMode() == GameType.SPECTATOR ? name.withStyle(ChatFormatting.ITALIC) : name;
    }

    public void setVisible(final boolean visible) {
        if (this.visible != visible) {
            this.healthStates.clear();
            this.visible = visible;
            if (visible) {
                Component players = ComponentUtils.formatList(getPlayerInfos(), Component.literal(ComponentUtils.DEFAULT_SEPARATOR_TEXT), this::getNameForDisplay);
                this.minecraft.getNarrator().saySystemNow(Component.translatable("multiplayer.player.list.narration", players));
            }
        }
    }

    private List<PlayerInfo> getPlayerInfos() {
        return this.minecraft.player.connection.getListedOnlinePlayers().stream().sorted(PLAYER_COMPARATOR).limit(80L).toList();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/PlayerTabOverlay$ScoreDisplayEntry.class */
    public static final class ScoreDisplayEntry extends Record {
        private final Component name;
        private final int score;
        private final Component formattedScore;
        private final int scoreWidth;

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.PlayerTabOverlay.ScoreDisplayEntry.toString():java.lang.String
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final java.lang.String toString() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.PlayerTabOverlay.ScoreDisplayEntry.toString():java.lang.String");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0001: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.PlayerTabOverlay.ScoreDisplayEntry.hashCode():int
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final int hashCode() {
            /*
                r2 = this;
                r0 = r2
                // decode failed: Can't encode constant CLASS as encoded value
                r1 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.PlayerTabOverlay.ScoreDisplayEntry.hashCode():int");
        }

        /*  JADX ERROR: Dependency scan failed at insn: 0x0002: INVOKE_CUSTOM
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.client.gui.components.PlayerTabOverlay.ScoreDisplayEntry.equals(java.lang.Object):boolean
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
            	at jadx.core.dex.nodes.ClassNode.load(ClassNode.java:415)
            	at jadx.core.ProcessClass.process(ProcessClass.java:67)
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:107)
            	at jadx.core.dex.nodes.ClassNode.decompile(ClassNode.java:383)
            	at jadx.core.dex.nodes.ClassNode.getCode(ClassNode.java:331)
            */
        public final boolean equals(java.lang.Object r4) {
            /*
                r3 = this;
                r0 = r3
                r1 = r4
                // decode failed: Can't encode constant CLASS as encoded value
                r2 = -1
            */
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.client.gui.components.PlayerTabOverlay.ScoreDisplayEntry.equals(java.lang.Object):boolean");
        }

        private ScoreDisplayEntry(Component name, int score, Component formattedScore, int scoreWidth) {
            this.name = name;
            this.score = score;
            this.formattedScore = formattedScore;
            this.scoreWidth = scoreWidth;
        }

        public Component name() {
            return this.name;
        }

        public int score() {
            return this.score;
        }

        public Component formattedScore() {
            return this.formattedScore;
        }

        public int scoreWidth() {
            return this.scoreWidth;
        }
    }

    @Override // net.minecraft.client.gui.components.Renderable
    public void extractRenderState(final GuiGraphicsExtractor graphics) {
        Scoreboard scoreboard = this.minecraft.level.getScoreboard();
        Objective displayObjective = scoreboard.getDisplayObjective(DisplaySlot.LIST);
        if (this.minecraft.options.keyPlayerList.isDown() && (!this.minecraft.isLocalServer() || this.minecraft.player.connection.getListedOnlinePlayers().size() > 1 || displayObjective != null)) {
            setVisible(true);
            graphics.nextStratum();
            extractContents(graphics, graphics.guiWidth(), scoreboard, displayObjective);
            return;
        }
        setVisible(false);
    }

    private void extractContents(final GuiGraphicsExtractor graphics, final int screenWidth, final Scoreboard scoreboard, final Objective displayObjective) {
        int widthForScore;
        List<PlayerInfo> playerInfos = getPlayerInfos();
        List<ScoreDisplayEntry> entriesToDisplay = new ArrayList<>(playerInfos.size());
        int spacerWidth = this.minecraft.font.width(" ");
        int maxNameWidth = 0;
        int maxScoreWidth = 0;
        for (PlayerInfo info : playerInfos) {
            Component playerName = getNameForDisplay(info);
            maxNameWidth = Math.max(maxNameWidth, this.minecraft.font.width(playerName));
            int playerScore = 0;
            Component formattedPlayerScore = null;
            int playerScoreWidth = 0;
            if (displayObjective != null) {
                ScoreHolder scoreHolder = ScoreHolder.fromGameProfile(info.getProfile());
                ReadOnlyScoreInfo scoreInfo = scoreboard.getPlayerScoreInfo(scoreHolder, displayObjective);
                if (scoreInfo != null) {
                    playerScore = scoreInfo.value();
                }
                if (displayObjective.getRenderType() != ObjectiveCriteria.RenderType.HEARTS) {
                    if (scoreInfo != null) {
                        NumberFormat objectiveDefaultFormat = displayObjective.numberFormatOrDefault(StyledFormat.PLAYER_LIST_DEFAULT);
                        formattedPlayerScore = scoreInfo.formatValue(objectiveDefaultFormat);
                        playerScoreWidth = this.minecraft.font.width(formattedPlayerScore);
                    }
                    maxScoreWidth = Math.max(maxScoreWidth, playerScoreWidth > 0 ? spacerWidth + playerScoreWidth : 0);
                }
            }
            entriesToDisplay.add(new ScoreDisplayEntry(playerName, playerScore, formattedPlayerScore, playerScoreWidth));
        }
        if (!this.healthStates.isEmpty()) {
            Set<UUID> playerIds = (Set) playerInfos.stream().map(player -> {
                return player.getProfile().id();
            }).collect(Collectors.toSet());
            this.healthStates.keySet().removeIf(id -> {
                return !playerIds.contains(id);
            });
        }
        int slots = playerInfos.size();
        int rows = slots;
        int cols = 1;
        while (rows > 20) {
            cols++;
            rows = ((slots + cols) - 1) / cols;
        }
        boolean showHead = this.minecraft.getConnection().onlineMode();
        if (displayObjective != null) {
            if (displayObjective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
                widthForScore = 90;
            } else {
                widthForScore = maxScoreWidth;
            }
        } else {
            widthForScore = 0;
        }
        int slotWidth = Math.min(cols * ((((showHead ? 9 : 0) + maxNameWidth) + widthForScore) + 13), screenWidth - 50) / cols;
        int xxo = (screenWidth / 2) - (((slotWidth * cols) + ((cols - 1) * 5)) / 2);
        int yyo = 10;
        int maxLineWidth = (slotWidth * cols) + ((cols - 1) * 5);
        List<FormattedCharSequence> headerLines = null;
        if (this.header != null) {
            headerLines = this.minecraft.font.split(this.header, screenWidth - 50);
            for (FormattedCharSequence line : headerLines) {
                maxLineWidth = Math.max(maxLineWidth, this.minecraft.font.width(line));
            }
        }
        List<FormattedCharSequence> footerLines = null;
        if (this.footer != null) {
            footerLines = this.minecraft.font.split(this.footer, screenWidth - 50);
            for (FormattedCharSequence line2 : footerLines) {
                maxLineWidth = Math.max(maxLineWidth, this.minecraft.font.width(line2));
            }
        }
        if (headerLines != null) {
            int size = headerLines.size();
            Objects.requireNonNull(this.minecraft.font);
            graphics.fill(((screenWidth / 2) - (maxLineWidth / 2)) - 1, 10 - 1, (screenWidth / 2) + (maxLineWidth / 2) + 1, 10 + (size * 9), ChunkSkyLightSources.NEGATIVE_INFINITY);
            for (FormattedCharSequence line3 : headerLines) {
                int lineWidth = this.minecraft.font.width(line3);
                graphics.text(this.minecraft.font, line3, (screenWidth / 2) - (lineWidth / 2), yyo, -1);
                Objects.requireNonNull(this.minecraft.font);
                yyo += 9;
            }
            yyo++;
        }
        graphics.fill(((screenWidth / 2) - (maxLineWidth / 2)) - 1, yyo - 1, (screenWidth / 2) + (maxLineWidth / 2) + 1, yyo + (rows * 9), ChunkSkyLightSources.NEGATIVE_INFINITY);
        int background = this.minecraft.options.getBackgroundColor(553648127);
        for (int i = 0; i < slots; i++) {
            int col = i / rows;
            int row = i % rows;
            int xo = xxo + (col * slotWidth) + (col * 5);
            int yo = yyo + (row * 9);
            graphics.fill(xo, yo, xo + slotWidth, yo + 8, background);
            if (i < playerInfos.size()) {
                PlayerInfo info2 = playerInfos.get(i);
                ScoreDisplayEntry displayInfo = entriesToDisplay.get(i);
                GameProfile profile = info2.getProfile();
                if (showHead) {
                    Player playerByUUID = this.minecraft.level.getPlayerByUUID(profile.id());
                    boolean flip = playerByUUID != null && AvatarRenderer.isPlayerUpsideDown(playerByUUID);
                    PlayerFaceExtractor.extractRenderState(graphics, info2.getSkin().body().texturePath(), xo, yo, 8, info2.showHat(), flip, -1);
                    xo += 9;
                }
                graphics.text(this.minecraft.font, displayInfo.name, xo, yo, info2.getGameMode() == GameType.SPECTATOR ? -1862270977 : -1);
                if (displayObjective != null && info2.getGameMode() != GameType.SPECTATOR) {
                    int left = xo + maxNameWidth + 1;
                    int right = left + widthForScore;
                    if (right - left > 5) {
                        extractTablistScore(displayObjective, yo, displayInfo, left, right, profile.id(), graphics);
                    }
                }
                extractPingIcon(graphics, slotWidth, xo - (showHead ? 9 : 0), yo, info2);
            }
        }
        if (footerLines != null) {
            int yyo2 = yyo + (rows * 9) + 1;
            int size2 = footerLines.size();
            Objects.requireNonNull(this.minecraft.font);
            graphics.fill(((screenWidth / 2) - (maxLineWidth / 2)) - 1, yyo2 - 1, (screenWidth / 2) + (maxLineWidth / 2) + 1, yyo2 + (size2 * 9), ChunkSkyLightSources.NEGATIVE_INFINITY);
            for (FormattedCharSequence line4 : footerLines) {
                int lineWidth2 = this.minecraft.font.width(line4);
                graphics.text(this.minecraft.font, line4, (screenWidth / 2) - (lineWidth2 / 2), yyo2, -1);
                Objects.requireNonNull(this.minecraft.font);
                yyo2 += 9;
            }
        }
    }

    protected void extractPingIcon(final GuiGraphicsExtractor graphics, final int slotWidth, final int xo, final int yo, final PlayerInfo info) {
        Identifier sprite;
        if (info.getLatency() < 0) {
            sprite = PING_UNKNOWN_SPRITE;
        } else if (info.getLatency() < 150) {
            sprite = PING_5_SPRITE;
        } else if (info.getLatency() < 300) {
            sprite = PING_4_SPRITE;
        } else if (info.getLatency() < 600) {
            sprite = PING_3_SPRITE;
        } else if (info.getLatency() < 1000) {
            sprite = PING_2_SPRITE;
        } else {
            sprite = PING_1_SPRITE;
        }
        graphics.blitSprite(GuiPipeline.TEXTURED, sprite, (xo + slotWidth) - 11, yo, 10, 8);
    }

    private void extractTablistScore(final Objective displayObjective, final int yo, final ScoreDisplayEntry entry, final int left, final int right, final UUID profileId, final GuiGraphicsExtractor graphics) {
        if (displayObjective.getRenderType() == ObjectiveCriteria.RenderType.HEARTS) {
            extractTablistHearts(yo, left, right, profileId, graphics, entry.score);
        } else if (entry.formattedScore != null) {
            graphics.text(this.minecraft.font, entry.formattedScore, right - entry.scoreWidth, yo, -1);
        }
    }

    private void extractTablistHearts(final int yo, final int left, final int right, final UUID profileId, final GuiGraphicsExtractor graphics, final int score) {
        Component text;
        HealthState health = this.healthStates.computeIfAbsent(profileId, id -> {
            return new HealthState(score);
        });
        health.update(score, this.hud.getGuiTicks());
        int fullHearts = Mth.positiveCeilDiv(Math.max(score, health.displayedValue()), 2);
        int heartsToRender = Math.max(score, Math.max(health.displayedValue(), 20)) / 2;
        boolean blink = health.isBlinking(this.hud.getGuiTicks());
        if (fullHearts <= 0) {
            return;
        }
        int widthPerHeart = Mth.floor(Math.min(((right - left) - 4) / heartsToRender, 9.0f));
        if (widthPerHeart <= 3) {
            float pct = Math.clamp(score / 20.0f, 0.0f, 1.0f);
            int color = (((int) ((1.0f - pct) * 255.0f)) << 16) | (((int) (pct * 255.0f)) << 8);
            float hearts = score / 2.0f;
            Component hpText = Component.translatable("multiplayer.player.list.hp", Float.valueOf(hearts));
            if (right - this.minecraft.font.width(hpText) >= left) {
                text = hpText;
            } else {
                text = Component.literal(Float.toString(hearts));
            }
            graphics.text(this.minecraft.font, text, ((right + left) - this.minecraft.font.width(text)) / 2, yo, ARGB.opaque(color));
            return;
        }
        Identifier sprite = blink ? HEART_CONTAINER_BLINKING_SPRITE : HEART_CONTAINER_SPRITE;
        for (int heart = fullHearts; heart < heartsToRender; heart++) {
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, left + (heart * widthPerHeart), yo, 9, 9);
        }
        int heart2 = 0;
        while (heart2 < fullHearts) {
            graphics.blitSprite(GuiPipeline.TEXTURED, sprite, left + (heart2 * widthPerHeart), yo, 9, 9);
            if (blink) {
                if ((heart2 * 2) + 1 < health.displayedValue()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, HEART_FULL_BLINKING_SPRITE, left + (heart2 * widthPerHeart), yo, 9, 9);
                }
                if ((heart2 * 2) + 1 == health.displayedValue()) {
                    graphics.blitSprite(GuiPipeline.TEXTURED, HEART_HALF_BLINKING_SPRITE, left + (heart2 * widthPerHeart), yo, 9, 9);
                }
            }
            if ((heart2 * 2) + 1 < score) {
                graphics.blitSprite(GuiPipeline.TEXTURED, heart2 >= 10 ? HEART_ABSORBING_FULL_BLINKING_SPRITE : HEART_FULL_SPRITE, left + (heart2 * widthPerHeart), yo, 9, 9);
            }
            if ((heart2 * 2) + 1 == score) {
                graphics.blitSprite(GuiPipeline.TEXTURED, heart2 >= 10 ? HEART_ABSORBING_HALF_BLINKING_SPRITE : HEART_HALF_SPRITE, left + (heart2 * widthPerHeart), yo, 9, 9);
            }
            heart2++;
        }
    }

    public void setFooter(final Component footer) {
        this.footer = footer;
    }

    public void setHeader(final Component header) {
        this.header = header;
    }

    public void reset() {
        this.header = null;
        this.footer = null;
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/gui/components/PlayerTabOverlay$HealthState.class */
    public static class HealthState {
        private static final long DISPLAY_UPDATE_DELAY = 20;
        private static final long DECREASE_BLINK_DURATION = 20;
        private static final long INCREASE_BLINK_DURATION = 10;
        private int lastValue;
        private int displayedValue;
        private long lastUpdateTick;
        private long blinkUntilTick;

        public HealthState(final int value) {
            this.displayedValue = value;
            this.lastValue = value;
        }

        public void update(final int value, final long tick) {
            if (value != this.lastValue) {
                long blinkDuration = value < this.lastValue ? 20L : INCREASE_BLINK_DURATION;
                this.blinkUntilTick = tick + blinkDuration;
                this.lastValue = value;
                this.lastUpdateTick = tick;
            }
            if (tick - this.lastUpdateTick > 20) {
                this.displayedValue = value;
            }
        }

        public int displayedValue() {
            return this.displayedValue;
        }

        public boolean isBlinking(final long tick) {
            return this.blinkUntilTick > tick && (this.blinkUntilTick - tick) % 6 >= 3;
        }
    }
}
