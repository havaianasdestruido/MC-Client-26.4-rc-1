package net.minecraft.world.level.block.state;

import com.mojang.logging.LogUtils;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.core.Holder;
import net.minecraft.util.crypto.SigningCryptoUtils;
import net.minecraft.world.level.block.Block;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/world/level/block/state/SolidDebugger.class */
public class SolidDebugger {
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final ScopedValue<SolidDebugger> STATUS = ScopedValue.newInstance();
    private final Map<Holder<Block>, Reason> reasonByBlock = new LinkedHashMap();

    public static boolean logAndGet(final Holder<Block> block, final Reason reason) {
        Reason existingReason;
        if (STATUS.isBound() && (existingReason = ((SolidDebugger) STATUS.get()).reasonByBlock.putIfAbsent(block, reason)) != null && existingReason.causesSolid != reason.causesSolid) {
            LOGGER.debug("Block {} has multiple values for solid. Existing: {} ({}) New: {} ({})", new Object[]{block, Boolean.valueOf(existingReason.causesSolid), existingReason.message, Boolean.valueOf(reason.causesSolid), reason.message});
        }
        return reason.causesSolid;
    }

    public void dump() {
        Map<Reason, List<Holder<Block>>> blocksByReason = (Map) this.reasonByBlock.entrySet().stream().collect(Collectors.groupingBy((v0) -> {
            return v0.getValue();
        }, Collectors.mapping((v0) -> {
            return v0.getKey();
        }, Collectors.toList())));
        blocksByReason.forEach(reason, blocks -> {
            if (!blocks.isEmpty()) {
                String blockNames = (String) blocks.stream().map(b -> {
                    return "\t" + b.getRegisteredName();
                }).collect(Collectors.joining(SigningCryptoUtils.MIME_LINE_SEPARATOR));
                Logger logger = LOGGER;
                Object[] objArr = new Object[3];
                objArr[0] = reason.causesSolid ? "solid" : "not solid";
                objArr[1] = reason.message;
                objArr[2] = blockNames;
                logger.debug("The following blocks are {} because: {}:\n {}", objArr);
            }
        });
    }

    public static void runAndDump(final Runnable task) {
        if (SharedConstants.DEBUG_CALCULATE_SOLID) {
            SolidDebugger solidDebugger = new SolidDebugger();
            ScopedValue.where(STATUS, solidDebugger).run(task);
            solidDebugger.dump();
            return;
        }
        task.run();
    }

    /* loaded from: client (1).jar:net/minecraft/world/level/block/state/SolidDebugger$Reason.class */
    public enum Reason {
        FORCE_SOLID_ON(true, "forceSolidOn called on properties"),
        LARGE_ENOUGH_COLLISION_SHAPE(true, "collision shape bounds size is large enough"),
        HIGH_ENOUGH_COLLISION_SHAPE(true, "collision shape bounds are higher than 1"),
        FORCE_SOLID_OFF(false, "forceSolidOff called on properties"),
        NULL_CACHE(false, "cache is null"),
        EMPTY_COLLISION_SHAPE(false, "collision shape is empty"),
        FALLTHROUGH(false, "fallthrough");
        
        private final boolean causesSolid;
        private final String message;

        Reason(final boolean causesSolid, final String message) {
            this.causesSolid = causesSolid;
            this.message = message;
        }
    }
}
