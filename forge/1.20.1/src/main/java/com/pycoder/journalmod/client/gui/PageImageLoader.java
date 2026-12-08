package com.pycoder.journalmod.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.resources.ResourceLocation;

import java.io.IOException;
import java.io.InputStream;

/** Loads and validates PNG dimensions from a Minecraft resource source. */
final class PageImageLoader {
    private PageImageLoader() {}

    static Result load(ResourceLocation location, ResourceOpener opener) {
        try (InputStream input = opener.open(location)) {
            if (input == null) {
                return new Result(Status.MISSING, null, null);
            }

            try (NativeImage image = NativeImage.read(input)) {
                return new Result(Status.LOADED, new Dimensions(image.getWidth(), image.getHeight()), null);
            }
        } catch (IOException | RuntimeException exception) {
            return new Result(Status.INVALID, null, exception);
        }
    }

    @FunctionalInterface
    interface ResourceOpener {
        /** Returns null when the resource does not exist. */
        InputStream open(ResourceLocation location) throws IOException;
    }

    enum Status {
        LOADED,
        MISSING,
        INVALID
    }

    record Dimensions(int width, int height) {
        Dimensions {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("PNG dimensions must be positive");
            }
        }
    }

    record Result(Status status, Dimensions dimensions, Exception failure) {}
}
