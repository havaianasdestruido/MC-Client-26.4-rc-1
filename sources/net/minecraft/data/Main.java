package net.minecraft.data;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Collection;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiFunction;
import java.util.function.Function;
import joptsimple.AbstractOptionSpec;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpecBuilder;
import net.minecraft.SharedConstants;
import net.minecraft.SuppressForbidden;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.RegistrySetBuilder;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.DataProvider;
import net.minecraft.data.info.BiomeParametersDumpReport;
import net.minecraft.data.info.BlockListReport;
import net.minecraft.data.info.CommandsReport;
import net.minecraft.data.info.DatapackStructureReport;
import net.minecraft.data.info.LootContextReport;
import net.minecraft.data.info.PacketReport;
import net.minecraft.data.info.RegistryComponentsReport;
import net.minecraft.data.info.RegistryDumpReport;
import net.minecraft.data.metadata.PackMetadataGenerator;
import net.minecraft.data.registries.RegistriesDatapackGenerator;
import net.minecraft.data.registries.TradeRebalanceRegistries;
import net.minecraft.data.registries.VanillaRegistries;
import net.minecraft.data.structures.NbtToSnbt;
import net.minecraft.data.structures.SnbtToNbt;
import net.minecraft.data.structures.StructureUpdater;
import net.minecraft.data.tags.BannerPatternTagsProvider;
import net.minecraft.data.tags.BiomeTagsProvider;
import net.minecraft.data.tags.BlockSoundSetTagsProvider;
import net.minecraft.data.tags.DamageTypeTagsProvider;
import net.minecraft.data.tags.DialogTagsProvider;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.data.tags.FeatureTagsProvider;
import net.minecraft.data.tags.FlatLevelGeneratorPresetTagsProvider;
import net.minecraft.data.tags.FluidTagsProvider;
import net.minecraft.data.tags.GameEventTagsProvider;
import net.minecraft.data.tags.InstrumentTagsProvider;
import net.minecraft.data.tags.PaintingVariantTagsProvider;
import net.minecraft.data.tags.PoiTypeTagsProvider;
import net.minecraft.data.tags.PotionTagsProvider;
import net.minecraft.data.tags.StructureTagsProvider;
import net.minecraft.data.tags.TagsProvider;
import net.minecraft.data.tags.TimelineTagsProvider;
import net.minecraft.data.tags.TradeRebalanceEnchantmentTagsProvider;
import net.minecraft.data.tags.TradeRebalanceTradeTagsProvider;
import net.minecraft.data.tags.VanillaBlockTagsProvider;
import net.minecraft.data.tags.VanillaEnchantmentTagsProvider;
import net.minecraft.data.tags.VanillaItemTagsProvider;
import net.minecraft.data.tags.VillagerTradesTagsProvider;
import net.minecraft.data.tags.WorldPresetTagsProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.server.jsonrpc.dataprovider.JsonRpcApiSchema;
import net.minecraft.util.Util;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.flag.FeatureFlags;

/* loaded from: client (1).jar:net/minecraft/data/Main.class */
public class Main {
    @SuppressForbidden(reason = "System.out needed before bootstrap")
    public static void main(final String[] args) throws IOException {
        SharedConstants.tryDetectVersion();
        OptionParser parser = new OptionParser();
        AbstractOptionSpec forHelp = parser.accepts("help", "Show the help menu").forHelp();
        OptionSpecBuilder accepts = parser.accepts("server", "Include server generators");
        OptionSpecBuilder accepts2 = parser.accepts("dev", "Include development tools");
        OptionSpecBuilder accepts3 = parser.accepts("reports", "Include data reports");
        parser.accepts("validate", "Validate inputs");
        OptionSpecBuilder accepts4 = parser.accepts("all", "Include all generators");
        ArgumentAcceptingOptionSpec defaultsTo = parser.accepts("output", "Output folder").withRequiredArg().defaultsTo("generated", new String[0]);
        ArgumentAcceptingOptionSpec withRequiredArg = parser.accepts("input", "Input folder").withRequiredArg();
        OptionSet optionSet = parser.parse(args);
        if (optionSet.has(forHelp) || !optionSet.hasOptions()) {
            parser.printHelpOn(System.out);
            return;
        }
        Path output = Paths.get((String) defaultsTo.value(optionSet), new String[0]);
        boolean allOptions = optionSet.has(accepts4);
        boolean server = allOptions || optionSet.has(accepts);
        boolean dev = allOptions || optionSet.has(accepts2);
        boolean reports = allOptions || optionSet.has(accepts3);
        Collection<Path> input = optionSet.valuesOf(withRequiredArg).stream().map(x$0 -> {
            return Paths.get(x$0, new String[0]);
        }).toList();
        DataGenerator generator = new DataGenerator.Cached(output, SharedConstants.getCurrentVersion(), true);
        addServerDefinitionProviders(generator, server, reports);
        addServerConverters(generator, input, server, dev);
        generator.run();
        Util.shutdownExecutors();
    }

    private static <T extends DataProvider> DataProvider.Factory<T> bindRegistries(final BiFunction<PackOutput, CompletableFuture<HolderLookup.Provider>, T> target, final CompletableFuture<HolderLookup.Provider> registries) {
        return output -> {
            return (DataProvider) target.apply(output, registries);
        };
    }

    public static void addServerConverters(final DataGenerator generator, final Collection<Path> input, final boolean server, final boolean dev) {
        DataGenerator.PackGenerator commonVanillaPack = generator.getVanillaPack(server);
        commonVanillaPack.addProvider(o -> {
            return new SnbtToNbt(o, input).addFilter(new StructureUpdater());
        });
        DataGenerator.PackGenerator devVanillaPack = generator.getVanillaPack(dev);
        devVanillaPack.addProvider(o2 -> {
            return new NbtToSnbt(o2, input);
        });
    }

    public static void addServerDefinitionProviders(final DataGenerator generator, final boolean server, final boolean reports) {
        CompletableFuture<HolderLookup.Provider> vanillaWorldRegistries = CompletableFuture.supplyAsync(VanillaRegistries::createWorldLookup, Util.backgroundExecutor());
        CompletableFuture thenApplyAsync = vanillaWorldRegistries.thenApplyAsync((Function<? super HolderLookup.Provider, ? extends U>) VanillaRegistries::createReloadableLookup, (Executor) Util.backgroundExecutor());
        DataGenerator.PackGenerator serverVanillaPack = generator.getVanillaPack(server);
        serverVanillaPack.addProvider(bindRegistries(RegistriesDatapackGenerator::forWorldLayer, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(RegistriesDatapackGenerator::forReloadableLayer, thenApplyAsync));
        TagsProvider tagsProvider = (TagsProvider) serverVanillaPack.addProvider(bindRegistries(VanillaBlockTagsProvider::new, vanillaWorldRegistries));
        TagsProvider tagsProvider2 = (TagsProvider) serverVanillaPack.addProvider(bindRegistries(VanillaItemTagsProvider::new, vanillaWorldRegistries));
        TagsProvider tagsProvider3 = (TagsProvider) serverVanillaPack.addProvider(bindRegistries(BiomeTagsProvider::new, vanillaWorldRegistries));
        TagsProvider tagsProvider4 = (TagsProvider) serverVanillaPack.addProvider(bindRegistries(BannerPatternTagsProvider::new, vanillaWorldRegistries));
        TagsProvider tagsProvider5 = (TagsProvider) serverVanillaPack.addProvider(bindRegistries(StructureTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(DamageTypeTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(DialogTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(EntityTypeTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(FlatLevelGeneratorPresetTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(FluidTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(GameEventTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(InstrumentTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(PaintingVariantTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(PoiTypeTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(WorldPresetTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(VanillaEnchantmentTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(TimelineTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(PotionTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(VillagerTradesTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(FeatureTagsProvider::new, vanillaWorldRegistries));
        serverVanillaPack.addProvider(bindRegistries(BlockSoundSetTagsProvider::new, vanillaWorldRegistries));
        DataGenerator.PackGenerator reportsVanillaPack = generator.getVanillaPack(reports);
        reportsVanillaPack.addProvider(bindRegistries(BiomeParametersDumpReport::new, vanillaWorldRegistries));
        reportsVanillaPack.addProvider(bindRegistries(RegistryComponentsReport::new, vanillaWorldRegistries));
        reportsVanillaPack.addProvider(bindRegistries(BlockListReport::new, vanillaWorldRegistries));
        reportsVanillaPack.addProvider(CommandsReport::new);
        reportsVanillaPack.addProvider(RegistryDumpReport::new);
        reportsVanillaPack.addProvider(PacketReport::new);
        reportsVanillaPack.addProvider(DatapackStructureReport::new);
        reportsVanillaPack.addProvider(JsonRpcApiSchema::new);
        reportsVanillaPack.addProvider(bindRegistries(LootContextReport::new, vanillaWorldRegistries));
        CompletableFuture<RegistrySetBuilder.PatchedRegistries> tradeRebalanceWorldRegistries = TradeRebalanceRegistries.createPatchedWorldRegistries(vanillaWorldRegistries);
        CompletableFuture<RegistrySetBuilder.PatchedRegistries> tradeRebalanceReloadableRegistries = TradeRebalanceRegistries.createPatchedReloadable(tradeRebalanceWorldRegistries.thenApply((v0) -> {
            return v0.full();
        }), thenApplyAsync);
        DataGenerator.PackGenerator tradeRebalancePack = generator.getBuiltinDatapack(server, "trade_rebalance");
        tradeRebalancePack.addProvider(bindRegistries(RegistriesDatapackGenerator::forWorldLayer, tradeRebalanceWorldRegistries.thenApply((v0) -> {
            return v0.patches();
        })));
        tradeRebalancePack.addProvider(bindRegistries(RegistriesDatapackGenerator::forReloadableLayer, tradeRebalanceReloadableRegistries.thenApply((v0) -> {
            return v0.patches();
        })));
        tradeRebalancePack.addProvider(o -> {
            return PackMetadataGenerator.forFeaturePack(o, Component.translatable("dataPack.trade_rebalance.description"), FeatureFlagSet.of(FeatureFlags.TRADE_REBALANCE));
        });
        CompletableFuture<U> thenApply = tradeRebalanceWorldRegistries.thenApply((v0) -> {
            return v0.full();
        });
        tradeRebalancePack.addProvider(bindRegistries(TradeRebalanceEnchantmentTagsProvider::new, thenApply));
        tradeRebalancePack.addProvider(bindRegistries(TradeRebalanceTradeTagsProvider::new, thenApply));
        DataGenerator.PackGenerator redstoneChangesPack = generator.getBuiltinDatapack(server, "redstone_experiments");
        redstoneChangesPack.addProvider(o2 -> {
            return PackMetadataGenerator.forFeaturePack(o2, Component.translatable("dataPack.redstone_experiments.description"), FeatureFlagSet.of(FeatureFlags.REDSTONE_EXPERIMENTS));
        });
        DataGenerator.PackGenerator minecartImprovementsPack = generator.getBuiltinDatapack(server, "minecart_improvements");
        minecartImprovementsPack.addProvider(o3 -> {
            return PackMetadataGenerator.forFeaturePack(o3, Component.translatable("dataPack.minecart_improvements.description"), FeatureFlagSet.of(FeatureFlags.MINECART_IMPROVEMENTS));
        });
    }
}
