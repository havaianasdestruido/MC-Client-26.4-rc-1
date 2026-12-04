package net.minecraft.client.sounds;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.blaze3d.audio.ListenerTransform;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.io.Reader;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundEventRegistration;
import net.minecraft.client.resources.sounds.SoundEventRegistrationSerializer;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.client.sounds.SoundEngine;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.ComponentUtils;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.DevUtil;
import net.minecraft.util.GsonHelper;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.util.profiling.Zone;
import net.minecraft.util.valueproviders.MultipliedFloats;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/client/sounds/SoundManager.class */
public class SoundManager extends SimplePreparableReloadListener<Preparations> {
    private static final String SOUNDS_PATH = "sounds.json";
    private final SoundEngine soundEngine;
    private static final Logger LOGGER = LogUtils.getLogger();
    private static final Gson GSON = new GsonBuilder().registerTypeAdapter(SoundEventRegistration.class, new SoundEventRegistrationSerializer()).create();
    private static final TypeToken<Map<String, SoundEventRegistration>> SOUND_EVENT_REGISTRATION_TYPE = new TypeToken<Map<String, SoundEventRegistration>>() { // from class: net.minecraft.client.sounds.SoundManager.1
    };
    private final Map<Identifier, WeighedSoundEvents> registry = new HashMap();
    private final Map<Identifier, Resource> soundCache = new HashMap();

    public SoundManager(final Options options) {
        this.soundEngine = new SoundEngine(this, options, ResourceProvider.fromMap(this.soundCache));
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* JADX WARN: Can't rename method to resolve collision */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public Preparations prepare(final ResourceManager manager, final ProfilerFiller profiler) {
        Reader reader;
        Preparations preparations = new Preparations();
        Zone ignored = profiler.zone("list");
        try {
            preparations.listResources(manager);
            if (ignored != null) {
                ignored.close();
            }
            for (String namespace : manager.getNamespaces()) {
                try {
                    Zone ignored2 = profiler.zone(namespace);
                    List<Resource> resources = manager.getResourceStack(Identifier.fromNamespaceAndPath(namespace, SOUNDS_PATH));
                    for (Resource resource : resources) {
                        profiler.push(resource.sourcePackId());
                        try {
                            reader = resource.openAsReader();
                        } catch (RuntimeException e) {
                            LOGGER.warn("Invalid {} in resourcepack: '{}'", new Object[]{SOUNDS_PATH, resource.sourcePackId(), e});
                        }
                        try {
                            profiler.push("parse");
                            Map<String, SoundEventRegistration> map = (Map) GsonHelper.fromJson(GSON, reader, SOUND_EVENT_REGISTRATION_TYPE);
                            profiler.popPush("register");
                            for (Map.Entry<String, SoundEventRegistration> entry : map.entrySet()) {
                                preparations.handleRegistration(Identifier.fromNamespaceAndPath(namespace, entry.getKey()), entry.getValue());
                            }
                            profiler.pop();
                            if (reader != null) {
                                reader.close();
                            }
                            profiler.pop();
                        } catch (Throwable th) {
                            if (reader != null) {
                                try {
                                    reader.close();
                                } catch (Throwable th2) {
                                    th.addSuppressed(th2);
                                }
                            }
                            throw th;
                            break;
                        }
                    }
                    if (ignored2 != null) {
                        ignored2.close();
                    }
                } catch (IOException e2) {
                }
            }
            return preparations;
        } catch (Throwable th3) {
            if (ignored != null) {
                try {
                    ignored.close();
                } catch (Throwable th4) {
                    th3.addSuppressed(th4);
                }
            }
            throw th3;
        }
    }

    /* JADX INFO: Access modifiers changed from: protected */
    @Override // net.minecraft.server.packs.resources.SimplePreparableReloadListener
    public void apply(final Preparations preparations, final ResourceManager manager, final ProfilerFiller profiler) {
        preparations.apply(this.registry, this.soundCache, this.soundEngine);
        if (DevUtil.IS_RUNNING_IN_IDE) {
            for (Identifier location : this.registry.keySet()) {
                WeighedSoundEvents event = this.registry.get(location);
                if (!ComponentUtils.isTranslationResolvable(event.getSubtitle()) && BuiltInRegistries.SOUND_EVENT.containsKey(location)) {
                    LOGGER.error("Missing subtitle {} for sound event: {}", event.getSubtitle(), location);
                }
            }
        }
        if (LOGGER.isDebugEnabled()) {
            for (Identifier location2 : this.registry.keySet()) {
                if (!BuiltInRegistries.SOUND_EVENT.containsKey(location2)) {
                    LOGGER.debug("Not having sound event for: {}", location2);
                }
            }
        }
        this.soundEngine.reload();
    }

    public List<String> getAvailableSoundDevices() {
        return this.soundEngine.getAvailableSoundDevices();
    }

    public ListenerTransform getListenerTransform() {
        return this.soundEngine.getListenerTransform();
    }

    /* JADX INFO: Access modifiers changed from: protected */
    /* loaded from: client (1).jar:net/minecraft/client/sounds/SoundManager$Preparations.class */
    public static class Preparations {
        private final Map<Identifier, WeighedSoundEvents> registry = new HashMap();
        private Map<Identifier, Resource> soundCache = Map.of();

        protected Preparations() {
        }

        private void listResources(final ResourceManager resourceManager) {
            this.soundCache = Sound.SOUND_LISTER.listMatchingResources(resourceManager);
        }

        private void handleRegistration(final Identifier eventLocation, final SoundEventRegistration soundEventRegistration) {
            Weighted<Sound> weighted;
            WeighedSoundEvents registration = this.registry.get(eventLocation);
            boolean missesRegistration = registration == null;
            if (missesRegistration || soundEventRegistration.isReplace()) {
                if (!missesRegistration) {
                    SoundManager.LOGGER.debug("Replaced sound event location {}", eventLocation);
                }
                registration = new WeighedSoundEvents(soundEventRegistration.getSubtitle());
                this.registry.put(eventLocation, registration);
            }
            ResourceProvider cachedProvider = ResourceProvider.fromMap(this.soundCache);
            for (final Sound sound : soundEventRegistration.getSounds()) {
                final Identifier soundLocation = sound.getLocation();
                switch (sound.getType()) {
                    case FILE:
                        if (SoundManager.validateSoundResource(sound, eventLocation, cachedProvider)) {
                            weighted = sound;
                            break;
                        } else {
                            continue;
                        }
                    case SOUND_EVENT:
                        weighted = new Weighted<Sound>(this) { // from class: net.minecraft.client.sounds.SoundManager.Preparations.1
                            final /* synthetic */ Preparations this$0;

                            {
                                Objects.requireNonNull(this);
                                this.this$0 = this;
                            }

                            @Override // net.minecraft.client.sounds.Weighted
                            public int getWeight() {
                                WeighedSoundEvents registration2 = this.this$0.registry.get(soundLocation);
                                if (registration2 == null) {
                                    return 0;
                                }
                                return registration2.getWeight();
                            }

                            /* JADX WARN: Can't rename method to resolve collision */
                            @Override // net.minecraft.client.sounds.Weighted
                            public Sound getSound(final RandomSource random) {
                                Sound wrappedSound;
                                WeighedSoundEvents registration2 = this.this$0.registry.get(soundLocation);
                                if (registration2 == null || (wrappedSound = registration2.getSound(random)) == null) {
                                    return null;
                                }
                                return new Sound(wrappedSound.getLocation(), new MultipliedFloats(wrappedSound.getVolume(), sound.getVolume()), new MultipliedFloats(wrappedSound.getPitch(), sound.getPitch()), sound.getWeight(), Sound.Type.FILE, wrappedSound.shouldStream() || sound.shouldStream(), wrappedSound.shouldPreload(), wrappedSound.getAttenuationDistance());
                            }

                            @Override // net.minecraft.client.sounds.Weighted
                            public void preloadIfRequired(final SoundEngine soundEngine) {
                                WeighedSoundEvents registration2 = this.this$0.registry.get(soundLocation);
                                if (registration2 == null) {
                                    return;
                                }
                                registration2.preloadIfRequired(soundEngine);
                            }
                        };
                        break;
                    default:
                        throw new IllegalStateException("Unknown SoundEventRegistration type: " + String.valueOf(sound.getType()));
                }
                Weighted<Sound> weighted2 = weighted;
                registration.addSound(weighted2);
            }
        }

        public void apply(final Map<Identifier, WeighedSoundEvents> registry, final Map<Identifier, Resource> soundCache, final SoundEngine engine) {
            registry.clear();
            soundCache.clear();
            soundCache.putAll(this.soundCache);
            for (Map.Entry<Identifier, WeighedSoundEvents> entry : this.registry.entrySet()) {
                registry.put(entry.getKey(), entry.getValue());
                entry.getValue().preloadIfRequired(engine);
            }
        }
    }

    private static boolean validateSoundResource(final Sound sound, final Identifier eventLocation, final ResourceProvider resourceProvider) {
        Identifier soundPath = sound.getPath();
        if (resourceProvider.getResource(soundPath).isEmpty()) {
            LOGGER.warn("File {} does not exist, cannot add it to event {}", soundPath, eventLocation);
            return false;
        }
        return true;
    }

    public WeighedSoundEvents getSoundEvent(final Identifier location) {
        return this.registry.get(location);
    }

    public Collection<Identifier> getAvailableSounds() {
        return this.registry.keySet();
    }

    public void queueTickingSound(final TickableSoundInstance instance) {
        this.soundEngine.queueTickingSound(instance);
    }

    public SoundEngine.PlayResult play(final SoundInstance instance) {
        return this.soundEngine.play(instance);
    }

    public void playDelayed(final SoundInstance instance, final int delay) {
        this.soundEngine.playDelayed(instance, delay);
    }

    public void updateSource(final Camera camera) {
        this.soundEngine.updateSource(camera);
    }

    public void pauseAllExcept(final SoundSource... ignoredSources) {
        this.soundEngine.pauseAllExcept(ignoredSources);
    }

    public void stop() {
        this.soundEngine.stopAll();
    }

    public void destroy() {
        this.soundEngine.destroy();
    }

    public void emergencyShutdown() {
        this.soundEngine.emergencyShutdown();
    }

    public void tick(final boolean paused) {
        this.soundEngine.tick(paused);
    }

    public void resume() {
        this.soundEngine.resume();
    }

    public void refreshCategoryVolume(final SoundSource category) {
        this.soundEngine.refreshCategoryVolume(category);
    }

    public void stop(final SoundInstance soundInstance) {
        this.soundEngine.stop(soundInstance);
    }

    public void updateCategoryVolume(final SoundSource source, final float gain) {
        this.soundEngine.updateCategoryVolume(source, gain);
    }

    public boolean isActive(final SoundInstance instance) {
        return this.soundEngine.isActive(instance);
    }

    public void addListener(final SoundEventListener listener) {
        this.soundEngine.addEventListener(listener);
    }

    public void removeListener(final SoundEventListener listener) {
        this.soundEngine.removeEventListener(listener);
    }

    public void stop(final Identifier sound, final SoundSource source) {
        this.soundEngine.stop(sound, source);
    }

    public void fillChannelDebug(final DebugFact fact) {
        this.soundEngine.getChannelDebugString(fact);
    }

    public void getSoundCacheDebugStats(final SoundBufferLibrary.DebugOutput output) {
        this.soundEngine.getSoundCacheDebugStats(output);
    }

    public void reload() {
        this.soundEngine.reload();
    }
}
