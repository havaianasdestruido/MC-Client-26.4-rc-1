package net.minecraft.util.filefix.operations;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import net.minecraft.util.filefix.access.FileAccessProvider;
import net.minecraft.util.worldupdate.UpgradeProgress;

/* loaded from: client (1).jar:net/minecraft/util/filefix/operations/ModifyContent.class */
public class ModifyContent implements FileFixOperation {
    private final FileAccessProvider fileAccessProvider;
    private final FixFunction fixFunction;

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/filefix/operations/ModifyContent$FileAccessFunction.class */
    public interface FileAccessFunction {
        FixFunction make(final FileAccessProvider fileAccessProvider);
    }

    @FunctionalInterface
    /* loaded from: client (1).jar:net/minecraft/util/filefix/operations/ModifyContent$FixFunction.class */
    public interface FixFunction {
        void run(final UpgradeProgress upgradeProgress) throws IOException;
    }

    public ModifyContent(final FileAccessProvider fileAccessProvider, final FixFunction fixFunction) {
        this.fileAccessProvider = fileAccessProvider;
        this.fixFunction = fixFunction;
    }

    @Override // net.minecraft.util.filefix.operations.FileFixOperation
    public void fix(final Path baseDirectory, final UpgradeProgress upgradeProgress) throws IOException {
        try {
            try {
                ScopedValue.where(this.fileAccessProvider.baseDirectory(), baseDirectory).run(() -> {
                    try {
                        this.fixFunction.run(upgradeProgress);
                    } catch (IOException e) {
                        throw new UncheckedIOException(e);
                    }
                });
                this.fileAccessProvider.close();
            } catch (UncheckedIOException e) {
                throw e.getCause();
            }
        } catch (Throwable th) {
            this.fileAccessProvider.close();
            throw th;
        }
    }
}
