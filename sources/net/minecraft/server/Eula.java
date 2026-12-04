package net.minecraft.server;

import com.mojang.logging.LogUtils;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.OpenOption;
import java.nio.file.Path;
import java.util.Properties;
import net.minecraft.nbt.SnbtOperations;
import net.minecraft.util.CommonLinks;
import net.minecraft.util.DevUtil;
import org.slf4j.Logger;

/* loaded from: client (1).jar:net/minecraft/server/Eula.class */
public class Eula {
    private static final Logger LOGGER = LogUtils.getLogger();
    private final Path file;
    private final boolean agreed;

    public Eula(final Path file) {
        this.file = file;
        this.agreed = DevUtil.IS_RUNNING_IN_IDE || readFile();
    }

    private boolean readFile() {
        try {
            InputStream input = Files.newInputStream(this.file, new OpenOption[0]);
            Properties properties = new Properties();
            properties.load(input);
            boolean parseBoolean = Boolean.parseBoolean(properties.getProperty("eula", SnbtOperations.BUILTIN_FALSE));
            if (input != null) {
                input.close();
            }
            return parseBoolean;
        } catch (Exception e) {
            LOGGER.warn("Failed to load {}", this.file);
            saveDefaults();
            return false;
        }
    }

    public boolean hasAgreedToEULA() {
        return this.agreed;
    }

    private void saveDefaults() {
        if (DevUtil.IS_RUNNING_IN_IDE) {
            return;
        }
        try {
            OutputStream output = Files.newOutputStream(this.file, new OpenOption[0]);
            Properties properties = new Properties();
            properties.setProperty("eula", SnbtOperations.BUILTIN_FALSE);
            properties.store(output, "By changing the setting below to TRUE you are indicating your agreement to our EULA (" + String.valueOf(CommonLinks.EULA) + ").");
            if (output != null) {
                output.close();
            }
        } catch (Exception e) {
            LOGGER.warn("Failed to save {}", this.file, e);
        }
    }
}
