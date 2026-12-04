package net.minecraft.world;

import com.mojang.serialization.Codec;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.util.StringRepresentable;

/* loaded from: client (1).jar:net/minecraft/world/BossEvent.class */
public abstract class BossEvent {
    private final UUID id;
    protected Component name;
    protected float progress = 1.0f;
    protected BossBarColor color;
    protected BossBarOverlay overlay;
    protected boolean darkenScreen;
    protected boolean playBossMusic;
    protected boolean createWorldFog;

    public BossEvent(final UUID id, final Component name, final BossBarColor color, final BossBarOverlay overlay) {
        this.id = id;
        this.name = name;
        this.color = color;
        this.overlay = overlay;
    }

    public UUID getId() {
        return this.id;
    }

    public Component getName() {
        return this.name;
    }

    public void setName(final Component name) {
        this.name = name;
    }

    public float getProgress() {
        return this.progress;
    }

    public void setProgress(final float progress) {
        this.progress = progress;
    }

    public BossBarColor getColor() {
        return this.color;
    }

    public void setColor(final BossBarColor color) {
        this.color = color;
    }

    public BossBarOverlay getOverlay() {
        return this.overlay;
    }

    public void setOverlay(final BossBarOverlay overlay) {
        this.overlay = overlay;
    }

    public boolean shouldDarkenScreen() {
        return this.darkenScreen;
    }

    public BossEvent setDarkenScreen(final boolean darkenScreen) {
        this.darkenScreen = darkenScreen;
        return this;
    }

    public boolean shouldPlayBossMusic() {
        return this.playBossMusic;
    }

    public BossEvent setPlayBossMusic(final boolean playBossMusic) {
        this.playBossMusic = playBossMusic;
        return this;
    }

    public BossEvent setCreateWorldFog(final boolean createWorldFog) {
        this.createWorldFog = createWorldFog;
        return this;
    }

    public boolean shouldCreateWorldFog() {
        return this.createWorldFog;
    }

    /* loaded from: client (1).jar:net/minecraft/world/BossEvent$BossBarColor.class */
    public enum BossBarColor implements StringRepresentable {
        PINK("pink", ChatFormatting.RED),
        BLUE("blue", ChatFormatting.BLUE),
        RED("red", ChatFormatting.DARK_RED),
        GREEN("green", ChatFormatting.GREEN),
        YELLOW("yellow", ChatFormatting.YELLOW),
        PURPLE("purple", ChatFormatting.DARK_BLUE),
        WHITE("white", ChatFormatting.WHITE);
        
        public static final Codec<BossBarColor> CODEC = StringRepresentable.fromEnum(BossBarColor::values);
        private final String name;
        private final ChatFormatting formatting;

        BossBarColor(final String name, final ChatFormatting formatting) {
            this.name = name;
            this.formatting = formatting;
        }

        public ChatFormatting getFormatting() {
            return this.formatting;
        }

        public String getName() {
            return this.name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }

    /* loaded from: client (1).jar:net/minecraft/world/BossEvent$BossBarOverlay.class */
    public enum BossBarOverlay implements StringRepresentable {
        PROGRESS("progress"),
        NOTCHED_6("notched_6"),
        NOTCHED_10("notched_10"),
        NOTCHED_12("notched_12"),
        NOTCHED_20("notched_20");
        
        public static final Codec<BossBarOverlay> CODEC = StringRepresentable.fromEnum(BossBarOverlay::values);
        private final String name;

        BossBarOverlay(final String name) {
            this.name = name;
        }

        public String getName() {
            return this.name;
        }

        @Override // net.minecraft.util.StringRepresentable
        public String getSerializedName() {
            return this.name;
        }
    }
}
