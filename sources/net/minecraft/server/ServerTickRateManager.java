package net.minecraft.server;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTickingStatePacket;
import net.minecraft.network.protocol.game.ClientboundTickingStepPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.TimeUtil;
import net.minecraft.world.TickRateManager;

/* loaded from: client (1).jar:net/minecraft/server/ServerTickRateManager.class */
public class ServerTickRateManager extends TickRateManager {
    private long remainingSprintTicks = 0;
    private long sprintTickStartTime = 0;
    private long sprintTimeSpend = 0;
    private long scheduledCurrentSprintTicks = 0;
    private boolean previousIsFrozen = false;
    private final MinecraftServer server;

    public ServerTickRateManager(final MinecraftServer server) {
        this.server = server;
    }

    public boolean isSprinting() {
        return this.scheduledCurrentSprintTicks > 0;
    }

    @Override // net.minecraft.world.TickRateManager
    public void setFrozen(final boolean frozen) {
        super.setFrozen(frozen);
        updateStateToClients();
    }

    private void updateStateToClients() {
        this.server.getPlayerList().broadcastAll(ClientboundTickingStatePacket.from(this));
    }

    private void updateStepTicks() {
        this.server.getPlayerList().broadcastAll(ClientboundTickingStepPacket.from(this));
    }

    public boolean stepGameIfPaused(final int ticks) {
        if (!isFrozen()) {
            return false;
        }
        this.frozenTicksToRun = ticks;
        updateStepTicks();
        return true;
    }

    public boolean stopStepping() {
        if (this.frozenTicksToRun > 0) {
            this.frozenTicksToRun = 0;
            updateStepTicks();
            return true;
        }
        return false;
    }

    public boolean stopSprinting(final CommandSourceStack source) {
        if (this.remainingSprintTicks > 0) {
            finishTickSprint(source);
            return true;
        }
        return false;
    }

    public boolean requestGameToSprint(final int time) {
        boolean interrupted = this.remainingSprintTicks > 0;
        this.sprintTimeSpend = 0L;
        this.scheduledCurrentSprintTicks = time;
        this.remainingSprintTicks = time;
        this.previousIsFrozen = isFrozen();
        setFrozen(false);
        return interrupted;
    }

    private void finishTickSprint(final CommandSourceStack source) {
        long completedTicks = this.scheduledCurrentSprintTicks - this.remainingSprintTicks;
        double millisecondsToComplete = Math.max(1.0d, this.sprintTimeSpend) / TimeUtil.NANOSECONDS_PER_MILLISECOND;
        int ticksPerSecond = (int) ((TimeUtil.MILLISECONDS_PER_SECOND * completedTicks) / millisecondsToComplete);
        Locale locale = Locale.ROOT;
        Object[] objArr = new Object[1];
        objArr[0] = Double.valueOf(completedTicks == 0 ? millisecondsPerTick() : millisecondsToComplete / completedTicks);
        String millisecondsPerTick = String.format(locale, "%.2f", objArr);
        this.scheduledCurrentSprintTicks = 0L;
        this.sprintTimeSpend = 0L;
        Supplier<Component> message = () -> {
            return Component.translatable("commands.tick.sprint.report", Integer.valueOf(ticksPerSecond), millisecondsPerTick);
        };
        if (source == null) {
            CommandSourceStack.sendSuccessAsServer(this.server, message, true);
        } else {
            source.sendSuccess(message, true);
        }
        this.remainingSprintTicks = 0L;
        setFrozen(this.previousIsFrozen);
        this.server.onTickRateChanged();
    }

    public boolean checkShouldSprintThisTick() {
        if (!this.runGameElements) {
            return false;
        }
        if (this.remainingSprintTicks > 0) {
            this.sprintTickStartTime = System.nanoTime();
            this.remainingSprintTicks--;
            return true;
        }
        finishTickSprint(null);
        return false;
    }

    public void endTickWork() {
        this.sprintTimeSpend += System.nanoTime() - this.sprintTickStartTime;
    }

    @Override // net.minecraft.world.TickRateManager
    public void setTickRate(final float rate) {
        super.setTickRate(rate);
        this.server.onTickRateChanged();
        updateStateToClients();
    }

    public void updateJoiningPlayer(final ServerPlayer player) {
        player.connection.send(ClientboundTickingStatePacket.from(this));
        player.connection.send(ClientboundTickingStepPacket.from(this));
    }
}
