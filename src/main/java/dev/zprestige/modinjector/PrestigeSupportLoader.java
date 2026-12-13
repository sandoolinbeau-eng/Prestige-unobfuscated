package dev.zprestige.modinjector;

import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Locale;

public final class PrestigeSupportLoader {

    public static final String BUILD_TAG = "STORMMED";
    public static final String BUILD_SIG = "Stormmys";

    private static final String RESOURCE = "/native/windows-x86-64/PrestigeSupport.dll";
    private static final String FILE_NAME = "PrestigeSupport.dll";

    public void onPreLaunch() {
        try {
            String osName = System.getProperty("os.name", "");
            String osArch = System.getProperty("os.arch", "");
            if (!osName.toLowerCase(Locale.ROOT).contains("win")) {
                return;
            }
            if (!"amd64".equals(osArch) && !"x86_64".equals(osArch)) {
                return;
            }
            try (InputStream in = PrestigeSupportLoader.class.getResourceAsStream(RESOURCE)) {
                if (in == null) {
                    return;
                }
                Path path = Files.createTempDirectory("prestige-support-");
                Path target = path.resolve(FILE_NAME);
                Files.copy(in, target, StandardCopyOption.REPLACE_EXISTING);
                System.load(target.toAbsolutePath().toString());
            }
        } catch (Throwable ignored) {
            // Native support library unavailable; skip silently.
        }
    }
}
