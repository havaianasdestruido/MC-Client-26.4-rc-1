package net.minecraft.client.resources;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.renderpearl.api.GpuFormat;
import com.mojang.renderpearl.api.device.GpuDevice;
import com.mojang.renderpearl.api.textures.FilterMode;
import com.mojang.renderpearl.api.textures.GpuSampler;
import com.mojang.renderpearl.api.textures.GpuTexture;
import com.mojang.renderpearl.api.textures.GpuTextureView;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectOpenHashMap;
import java.util.Objects;
import net.minecraft.client.renderer.texture.ExternalTextureProvider;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.client.renderer.texture.TextureResources;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;

/* loaded from: client (1).jar:net/minecraft/client/resources/MapTextureManager.class */
public class MapTextureManager implements AutoCloseable {
    private final Int2ObjectMap<MapInstance> maps = new Int2ObjectOpenHashMap();
    private final TextureManager textureManager;

    public MapTextureManager(final TextureManager textureManager) {
        this.textureManager = textureManager;
    }

    public void update(final MapId id, final MapItemSavedData data) {
        getOrCreateMapInstance(id, data).forceUpload();
    }

    public Identifier prepareMapTexture(final MapId id, final MapItemSavedData data) {
        MapInstance mapInstance = getOrCreateMapInstance(id, data);
        mapInstance.updateTextureIfNeeded();
        return mapInstance.location;
    }

    public void resetData() {
        this.maps.values().forEach((v0) -> {
            v0.close();
        });
        this.maps.clear();
    }

    private MapInstance getOrCreateMapInstance(final MapId id, final MapItemSavedData data) {
        return (MapInstance) this.maps.compute(id.id(), k, instance -> {
            if (instance == null) {
                return new MapInstance(this, k.intValue(), data);
            }
            instance.replaceMapData(data);
            return instance;
        });
    }

    @Override // java.lang.AutoCloseable
    public void close() {
        resetData();
    }

    /* JADX INFO: Access modifiers changed from: private */
    /* loaded from: client (1).jar:net/minecraft/client/resources/MapTextureManager$MapInstance.class */
    public class MapInstance {
        private MapItemSavedData data;
        private boolean requiresUpload;
        private final Identifier location;
        private final TextureResources textureResources;
        final /* synthetic */ MapTextureManager this$0;

        private MapInstance(final MapTextureManager this$0, final int id, final MapItemSavedData data) {
            Objects.requireNonNull(this$0);
            this.this$0 = this$0;
            this.requiresUpload = true;
            this.data = data;
            GpuDevice device = RenderSystem.getDevice();
            GpuTexture texture = device.createTexture(() -> {
                return "Map " + id;
            }, 5, GpuFormat.RGBA8_UNORM, 128, 128, 1, 1);
            GpuSampler sampler = RenderSystem.getSamplerCache().getRepeat(FilterMode.NEAREST);
            GpuTextureView textureView = device.createTextureView(texture);
            this.textureResources = new TextureResources(texture, textureView, sampler);
            this.location = Identifier.withDefaultNamespace("map/" + id);
            this$0.textureManager.registerProvider(this.location, new ExternalTextureProvider(this.textureResources));
        }

        private void replaceMapData(final MapItemSavedData data) {
            boolean dataChanged = this.data != data;
            this.data = data;
            this.requiresUpload |= dataChanged;
        }

        public void forceUpload() {
            this.requiresUpload = true;
        }

        public void close() {
            this.this$0.textureManager.release(this.location);
            this.textureResources.close();
        }

        private void updateTextureIfNeeded() {
            if (this.requiresUpload) {
                NativeImage pixels = new NativeImage(128, 128, false);
                for (int y = 0; y < 128; y++) {
                    for (int x = 0; x < 128; x++) {
                        try {
                            int i = x + (y * 128);
                            pixels.setPixel(x, y, MapColor.getColorFromPackedId(this.data.colors[i]));
                        } catch (Throwable th) {
                            try {
                                pixels.close();
                            } catch (Throwable th2) {
                                th.addSuppressed(th2);
                            }
                            throw th;
                        }
                    }
                }
                pixels.writeToGpuTexture(RenderSystem.getDevice().createCommandEncoder(), this.textureResources.texture());
                pixels.close();
                this.requiresUpload = false;
            }
        }
    }
}
