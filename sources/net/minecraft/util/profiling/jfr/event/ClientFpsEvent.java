package net.minecraft.util.profiling.jfr.event;

import jdk.jfr.Category;
import jdk.jfr.Event;
import jdk.jfr.EventType;
import jdk.jfr.Label;
import jdk.jfr.Name;
import jdk.jfr.Period;
import jdk.jfr.StackTrace;
import net.minecraft.util.profiling.jfr.JfrProfiler;

@Category({JfrProfiler.ROOT_CATEGORY, JfrProfiler.TICK_CATEGORY})
@Period("1 s")
@Label("Client fps")
@StackTrace(false)
@Name(ClientFpsEvent.EVENT_NAME)
/* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/ClientFpsEvent.class */
public class ClientFpsEvent extends Event {
    public static final String EVENT_NAME = "minecraft.ClientFps";
    public static final EventType TYPE = EventType.getEventType(ClientFpsEvent.class);
    @Name(Fields.FPS)
    @Label("Client fps")
    public final int fps;

    public ClientFpsEvent(final int fps) {
        this.fps = fps;
    }

    /* loaded from: client (1).jar:net/minecraft/util/profiling/jfr/event/ClientFpsEvent$Fields.class */
    public static class Fields {
        public static final String FPS = "fps";

        private Fields() {
        }
    }
}
