package com.pycoder.journalmod.client.gui;

import net.minecraft.resources.ResourceLocation;

import java.nio.file.Path;
import java.util.Optional;
import java.util.regex.Pattern;

/** Resolves only flat PNG names under the game's JournalMod image directory. */
final class PageImagePath {
    private static final String NAMESPACE = "journalmod";
    private static final String EXTERNAL_PREFIX = "external/";
    private static final Pattern FILE_NAME = Pattern.compile("[a-z0-9_.-]+\\.png");

    private PageImagePath() {}

    static Optional<Path> resolve(Path gameDirectory, ResourceLocation location) {
        if (!NAMESPACE.equals(location.getNamespace())
                || !location.getPath().startsWith(EXTERNAL_PREFIX)) {
            return Optional.empty();
        }

        String fileName = location.getPath().substring(EXTERNAL_PREFIX.length());
        if (!FILE_NAME.matcher(fileName).matches()) {
            return Optional.empty();
        }

        Path imageDirectory = gameDirectory.resolve("journalmod").resolve("images").toAbsolutePath().normalize();
        Path resolved = imageDirectory.resolve(fileName).normalize();
        if (!imageDirectory.equals(resolved.getParent())) {
            return Optional.empty();
        }
        return Optional.of(resolved);
    }

    static boolean isExternal(ResourceLocation location) {
        return NAMESPACE.equals(location.getNamespace()) && location.getPath().startsWith(EXTERNAL_PREFIX);
    }
}
