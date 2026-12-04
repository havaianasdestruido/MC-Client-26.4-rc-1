package net.minecraft.client.gui.screens.options;

import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;
import net.minecraft.client.OptionInstance;
import net.minecraft.client.Options;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;

/* loaded from: client (1).jar:net/minecraft/client/gui/screens/options/SoundOptionsScreen.class */
public class SoundOptionsScreen extends OptionsSubScreen {
    private static final Component TITLE = Component.translatable("options.sounds.title");

    public SoundOptionsScreen(final Screen lastScreen, final Options options) {
        super(lastScreen, options, TITLE);
    }

    @Override // net.minecraft.client.gui.screens.options.OptionsSubScreen
    protected void addOptions() {
        this.list.addBig(this.options.getSoundSourceOptionInstance(SoundSource.MASTER));
        this.list.addSmall(getAllSoundOptionsExceptMaster());
        this.list.addBig(this.options.soundDevice());
        this.list.addSmall(this.options.showSubtitles(), this.options.directionalAudio());
        this.list.addSmall(this.options.musicFrequency(), this.options.musicToast());
    }

    private OptionInstance<?>[] getAllSoundOptionsExceptMaster() {
        Stream filter = Arrays.stream(SoundSource.values()).filter(s -> {
            return s != SoundSource.MASTER;
        });
        Options options = this.options;
        Objects.requireNonNull(options);
        return (OptionInstance[]) filter.map(this::getSoundSourceOptionInstance).toArray(x$0 -> {
            return new OptionInstance[x$0];
        });
    }
}
