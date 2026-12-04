package net.minecraft.client.data;

import java.io.IOException;
import java.nio.file.Path;
import java.nio.file.Paths;
import joptsimple.AbstractOptionSpec;
import joptsimple.ArgumentAcceptingOptionSpec;
import joptsimple.OptionParser;
import joptsimple.OptionSet;
import joptsimple.OptionSpecBuilder;
import net.minecraft.SharedConstants;
import net.minecraft.SuppressForbidden;
import net.minecraft.client.ClientBootstrap;
import net.minecraft.client.data.models.EquipmentAssetProvider;
import net.minecraft.client.data.models.ModelProvider;
import net.minecraft.client.data.models.WaypointStyleProvider;
import net.minecraft.data.DataGenerator;
import net.minecraft.server.Bootstrap;
import net.minecraft.util.Util;

/* loaded from: client (1).jar:net/minecraft/client/data/Main.class */
public class Main {
    @SuppressForbidden(reason = "System.out needed before bootstrap")
    public static void main(final String[] args) throws IOException {
        SharedConstants.tryDetectVersion();
        OptionParser parser = new OptionParser();
        AbstractOptionSpec forHelp = parser.accepts("help", "Show the help menu").forHelp();
        OptionSpecBuilder accepts = parser.accepts("client", "Include client generators");
        OptionSpecBuilder accepts2 = parser.accepts("all", "Include all generators");
        ArgumentAcceptingOptionSpec defaultsTo = parser.accepts("output", "Output folder").withRequiredArg().defaultsTo("generated", new String[0]);
        OptionSet optionSet = parser.parse(args);
        if (optionSet.has(forHelp) || !optionSet.hasOptions()) {
            parser.printHelpOn(System.out);
            return;
        }
        Path output = Paths.get((String) defaultsTo.value(optionSet), new String[0]);
        boolean allOptions = optionSet.has(accepts2);
        boolean client = allOptions || optionSet.has(accepts);
        Bootstrap.bootStrap();
        ClientBootstrap.bootstrap();
        DataGenerator generator = new DataGenerator.Cached(output, SharedConstants.getCurrentVersion(), true);
        addClientProviders(generator, client);
        generator.run();
        Util.shutdownExecutors();
    }

    public static void addClientProviders(final DataGenerator generator, final boolean client) {
        DataGenerator.PackGenerator clientVanillaPack = generator.getVanillaPack(client);
        clientVanillaPack.addProvider(ModelProvider::new);
        clientVanillaPack.addProvider(EquipmentAssetProvider::new);
        clientVanillaPack.addProvider(WaypointStyleProvider::new);
        clientVanillaPack.addProvider(AtlasProvider::new);
    }
}
