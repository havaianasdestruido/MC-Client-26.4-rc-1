package net.minecraft.server.level;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundGameEventPacket;
import net.minecraft.network.protocol.game.ServerboundPlayerActionPacket;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;

/* loaded from: client (1).jar:net/minecraft/server/level/DemoMode.class */
public class DemoMode extends ServerPlayerGameMode {
    public static final int DEMO_DAYS = 5;
    public static final int TOTAL_PLAY_TICKS = 120500;
    private boolean displayedIntro;
    private boolean demoHasEnded;
    private int demoEndedReminder;
    private int gameModeTicks;

    public DemoMode(final ServerPlayer player) {
        super(player);
    }

    @Override // net.minecraft.server.level.ServerPlayerGameMode
    public void tick() {
        super.tick();
        this.gameModeTicks++;
        long time = this.level.getGameTime();
        long day = (time / 24000) + 1;
        if (!this.displayedIntro && this.gameModeTicks > 20) {
            this.displayedIntro = true;
            this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 0.0f));
        }
        this.demoHasEnded = time > 120500;
        if (this.demoHasEnded) {
            this.demoEndedReminder++;
        }
        if (time % 24000 == 500) {
            if (day <= 6) {
                if (day == 6) {
                    this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 104.0f));
                } else {
                    this.player.sendSystemMessage(Component.translatable("demo.day." + day));
                }
            }
        } else if (day == 1) {
            if (time == 100) {
                this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 101.0f));
            } else if (time == 175) {
                this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 102.0f));
            } else if (time == 250) {
                this.player.connection.send(new ClientboundGameEventPacket(ClientboundGameEventPacket.DEMO_EVENT, 103.0f));
            }
        } else if (day == 5 && time % 24000 == 22000) {
            this.player.sendSystemMessage(Component.translatable("demo.day.warning"));
        }
    }

    private void outputDemoReminder() {
        if (this.demoEndedReminder > 100) {
            this.player.sendSystemMessage(Component.translatable("demo.reminder"));
            this.demoEndedReminder = 0;
        }
    }

    @Override // net.minecraft.server.level.ServerPlayerGameMode
    public void handleBlockBreakAction(final BlockPos pos, final ServerboundPlayerActionPacket.Action action, final Direction direction, final int maxY, final int sequence) {
        if (this.demoHasEnded) {
            outputDemoReminder();
        } else {
            super.handleBlockBreakAction(pos, action, direction, maxY, sequence);
        }
    }

    @Override // net.minecraft.server.level.ServerPlayerGameMode
    public InteractionResult useItem(final ServerPlayer player, final Level level, final ItemStack itemStack, final InteractionHand hand) {
        if (this.demoHasEnded) {
            outputDemoReminder();
            return InteractionResult.PASS;
        }
        return super.useItem(player, level, itemStack, hand);
    }

    @Override // net.minecraft.server.level.ServerPlayerGameMode
    public InteractionResult useItemOn(final ServerPlayer player, final Level level, final ItemStack itemStack, final InteractionHand hand, final BlockHitResult hitResult) {
        if (this.demoHasEnded) {
            outputDemoReminder();
            return InteractionResult.PASS;
        }
        return super.useItemOn(player, level, itemStack, hand, hitResult);
    }
}
