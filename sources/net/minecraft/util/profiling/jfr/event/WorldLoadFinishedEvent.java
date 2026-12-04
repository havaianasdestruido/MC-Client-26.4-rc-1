package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Category;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.StackTrace;
import net.minecraft.util.profiling.jfr.JfrProfiler;

@Category({JfrProfiler.ROOT_CATEGORY, JfrProfiler.WORLD_GEN_CATEGORY})
@Label("Create/Load World")
@StackTrace(false)
@Name(WorldLoadFinishedEvent.EVENT_NAME)
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/WorldLoadFinishedEvent.class */
public class WorldLoadFinishedEvent extends Event {
    public static final String EVENT_NAME = "minecraft.LoadWorld";
    public static final EventType TYPE = EventType.getEventType(WorldLoadFinishedEvent.class);
}
