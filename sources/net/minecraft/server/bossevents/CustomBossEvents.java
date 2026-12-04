package net.minecraft.server.bossevents;

import com.mojang.serialization.Codec;
import java.util.Collection;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.bossevents.CustomBossEvent;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.Util;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/* loaded from: client (1).jar:net/minecraft/server/bossevents/CustomBossEvents.class */
public class CustomBossEvents extends SavedData {
    private static final Codec<Map<Identifier, CustomBossEvent.Packed>> EVENTS_CODEC = Codec.unboundedMap(Identifier.CODEC, CustomBossEvent.Packed.CODEC);
    private static final Codec<CustomBossEvents> CODEC = EVENTS_CODEC.xmap(events -> {
        CustomBossEvents r = new CustomBossEvents();
        events.forEach(id, packed -> {
            Map<Identifier, CustomBossEvent> map = r.events;
            UUID randomUUID = UUID.randomUUID();
            Objects.requireNonNull(r);
            map.put(id, CustomBossEvent.load(randomUUID, id, packed, this::setDirty));
        });
        return r;
    }, c -> {
        return Util.mapValues(c.events, (v0) -> {
            return v0.pack();
        });
    });
    public static final SavedDataType<CustomBossEvents> TYPE = new SavedDataType<>(Identifier.withDefaultNamespace("custom_boss_events"), CustomBossEvents::new, CODEC, DataFixTypes.SAVED_DATA_CUSTOM_BOSS_EVENTS);
    private final Map<Identifier, CustomBossEvent> events = new HashMap();

    public CustomBossEvent get(final Identifier id) {
        return this.events.get(id);
    }

    public CustomBossEvent create(final RandomSource random, final Identifier id, final Component name) {
        CustomBossEvent result = new CustomBossEvent(Mth.createInsecureUUID(random), id, name, this::setDirty);
        this.events.put(id, result);
        setDirty();
        return result;
    }

    public void remove(final CustomBossEvent event) {
        if (this.events.remove(event.customId()) != null) {
            setDirty();
        }
    }

    public Collection<Identifier> getIds() {
        return this.events.keySet();
    }

    public Collection<CustomBossEvent> getEvents() {
        return this.events.values();
    }

    public void onPlayerConnect(final ServerPlayer player) {
        for (CustomBossEvent event : this.events.values()) {
            event.onPlayerConnect(player);
        }
    }

    public void onPlayerDisconnect(final ServerPlayer player) {
        for (CustomBossEvent event : this.events.values()) {
            event.onPlayerDisconnect(player);
        }
    }
}
