package dev.zprestige.modinjector;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.FileAttribute;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.api.ClientModInitializer;

public final class PrestigeModInjector implements ClientModInitializer {

    private static final String NATIVE_ROOT = "/native/windows-x86-64/";
    private static final String BOOTSTRAP_DLL = "PrestigeModBootstrap.dll";
    private static final List<String> NATIVE_DLLS =
            List.of("PrestigeModBootstrap.dll", "msvcp140.dll", "vcruntime140.dll", "vcruntime140_1.dll");

    public void onInitializeClient() {
        System.load(extractBootstrap());
    }

    /**
     * Extracts the native DLLs bundled in the mod jar into a temporary
     * directory and returns the absolute path of the bootstrap DLL.
     */
    private static String extractBootstrap() {
        Path dir = null;
        List<String> nativeDlls = new ArrayList<>(NATIVE_DLLS);
        // Optional Virtualizer SDK, only staged if present in the jar.
        if (PrestigeModInjector.class.getResource(NATIVE_ROOT + "VirtualizerSDK64.dll") != null) {
            nativeDlls.add("VirtualizerSDK64.dll");
        }
        List<Path> written = new ArrayList<>(nativeDlls.size());
        try {
            dir = Files.createTempDirectory("prestige-native-", new FileAttribute[0]);
            for (String name : nativeDlls) {
                Path target = dir.resolve(name);
                try (InputStream in = PrestigeModInjector.class.getResourceAsStream(NATIVE_ROOT + name)) {
                    if (in == null) {
                        throw new IOException("missing embedded native resource " + NATIVE_ROOT + name
                                + " (the mod jar was built without staged native artifacts)");
                    }
                    try (OutputStream out = Files.newOutputStream(target,
                            StandardOpenOption.CREATE_NEW, StandardOpenOption.WRITE)) {
                        in.transferTo(out);
                    }
                }
                written.add(target);
            }
            registerCleanup(dir, written);
            return dir.resolve(BOOTSTRAP_DLL).toAbsolutePath().toString();
        } catch (IOException | RuntimeException e) {
            deleteQuietly(dir, written);
            UnsatisfiedLinkError error = new UnsatisfiedLinkError(
                    "Prestige native bootstrap could not be prepared: " + e.getMessage());
            error.initCause(e);
            throw error;
        }
    }

    private static void registerCleanup(Path dir, List<Path> files) {
        dir.toFile().deleteOnExit();
        for (Path file : files) {
            file.toFile().deleteOnExit();
        }
        Runtime.getRuntime().addShutdownHook(new Thread(() -> deleteQuietly(dir, files), "prestige-native-cleanup"));
    }

    private static void deleteQuietly(Path dir, List<Path> files) {
        for (Path file : files) {
            try {
                Files.deleteIfExists(file);
            } catch (IOException ignored) {
            }
        }
        if (dir != null) {
            try {
                Files.deleteIfExists(dir);
            } catch (IOException ignored) {
            }
        }
    }
}
