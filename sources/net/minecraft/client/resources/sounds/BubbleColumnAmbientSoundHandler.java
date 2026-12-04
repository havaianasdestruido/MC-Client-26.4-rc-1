package net.minecraft.client.resources.sounds;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BubbleColumnBlock;
import net.minecraft.world.level.block.state.BlockState;

/* loaded from: client (1).jar:net/minecraft/client/resources/sounds/BubbleColumnAmbientSoundHandler.class */
public class BubbleColumnAmbientSoundHandler implements AmbientSoundHandler {
    private final LocalPlayer player;
    private boolean wasInBubbleColumn;
    private boolean firstTick = true;

    public BubbleColumnAmbientSoundHandler(final LocalPlayer player) {
        this.player = player;
    }

    @Override // net.minecraft.client.resources.sounds.AmbientSoundHandler
    public void tick() {
        Level level = this.player.level();
        BlockState state = level.getBlockStatesIfLoaded(this.player.getBoundingBox().inflate(RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE, -0.4000000059604645d, RenderSystem.DEFAULT_DEPTH_CLEAR_VALUE).deflate(1.0E-6d)).filter(s -> {
            return s.is((BlockState) Blocks.BUBBLE_COLUMN);
        }).findFirst().orElse(null);
        if (state != null) {
            if (!this.wasInBubbleColumn && !this.firstTick && state.is((BlockState) Blocks.BUBBLE_COLUMN) && !this.player.isSpectator()) {
                boolean dragDown = ((Boolean) state.getValue(BubbleColumnBlock.DRAG_DOWN)).booleanValue();
                if (dragDown) {
                    this.player.playSound(SoundEvents.BUBBLE_COLUMN_WHIRLPOOL_INSIDE, 1.0f, 1.0f);
                } else {
                    this.player.playSound(SoundEvents.BUBBLE_COLUMN_UPWARDS_INSIDE, 1.0f, 1.0f);
                }
            }
            this.wasInBubbleColumn = true;
        } else {
            this.wasInBubbleColumn = false;
        }
        this.firstTick = false;
    }
}
