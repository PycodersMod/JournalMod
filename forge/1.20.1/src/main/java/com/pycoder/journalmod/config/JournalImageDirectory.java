package com.pycoder.journalmod.config;

import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

/** Creates the instance-local directory used for custom JournalMod page images. */
public final class JournalImageDirectory {
    private static final String DEFAULT_LOGO_RESOURCE = "/assets/journalmod/textures/item/journal_book.png";
    private static final String DEFAULT_AVATAR_RESOURCE = "/logo.png";
    private static final String DEFAULT_LOGO_NAME = "journalmod_logo.png";
    private static final String AVATAR_IMAGE_NAME = "pycoder_avatar.png";

    private JournalImageDirectory() {}

    public static Path initialize() throws IOException {
        return initialize(FMLPaths.GAMEDIR.get());
    }

    static Path initialize(Path gameDirectory) throws IOException {
        Path directory = imageDirectory(gameDirectory);
        Files.createDirectories(directory);
        Path logo = directory.resolve(DEFAULT_LOGO_NAME);
        if (Files.exists(logo) && Arrays.equals(Files.readAllBytes(logo), resourceBytes(DEFAULT_AVATAR_RESOURCE))) {
            copyResource(DEFAULT_LOGO_RESOURCE, logo, true);
        } else {
            copyDefaultIfMissing(DEFAULT_LOGO_RESOURCE, logo);
        }
        copyDefaultIfMissing(DEFAULT_AVATAR_RESOURCE, directory.resolve(AVATAR_IMAGE_NAME));
        return directory;
    }

    public static Path imageDirectory(Path gameDirectory) {
        return gameDirectory.resolve("journalmod").resolve("images").normalize();
    }

    private static void copyDefaultIfMissing(String resourceName, Path destination) throws IOException {
        if (Files.exists(destination)) {
            return;
        }
        copyResource(resourceName, destination, false);
    }

    private static byte[] resourceBytes(String resourceName) throws IOException {
        try (InputStream input = JournalImageDirectory.class.getResourceAsStream(resourceName)) {
            if (input == null) {
                throw new IOException("Bundled JournalMod example image is missing: " + resourceName);
            }
            return input.readAllBytes();
        }
    }

    private static void copyResource(String resourceName, Path destination, boolean replace) throws IOException {
        byte[] bytes = resourceBytes(resourceName);
        try {
            if (replace) Files.write(destination, bytes);
            else Files.write(destination, bytes, java.nio.file.StandardOpenOption.CREATE_NEW);
        } catch (java.nio.file.FileAlreadyExistsException ignored) {
            // Another instance may have initialized the shared game directory concurrently.
        }
    }
}
