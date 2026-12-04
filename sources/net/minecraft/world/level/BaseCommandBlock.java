package net.minecraft.world.level;

import java.time.ZonedDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.Objects;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.renderer.item.properties.select.LocalTime;
import net.minecraft.commands.CommandSource;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.StringUtil;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/* loaded from: client (1).jar:net/minecraft/world/level/BaseCommandBlock.class */
public abstract class BaseCommandBlock {
    private static final Component DEFAULT_NAME = Component.literal("@");
    private static final int NO_LAST_EXECUTION = -1;
    private int successCount;
    private Component lastOutput;
    private Component customName;
    private long lastExecution = -1;
    private boolean updateLastExecution = true;
    private boolean trackOutput = true;
    private String command = LocalTime.ROOT_LOCALE;

    public abstract void onUpdated(ServerLevel level);

    public abstract CommandSourceStack createCommandSourceStack(ServerLevel level, CommandSource source);

    public abstract boolean isValid();

    public int getSuccessCount() {
        return this.successCount;
    }

    public void setSuccessCount(final int successCount) {
        this.successCount = successCount;
    }

    public Component getLastOutput() {
        return this.lastOutput == null ? CommonComponents.EMPTY : this.lastOutput;
    }

    public void save(final ValueOutput output) {
        output.putString("Command", this.command);
        output.putInt("SuccessCount", this.successCount);
        output.storeNullable(Entity.TAG_CUSTOM_NAME, ComponentSerialization.CODEC, this.customName);
        output.putBoolean("TrackOutput", this.trackOutput);
        if (this.trackOutput) {
            output.storeNullable("LastOutput", ComponentSerialization.CODEC, this.lastOutput);
        }
        output.putBoolean("UpdateLastExecution", this.updateLastExecution);
        if (this.updateLastExecution && this.lastExecution != -1) {
            output.putLong("LastExecution", this.lastExecution);
        }
    }

    public void load(final ValueInput input) {
        this.command = input.getStringOr("Command", LocalTime.ROOT_LOCALE);
        this.successCount = input.getIntOr("SuccessCount", 0);
        setCustomName(BlockEntity.parseCustomNameSafe(input, Entity.TAG_CUSTOM_NAME));
        this.trackOutput = input.getBooleanOr("TrackOutput", true);
        if (this.trackOutput) {
            this.lastOutput = BlockEntity.parseCustomNameSafe(input, "LastOutput");
        } else {
            this.lastOutput = null;
        }
        this.updateLastExecution = input.getBooleanOr("UpdateLastExecution", true);
        if (this.updateLastExecution) {
            this.lastExecution = input.getLongOr("LastExecution", -1L);
        } else {
            this.lastExecution = -1L;
        }
    }

    public void setCommand(final String command) {
        this.command = command;
        this.successCount = 0;
    }

    public String getCommand() {
        return this.command;
    }

    public boolean performCommand(final ServerLevel level) {
        if (level.getGameTime() == this.lastExecution) {
            return false;
        }
        if ("Searge".equalsIgnoreCase(this.command)) {
            this.lastOutput = Component.literal("#itzlipofutzli");
            this.successCount = 1;
            return true;
        }
        this.successCount = 0;
        if (level.isCommandBlockEnabled() && !StringUtil.isNullOrEmpty(this.command)) {
            try {
                this.lastOutput = null;
                CloseableCommandBlockSource commandSource = createSource(level);
                CommandSource effectiveCommandSource = (CommandSource) Objects.requireNonNullElse(commandSource, CommandSource.NULL);
                CommandSourceStack commandSourceStack = createCommandSourceStack(level, effectiveCommandSource).withCallback(success, result -> {
                    if (success) {
                        this.successCount++;
                    }
                });
                level.getServer().getCommands().performPrefixedCommand(commandSourceStack, this.command);
                if (commandSource != null) {
                    commandSource.close();
                }
            } catch (Throwable t) {
                CrashReport report = CrashReport.forThrowable(t, "Executing command block");
                CrashReportCategory category = report.addCategory("Command to be executed");
                category.setDetail("Command", this::getCommand);
                category.setDetail(NbtUtils.LEGACY_BLOCK_STATE_ID_TAG, () -> {
                    return getName().getString();
                });
                throw new ReportedException(report);
            }
        }
        if (this.updateLastExecution) {
            this.lastExecution = level.getGameTime();
            return true;
        }
        this.lastExecution = -1L;
        return true;
    }

    private CloseableCommandBlockSource createSource(final ServerLevel level) {
        if (this.trackOutput) {
            return new CloseableCommandBlockSource(this, level);
        }
        return null;
    }

    public Component getName() {
        return this.customName != null ? this.customName : DEFAULT_NAME;
    }

    public Component getCustomName() {
        return this.customName;
    }

    public void setCustomName(final Component name) {
        this.customName = name;
    }

    public void setLastOutput(final Component lastOutput) {
        this.lastOutput = lastOutput;
    }

    public void setTrackOutput(final boolean trackOutput) {
        this.trackOutput = trackOutput;
    }

    public boolean isTrackOutput() {
        return this.trackOutput;
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/world/level/BaseCommandBlock$CloseableCommandBlockSource.class */
    public class CloseableCommandBlockSource implements CommandSource, AutoCloseable {
        private final ServerLevel level;
        private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("HH:mm:ss", Locale.ROOT);
        private boolean closed;
        final /* synthetic */ BaseCommandBlock this$0;

        protected CloseableCommandBlockSource(final BaseCommandBlock this$0, final ServerLevel level) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.level = level;
        }

        @Override // net.minecraft.commands.CommandSource
        public boolean acceptsSuccess() {
            return !this.closed && ((Boolean) this.level.getGameRules().get(GameRules.SEND_COMMAND_FEEDBACK)).booleanValue();
        }

        @Override // net.minecraft.commands.CommandSource
        public boolean acceptsFailure() {
            return !this.closed;
        }

        @Override // net.minecraft.commands.CommandSource
        public boolean shouldInformAdmins() {
            return !this.closed && ((Boolean) this.level.getGameRules().get(GameRules.COMMAND_BLOCK_OUTPUT)).booleanValue();
        }

        @Override // net.minecraft.commands.CommandSource
        public void sendSystemMessage(final Component message) {
            if (!this.closed) {
                this.this$0.lastOutput = Component.literal("[" + TIME_FORMAT.format(ZonedDateTime.now()) + "] ").append(message);
                this.this$0.onUpdated(this.level);
            }
        }

        @Override // java.lang.AutoCloseable
        public void close() throws Exception {
            this.closed = true;
        }
    }
}
