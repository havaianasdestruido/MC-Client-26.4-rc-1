package net.minecraft.client.sounds;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Multimap;
import com.mojang.blaze3d.audio.DeviceList;
import com.mojang.blaze3d.audio.DeviceTracker;
import com.mojang.blaze3d.audio.Library;
import com.mojang.blaze3d.audio.Listener;
import com.mojang.blaze3d.audio.ListenerTransform;
import com.mojang.logging.LogUtils;
import it.unimi.dsi.fastutil.objects.Object2FloatMap;
import it.unimi.dsi.fastutil.objects.Object2FloatOpenHashMap;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import net.minecraft.client.Camera;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.debug.DebugFact;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.client.sounds.ChannelAccess;
import net.minecraft.client.sounds.SoundBufferLibrary;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceProvider;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.DevUtil;
import net.minecraft.util.Util;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.Marker;
import org.slf4j.MarkerFactory;

/* loaded from: client (1).jar:net/minecraft/client/sounds/SoundEngine.class */
public class SoundEngine {
    private static final float PITCH_MIN = 0.5f;
    private static final float PITCH_MAX = 2.0f;
    private static final float VOLUME_MIN = 0.0f;
    private static final float VOLUME_MAX = 1.0f;
    private static final int MIN_SOURCE_LIFETIME = 20;
    public static final int LOOPING_SOUND_SUBTITLE_INTERVAL_TICKS = 10;
    private final SoundManager soundManager;
    private final Options options;
    private boolean loaded;
    private final SoundBufferLibrary soundBuffers;
    private int tickCount;
    private static final Marker MARKER = MarkerFactory.getMarker("SOUNDS");
    private static final Logger LOGGER = LogUtils.getLogger();
    public static final String OPEN_AL_SOFT_PREFIX = "OpenAL Soft on ";
    public static final int OPEN_AL_SOFT_PREFIX_LENGTH = OPEN_AL_SOFT_PREFIX.length();
    private final Set<Identifier> alreadyHadWarning = new HashSet();
    private final Library library = new Library();
    private final Listener listener = this.library.getListener();
    private final SoundEngineExecutor executor = new SoundEngineExecutor();
    private final ChannelAccess channelAccess = new ChannelAccess(this.library, this.executor);
    private final DeviceTracker deviceTracker = Library.createDeviceTracker();
    private final Map<SoundInstance, ChannelAccess.ChannelHandle> instanceToChannel = new HashMap();
    private final Multimap<SoundSource, SoundInstance> instanceBySource = HashMultimap.create();
    private final Object2FloatMap<SoundSource> gainBySource = (Object2FloatMap) Util.make(new Object2FloatOpenHashMap(), map -> {
        map.defaultReturnValue(1.0f);
    });
    private final List<TickableSoundInstance> tickingSounds = new ArrayList();
    private final Map<SoundInstance, Integer> queuedSounds = new HashMap();
    private final Map<SoundInstance, Integer> soundDeleteTime = new HashMap();
    private final List<SoundEventListener> listeners = new ArrayList();
    private final List<TickableSoundInstance> queuedTickableSounds = new ArrayList();
    private final List<Sound> preloadQueue = new ArrayList();
    private DeviceList lastSeenDevices = this.deviceTracker.currentDevices();

    /* loaded from: client (1).jar:net/minecraft/client/sounds/SoundEngine$PlayResult.class */
    public enum PlayResult {
        STARTED,
        STARTED_SILENTLY,
        NOT_STARTED
    }

    public SoundEngine(final SoundManager soundManager, final Options options, final ResourceProvider resourceProvider) {
        this.soundManager = soundManager;
        this.options = options;
        this.soundBuffers = new SoundBufferLibrary(resourceProvider);
    }

    public void reload() {
        this.alreadyHadWarning.clear();
        BuiltInRegistries.SOUND_EVENT.listElements().forEach(sound -> {
            Identifier soundResource = ((SoundEvent) sound.value()).location();
            if (this.soundManager.getSoundEvent(soundResource) == null) {
                LOGGER.warn("Missing sound for event: {}", sound.key().identifier());
                this.alreadyHadWarning.add(soundResource);
            }
        });
        destroy();
        loadLibrary();
    }

    private synchronized void loadLibrary() {
        if (this.loaded) {
            return;
        }
        try {
            String soundDevice = this.options.soundDevice().get();
            DeviceList currentDevices = this.deviceTracker.currentDevices();
            this.library.init(Options.isSoundDeviceDefault(soundDevice) ? null : soundDevice, currentDevices, this.options.directionalAudio().get().booleanValue());
            this.listener.reset();
            CompletableFuture<?> preload = this.soundBuffers.preload(this.preloadQueue);
            List<Sound> list = this.preloadQueue;
            Objects.requireNonNull(list);
            preload.thenRun(this::clear);
            this.loaded = true;
            LOGGER.info(MARKER, "Sound engine started");
        } catch (RuntimeException e) {
            LOGGER.error(MARKER, "Error starting SoundSystem. Turning off sounds & music", e);
        }
    }

    public void refreshCategoryVolume(final SoundSource source) {
        if (!this.loaded) {
            return;
        }
        this.instanceToChannel.forEach(soundInstance, channelHandle -> {
            if (source == soundInstance.getSource() || source == SoundSource.MASTER) {
                float newVolume = calculateVolume(soundInstance);
                channelHandle.execute(channel -> {
                    channel.setVolume(newVolume);
                });
            }
        });
    }

    public void destroy() {
        if (this.loaded) {
            stopAll();
            this.soundBuffers.clear();
            this.library.cleanup();
            this.loaded = false;
        }
    }

    public void emergencyShutdown() {
        if (this.loaded) {
            this.library.cleanup();
        }
    }

    public void stop(final SoundInstance soundInstance) {
        ChannelAccess.ChannelHandle handle;
        if (this.loaded && (handle = this.instanceToChannel.get(soundInstance)) != null) {
            handle.execute((v0) -> {
                v0.stop();
            });
        }
    }

    public void updateCategoryVolume(final SoundSource source, final float gain) {
        this.gainBySource.put(source, Math.clamp(gain, 0.0f, 1.0f));
        refreshCategoryVolume(source);
    }

    public void stopAll() {
        if (this.loaded) {
            this.executor.shutDown();
            this.instanceToChannel.clear();
            this.channelAccess.clear();
            this.queuedSounds.clear();
            this.tickingSounds.clear();
            this.instanceBySource.clear();
            this.soundDeleteTime.clear();
            this.queuedTickableSounds.clear();
            this.gainBySource.clear();
            this.executor.startUp();
        }
    }

    public void addEventListener(final SoundEventListener listener) {
        this.listeners.add(listener);
    }

    public void removeEventListener(final SoundEventListener listener) {
        this.listeners.remove(listener);
    }

    private boolean shouldChangeDevice() {
        if (this.library.isCurrentDeviceDisconnected()) {
            LOGGER.info("Audio device was lost!");
            this.deviceTracker.forceRefresh();
            return true;
        }
        this.deviceTracker.tick();
        boolean shouldChangeDevice = false;
        DeviceList currentDevices = this.deviceTracker.currentDevices();
        if (!currentDevices.equals(this.lastSeenDevices)) {
            String currentDeviceName = this.library.currentDeviceName();
            if (!currentDevices.allDevices().contains(currentDeviceName)) {
                LOGGER.info("Current audio device has disappeared!");
                shouldChangeDevice = true;
            }
            String userSelectedDevice = this.options.soundDevice().get();
            if (Options.isSoundDeviceDefault(userSelectedDevice)) {
                String newDefault = currentDevices.defaultDevice();
                if (!Objects.equals(currentDeviceName, newDefault)) {
                    LOGGER.info("System default audio device has changed!");
                    shouldChangeDevice = true;
                }
            } else if (!Objects.equals(currentDeviceName, userSelectedDevice) && currentDevices.allDevices().contains(userSelectedDevice)) {
                LOGGER.info("Preferred audio device has become available!");
                shouldChangeDevice = true;
            }
            this.lastSeenDevices = currentDevices;
        }
        return shouldChangeDevice;
    }

    public void tick(final boolean paused) {
        if (shouldChangeDevice()) {
            reload();
        }
        if (!paused) {
            tickInGameSound();
        } else {
            tickMusicWhenPaused();
        }
        this.channelAccess.scheduleTick();
    }

    private void tickInGameSound() {
        this.tickCount++;
        this.queuedTickableSounds.stream().filter((v0) -> {
            return v0.canPlaySound();
        }).forEach((v1) -> {
            play(v1);
        });
        this.queuedTickableSounds.clear();
        for (TickableSoundInstance instance : this.tickingSounds) {
            if (!instance.canPlaySound()) {
                stop(instance);
            }
            instance.tick();
            if (instance.isStopped()) {
                stop(instance);
            } else {
                float volume = calculateVolume(instance);
                float pitch = calculatePitch(instance);
                Vec3 position = new Vec3(instance.getX(), instance.getY(), instance.getZ());
                ChannelAccess.ChannelHandle handle = this.instanceToChannel.get(instance);
                if (handle != null) {
                    handle.execute(channel -> {
                        channel.setVolume(volume);
                        channel.setPitch(pitch);
                        channel.setSelfPosition(position);
                    });
                    if (instance.isLooping() && this.tickCount % 10 == 0 && volume > 0.0f && !this.listeners.isEmpty()) {
                        float attenuationDistance = instance.getSound().getAttenuationDistance(instance.getVolume());
                        notifyListeners(instance, instance.getSoundEvent(), attenuationDistance);
                    }
                }
            }
        }
        Iterator<Map.Entry<SoundInstance, ChannelAccess.ChannelHandle>> iterator = this.instanceToChannel.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> entry = iterator.next();
            ChannelAccess.ChannelHandle handle2 = entry.getValue();
            SoundInstance instance2 = entry.getKey();
            if (handle2.isStopped()) {
                int minDeleteTime = this.soundDeleteTime.get(instance2).intValue();
                if (minDeleteTime <= this.tickCount) {
                    if (shouldLoopManually(instance2)) {
                        this.queuedSounds.put(instance2, Integer.valueOf(this.tickCount + instance2.getDelay()));
                    }
                    iterator.remove();
                    LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", handle2);
                    this.soundDeleteTime.remove(instance2);
                    try {
                        this.instanceBySource.remove(instance2.getSource(), instance2);
                    } catch (RuntimeException e) {
                    }
                    if (instance2 instanceof TickableSoundInstance) {
                        this.tickingSounds.remove(instance2);
                    }
                }
            }
        }
        Iterator<Map.Entry<SoundInstance, Integer>> queueIterator = this.queuedSounds.entrySet().iterator();
        while (queueIterator.hasNext()) {
            Map.Entry<SoundInstance, Integer> next = queueIterator.next();
            if (this.tickCount >= next.getValue().intValue()) {
                SoundInstance instance3 = next.getKey();
                if (instance3 instanceof TickableSoundInstance) {
                    TickableSoundInstance tickableSoundInstance = (TickableSoundInstance) instance3;
                    tickableSoundInstance.tick();
                }
                play(instance3);
                queueIterator.remove();
            }
        }
    }

    private void notifyListeners(final SoundInstance instance, final WeighedSoundEvents soundEvent, final float attenuationDistance) {
        float range = getRange(instance.isRelative(), instance.getAttenuation(), attenuationDistance);
        for (SoundEventListener listener : this.listeners) {
            listener.onPlaySound(instance, soundEvent, range, this.loaded);
        }
    }

    private static float getRange(final boolean isRelative, final SoundInstance.Attenuation instance, final float attenuationDistance) {
        if (isRelative || instance == SoundInstance.Attenuation.NONE) {
            return Float.POSITIVE_INFINITY;
        }
        return attenuationDistance;
    }

    private void tickMusicWhenPaused() {
        Iterator<Map.Entry<SoundInstance, ChannelAccess.ChannelHandle>> iterator = this.instanceToChannel.entrySet().iterator();
        while (iterator.hasNext()) {
            Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> entry = iterator.next();
            ChannelAccess.ChannelHandle handle = entry.getValue();
            SoundInstance instance = entry.getKey();
            if (instance.getSource() == SoundSource.MUSIC && handle.isStopped()) {
                iterator.remove();
                LOGGER.debug(MARKER, "Removed channel {} because it's not playing anymore", handle);
                this.soundDeleteTime.remove(instance);
                this.instanceBySource.remove(instance.getSource(), instance);
            }
        }
    }

    private static boolean requiresManualLooping(final SoundInstance instance) {
        return instance.getDelay() > 0;
    }

    private static boolean shouldLoopManually(final SoundInstance instance) {
        return instance.isLooping() && requiresManualLooping(instance);
    }

    private static boolean shouldLoopAutomatically(final SoundInstance instance) {
        return instance.isLooping() && !requiresManualLooping(instance);
    }

    public boolean isActive(final SoundInstance instance) {
        if (!this.loaded) {
            return false;
        }
        if (this.soundDeleteTime.containsKey(instance) && this.soundDeleteTime.get(instance).intValue() <= this.tickCount) {
            return true;
        }
        return this.instanceToChannel.containsKey(instance);
    }

    public PlayResult play(final SoundInstance instance) {
        if (!instance.canPlaySound()) {
            return PlayResult.NOT_STARTED;
        }
        Identifier eventLocation = instance.getIdentifier();
        if (!instance.resolveAndSelectSound(this.soundManager)) {
            if (this.alreadyHadWarning.add(eventLocation)) {
                LOGGER.warn(MARKER, "Unable to play unknown or empty soundEvent: {}", eventLocation);
            }
            return PlayResult.NOT_STARTED;
        }
        WeighedSoundEvents soundEvent = instance.getSoundEvent();
        Sound sound = instance.getSound();
        float instanceVolume = instance.getVolume();
        float attenuationDistance = sound.getAttenuationDistance(instanceVolume);
        if (!this.listeners.isEmpty()) {
            notifyListeners(instance, soundEvent, attenuationDistance);
        }
        if (!this.loaded) {
            return PlayResult.NOT_STARTED;
        }
        SoundSource soundSource = instance.getSource();
        float volume = calculateVolume(instanceVolume, soundSource);
        boolean startedSilently = false;
        if (volume == 0.0f) {
            if (instance.canStartSilent() || soundSource == SoundSource.MUSIC) {
                startedSilently = true;
            } else {
                LOGGER.debug(MARKER, "Skipped playing sound {}, volume was zero.", sound.getLocation());
                return PlayResult.NOT_STARTED;
            }
        }
        Vec3 position = new Vec3(instance.getX(), instance.getY(), instance.getZ());
        boolean isLooping = shouldLoopAutomatically(instance);
        boolean isStreaming = sound.shouldStream();
        CompletableFuture<ChannelAccess.ChannelHandle> handleFuture = this.channelAccess.createHandle(sound.shouldStream() ? Library.Pool.STREAMING : Library.Pool.STATIC);
        ChannelAccess.ChannelHandle handle = handleFuture.join();
        if (handle == null) {
            if (DevUtil.IS_RUNNING_IN_IDE) {
                LOGGER.warn("Failed to create new sound handle");
            }
            return PlayResult.NOT_STARTED;
        }
        LOGGER.debug(MARKER, "Playing sound {} for event {}", sound.getLocation(), eventLocation);
        this.soundDeleteTime.put(instance, Integer.valueOf(this.tickCount + 20));
        this.instanceToChannel.put(instance, handle);
        this.instanceBySource.put(soundSource, instance);
        float pitch = calculatePitch(instance);
        handle.execute(channel -> {
            channel.setPitch(pitch);
            channel.setVolume(volume);
            if (instance.getAttenuation() == SoundInstance.Attenuation.LINEAR) {
                channel.linearAttenuation(attenuationDistance);
            } else {
                channel.disableAttenuation();
            }
            channel.setLooping(isLooping && !isStreaming);
            channel.setSelfPosition(position);
            channel.setRelative(instance.isRelative());
        });
        if (!isStreaming) {
            this.soundBuffers.getCompleteBuffer(sound.getPath()).thenAccept(soundBuffer -> {
                handle.execute(channel2 -> {
                    channel2.attachStaticBuffer(soundBuffer);
                    channel2.play();
                });
            });
        } else {
            this.soundBuffers.getStream(sound.getPath(), isLooping).thenAccept(stream -> {
                handle.execute(channel2 -> {
                    channel2.attachBufferStream(stream);
                    channel2.play();
                });
            });
        }
        if (instance instanceof TickableSoundInstance) {
            TickableSoundInstance tickableSoundInstance = (TickableSoundInstance) instance;
            this.tickingSounds.add(tickableSoundInstance);
        }
        if (startedSilently) {
            return PlayResult.STARTED_SILENTLY;
        }
        return PlayResult.STARTED;
    }

    public void queueTickingSound(final TickableSoundInstance tickableSoundInstance) {
        this.queuedTickableSounds.add(tickableSoundInstance);
    }

    public void requestPreload(final Sound sound) {
        this.preloadQueue.add(sound);
    }

    private float calculatePitch(final SoundInstance instance) {
        return Math.clamp(instance.getPitch(), 0.5f, 2.0f);
    }

    private float calculateVolume(final SoundInstance instance) {
        return calculateVolume(instance.getVolume(), instance.getSource());
    }

    private float calculateVolume(final float volume, final SoundSource source) {
        return Math.clamp(volume, 0.0f, 1.0f) * Math.clamp(this.options.getFinalSoundSourceVolume(source), 0.0f, 1.0f) * this.gainBySource.getFloat(source);
    }

    public void pauseAllExcept(final SoundSource... ignoredSources) {
        if (!this.loaded) {
            return;
        }
        for (Map.Entry<SoundInstance, ChannelAccess.ChannelHandle> instance : this.instanceToChannel.entrySet()) {
            if (!List.of((Object[]) ignoredSources).contains(instance.getKey().getSource())) {
                instance.getValue().execute((v0) -> {
                    v0.pause();
                });
            }
        }
    }

    public void resume() {
        if (this.loaded) {
            this.channelAccess.executeOnChannels(channels -> {
                channels.forEach((v0) -> {
                    v0.unpause();
                });
            });
        }
    }

    public void playDelayed(final SoundInstance instance, final int delay) {
        this.queuedSounds.put(instance, Integer.valueOf(this.tickCount + delay));
    }

    public void updateSource(final Camera camera) {
        if (!camera.isInitialized()) {
            return;
        }
        ListenerTransform transform = new ListenerTransform(camera.position(), new Vec3(camera.forwardVector()), new Vec3(camera.upVector()));
        this.executor.execute(() -> {
            this.listener.setTransform(transform);
            if (this.loaded) {
                this.listener.update();
            }
        });
    }

    public void stop(final Identifier sound, final SoundSource source) {
        if (source != null) {
            for (SoundInstance instance : this.instanceBySource.get(source)) {
                if (sound == null || instance.getIdentifier().equals(sound)) {
                    stop(instance);
                }
            }
        } else if (sound == null) {
            stopAll();
        } else {
            for (SoundInstance instance2 : this.instanceToChannel.keySet()) {
                if (instance2.getIdentifier().equals(sound)) {
                    stop(instance2);
                }
            }
        }
    }

    public void getChannelDebugString(final DebugFact fact) {
        this.library.getChannelDebugString(fact);
    }

    public void getSoundCacheDebugStats(final SoundBufferLibrary.DebugOutput output) {
        this.soundBuffers.enumerate(output);
    }

    public List<String> getAvailableSoundDevices() {
        return this.deviceTracker.currentDevices().allDevices();
    }

    public ListenerTransform getListenerTransform() {
        return this.listener.getTransform();
    }
}
