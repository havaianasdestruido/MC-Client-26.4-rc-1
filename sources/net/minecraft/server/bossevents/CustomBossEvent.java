package net.minecraft.server.bossevents;

import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.UUIDUtil;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.BossEvent;

/* loaded from: client (1).jar:net/minecraft/server/bossevents/CustomBossEvent.class */
public class CustomBossEvent extends ServerBossEvent {
    private static final int DEFAULT_MAX = 100;
    private final Identifier customId;
    private final Set<UUID> players;
    private int value;
    private int max;
    private final Runnable dirtyCallback;

    public CustomBossEvent(final UUID id, final Identifier customId, final Component name, final Runnable dirtyCallback) {
        super(id, name, BossEvent.BossBarColor.WHITE, BossEvent.BossBarOverlay.PROGRESS);
        this.players = new HashSet();
        this.max = 100;
        this.dirtyCallback = dirtyCallback;
        this.customId = customId;
        setProgress(0.0f);
    }

    public Identifier customId() {
        return this.customId;
    }

    @Override // net.minecraft.server.level.ServerBossEvent
    public void addPlayer(final ServerPlayer player) {
        super.addPlayer(player);
        if (this.players.add(player.getUUID())) {
            setDirty();
        }
    }

    @Override // net.minecraft.server.level.ServerBossEvent
    public void removePlayer(final ServerPlayer player) {
        super.removePlayer(player);
        if (this.players.remove(player.getUUID())) {
            setDirty();
        }
    }

    @Override // net.minecraft.server.level.ServerBossEvent
    public void removeAllPlayers() {
        super.removeAllPlayers();
        if (!this.players.isEmpty()) {
            this.players.clear();
            setDirty();
        }
    }

    public int value() {
        return this.value;
    }

    public int max() {
        return this.max;
    }

    public void setValue(final int value) {
        this.value = value;
        setProgress(Math.clamp(value / this.max, 0.0f, 1.0f));
        setDirty();
    }

    public void setMax(final int max) {
        this.max = max;
        setProgress(Math.clamp(this.value / max, 0.0f, 1.0f));
        setDirty();
    }

    public final Component getDisplayName() {
        return ComponentUtils.wrapInSquareBrackets(getName()).withStyle(s -> {
            return s.withColor(getColor().getFormatting()).withHoverEvent(new HoverEvent.ShowText(Component.literal(customId().toString()))).withInsertion(customId().toString());
        });
    }

    public boolean setPlayers(final Collection<ServerPlayer> players) {
        Set<UUID> toRemove = new HashSet<>();
        Set<ServerPlayer> toAdd = new HashSet<>();
        for (UUID uuid : this.players) {
            boolean found = false;
            Iterator<ServerPlayer> it = players.iterator();
            while (true) {
                if (!it.hasNext()) {
                    break;
                }
                if (it.next().getUUID().equals(uuid)) {
                    found = true;
                    break;
                }
            }
            if (!found) {
                toRemove.add(uuid);
            }
        }
        for (ServerPlayer player : players) {
            boolean found2 = false;
            Iterator<UUID> it2 = this.players.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                if (player.getUUID().equals(it2.next())) {
                    found2 = true;
                    break;
                }
            }
            if (!found2) {
                toAdd.add(player);
            }
        }
        for (UUID uuid2 : toRemove) {
            Iterator<ServerPlayer> it3 = getPlayers().iterator();
            while (true) {
                if (it3.hasNext()) {
                    ServerPlayer player2 = it3.next();
                    if (player2.getUUID().equals(uuid2)) {
                        removePlayer(player2);
                        break;
                    }
                }
            }
            this.players.remove(uuid2);
        }
        for (ServerPlayer player3 : toAdd) {
            addPlayer(player3);
        }
        boolean playersChanged = (toRemove.isEmpty() && toAdd.isEmpty()) ? false : true;
        if (playersChanged) {
            setDirty();
        }
        return playersChanged;
    }

    public static CustomBossEvent load(final UUID id, final Identifier customId, final Packed packed, final Runnable setDirty) {
        CustomBossEvent event = new CustomBossEvent(id, customId, packed.name, setDirty);
        event.setVisible(packed.visible);
        event.setValue(packed.value);
        event.setMax(packed.max);
        event.setColor(packed.color);
        event.setOverlay(packed.overlay);
        event.setDarkenScreen(packed.darkenScreen);
        event.setPlayBossMusic(packed.playBossMusic);
        event.setCreateWorldFog(packed.createWorldFog);
        event.players.addAll(packed.players);
        return event;
    }

    public Packed pack() {
        return new Packed(getName(), isVisible(), value(), max(), getColor(), getOverlay(), shouldDarkenScreen(), shouldPlayBossMusic(), shouldCreateWorldFog(), Set.copyOf(this.players));
    }

    public void onPlayerConnect(final ServerPlayer player) {
        if (this.players.contains(player.getUUID())) {
            addPlayer(player);
        }
    }

    public void onPlayerDisconnect(final ServerPlayer player) {
        super.removePlayer(player);
    }

    @Override // net.minecraft.server.level.ServerBossEvent
    public void setDirty() {
        this.dirtyCallback.run();
    }

    /* loaded from: client (1).jar:net/minecraft/server/bossevents/CustomBossEvent$Packed.class */
    public static final class Packed extends Record {
        private final Component name;
        private final boolean visible;
        private final int value;
        private final int max;
        private final BossEvent.BossBarColor color;
        private final BossEvent.BossBarOverlay overlay;
        private final boolean darkenScreen;
        private final boolean playBossMusic;
        private final boolean createWorldFog;
        private final Set<UUID> players;
        public static final Codec<Packed> CODEC = RecordCodecBuilder.create(i -> {
            return i.group(ComponentSerialization.CODEC.fieldOf(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG).forGetter((v0) -> {
                return v0.name();
            }), Codec.BOOL.optionalFieldOf("Visible", false).forGetter((v0) -> {
                return v0.visible();
            }), Codec.INT.optionalFieldOf("Value", 0).forGetter((v0) -> {
                return v0.value();
            }), Codec.INT.optionalFieldOf("Max", 100).forGetter((v0) -> {
                return v0.max();
            }), BossEvent.BossBarColor.CODEC.optionalFieldOf(DefaultVertexFormat.COLOR_SEMANTIC_NAME, BossEvent.BossBarColor.WHITE).forGetter((v0) -> {
                return v0.color();
            }), BossEvent.BossBarOverlay.CODEC.optionalFieldOf("Overlay", BossEvent.BossBarOverlay.PROGRESS).forGetter((v0) -> {
                return v0.overlay();
            }), Codec.BOOL.optionalFieldOf("DarkenScreen", false).forGetter((v0) -> {
                return v0.darkenScreen();
            }), Codec.BOOL.optionalFieldOf("PlayBossMusic", false).forGetter((v0) -> {
                return v0.playBossMusic();
            }), Codec.BOOL.optionalFieldOf("CreateWorldFog", false).forGetter((v0) -> {
                return v0.createWorldFog();
            }), UUIDUtil.CODEC_SET.optionalFieldOf("Players", Set.of()).forGetter((v0) -> {
                return v0.players();
            })).apply(i, (v1, v2, v3, v4, v5, v6, v7, v8, v9, v10) -> {
                return new Packed(v1, v2, v3, v4, v5, v6, v7, v8, v9, v10);
            });
        });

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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.bossevents.CustomBossEvent.Packed.toString():java.lang.String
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.bossevents.CustomBossEvent.Packed.toString():java.lang.String");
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
        /*  JADX ERROR: Failed to decode insn: 0x0001: INVOKE_CUSTOM, method: net.minecraft.server.bossevents.CustomBossEvent.Packed.hashCode():int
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.bossevents.CustomBossEvent.Packed.hashCode():int");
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
        /*  JADX ERROR: Failed to decode insn: 0x0002: INVOKE_CUSTOM, method: net.minecraft.server.bossevents.CustomBossEvent.Packed.equals(java.lang.Object):boolean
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
            	at jadx.core.ProcessClass.generateCode(ProcessClass.java:115)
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
            throw new UnsupportedOperationException("Method not decompiled: net.minecraft.server.bossevents.CustomBossEvent.Packed.equals(java.lang.Object):boolean");
        }

        public Packed(Component name, boolean visible, int value, int max, BossEvent.BossBarColor color, BossEvent.BossBarOverlay overlay, boolean darkenScreen, boolean playBossMusic, boolean createWorldFog, Set<UUID> players) {
            this.name = name;
            this.visible = visible;
            this.value = value;
            this.max = max;
            this.color = color;
            this.overlay = overlay;
            this.darkenScreen = darkenScreen;
            this.playBossMusic = playBossMusic;
            this.createWorldFog = createWorldFog;
            this.players = players;
        }

        public Component name() {
            return this.name;
        }

        public boolean visible() {
            return this.visible;
        }

        public int value() {
            return this.value;
        }

        public int max() {
            return this.max;
        }

        public BossEvent.BossBarColor color() {
            return this.color;
        }

        public BossEvent.BossBarOverlay overlay() {
            return this.overlay;
        }

        public boolean darkenScreen() {
            return this.darkenScreen;
        }

        public boolean playBossMusic() {
            return this.playBossMusic;
        }

        public boolean createWorldFog() {
            return this.createWorldFog;
        }

        public Set<UUID> players() {
            return this.players;
        }
    }
}
