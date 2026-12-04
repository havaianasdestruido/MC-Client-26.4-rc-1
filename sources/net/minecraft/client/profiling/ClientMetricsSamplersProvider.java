package net.minecraft.client.profiling;

import it.unimi.dsi.fastutil.objects.ObjectOpenHashSet;
import java.util.Objects;
import java.util.Set;
import java.util.function.LongSupplier;
import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.chunk.SectionRenderDispatcher;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.util.profiling.ProfileCollector;
import net.minecraft.util.profiling.metrics.MetricCategory;
import net.minecraft.util.profiling.metrics.MetricSampler;
import net.minecraft.util.profiling.metrics.MetricsSamplerProvider;
import net.minecraft.util.profiling.metrics.profiling.ProfilerSamplerAdapter;
import net.minecraft.util.profiling.metrics.profiling.ServerMetricsSamplersProvider;

/* loaded from: client (1).jar:net/minecraft/client/profiling/ClientMetricsSamplersProvider.class */
public class ClientMetricsSamplersProvider implements MetricsSamplerProvider {
    private final LevelRenderer levelRenderer;
    private final LevelExtractor levelExtractor;
    private final Set<MetricSampler> samplers = new ObjectOpenHashSet();
    private final ProfilerSamplerAdapter samplerFactory = new ProfilerSamplerAdapter();

    public ClientMetricsSamplersProvider(final LongSupplier wallTimeSource, final LevelRenderer levelRenderer, final LevelExtractor levelExtractor) {
        this.levelRenderer = levelRenderer;
        this.levelExtractor = levelExtractor;
        this.samplers.add(ServerMetricsSamplersProvider.tickTimeSampler(wallTimeSource));
        registerStaticSamplers();
    }

    private void registerStaticSamplers() {
        this.samplers.addAll(ServerMetricsSamplersProvider.runtimeIndependentSamplers());
        Set<MetricSampler> set = this.samplers;
        MetricCategory metricCategory = MetricCategory.CHUNK_RENDERING;
        LevelExtractor levelExtractor = this.levelExtractor;
        Objects.requireNonNull(levelExtractor);
        set.add(MetricSampler.createExtractSampler("totalChunks", metricCategory, this::totalSections));
        Set<MetricSampler> set2 = this.samplers;
        MetricCategory metricCategory2 = MetricCategory.CHUNK_RENDERING;
        LevelExtractor levelExtractor2 = this.levelExtractor;
        Objects.requireNonNull(levelExtractor2);
        set2.add(MetricSampler.createExtractSampler("renderedChunks", metricCategory2, this::countRenderedSections));
        Set<MetricSampler> set3 = this.samplers;
        MetricCategory metricCategory3 = MetricCategory.CHUNK_RENDERING;
        LevelExtractor levelExtractor3 = this.levelExtractor;
        Objects.requireNonNull(levelExtractor3);
        set3.add(MetricSampler.createExtractSampler("lastViewDistance", metricCategory3, this::lastViewDistance));
        SectionRenderDispatcher sectionRenderDispatcher = this.levelRenderer.sectionRenderDispatcher();
        if (sectionRenderDispatcher != null) {
            Set<MetricSampler> set4 = this.samplers;
            MetricCategory metricCategory4 = MetricCategory.CHUNK_RENDERING_DISPATCHING;
            Objects.requireNonNull(sectionRenderDispatcher);
            set4.add(MetricSampler.createExtractSampler("freeBufferCount", metricCategory4, this::getFreeBufferCount));
            Set<MetricSampler> set5 = this.samplers;
            MetricCategory metricCategory5 = MetricCategory.CHUNK_RENDERING_DISPATCHING;
            Objects.requireNonNull(sectionRenderDispatcher);
            set5.add(MetricSampler.createExtractSampler("compileQueueSize", metricCategory5, this::getCompileQueueSize));
        }
        Set<MetricSampler> set6 = this.samplers;
        MetricCategory metricCategory6 = MetricCategory.GPU;
        Minecraft minecraft = Minecraft.getInstance();
        Objects.requireNonNull(minecraft);
        set6.add(MetricSampler.createExtractSampler("gpuUtilization", metricCategory6, this::getGpuUtilization));
    }

    @Override // net.minecraft.util.profiling.metrics.MetricsSamplerProvider
    public Set<MetricSampler> samplers(final Supplier<ProfileCollector> singleTickProfiler) {
        this.samplers.addAll(this.samplerFactory.newSamplersFoundInProfiler(singleTickProfiler));
        return this.samplers;
    }
}
