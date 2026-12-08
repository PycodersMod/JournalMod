package com.pycoder.journalmod.client.gui;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import com.pycoder.journalmod.JournalMod;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

/** Loads per-instance PNGs into client textures without accepting arbitrary filesystem paths. */
final class PageImageTextureManager {
    private static final long MAX_FILE_BYTES = 16L * 1024L * 1024L;
    private static final int MAX_DIMENSION = 4096;
    private static final Map<ResourceLocation, Optional<LoadedImage>> CACHE = new HashMap<>();

    private PageImageTextureManager() {}

    static Optional<LoadedImage> load(ResourceLocation source) {
        if (!RenderSystem.isOnRenderThread()) {
            return Optional.empty();
        }
        return CACHE.computeIfAbsent(source, PageImageTextureManager::loadUncached);
    }

    static Optional<ResourceLocation> texture(ResourceLocation source) {
        return load(source).map(LoadedImage::texture);
    }

    private static Optional<LoadedImage> loadUncached(ResourceLocation source) {
        Optional<Path> resolved = PageImagePath.resolve(FMLPaths.GAMEDIR.get(), source);
        if (resolved.isEmpty()) {
            return Optional.empty();
        }

        Path path = resolved.get();
        NativeImage nativeImage = null;
        try {
            Path gameRoot = FMLPaths.GAMEDIR.get().toRealPath();
            Path expectedImageDirectory = gameRoot.resolve("journalmod").resolve("images").normalize();
            Path realImageDirectory = expectedImageDirectory.toRealPath();
            Path realImageFile = path.toRealPath();
            if (!realImageDirectory.equals(expectedImageDirectory)
                    || !realImageFile.getParent().equals(realImageDirectory)
                    || !Files.isRegularFile(realImageFile)
                    || Files.size(realImageFile) > MAX_FILE_BYTES) {
                return Optional.empty();
            }
            PageImageLoader.Dimensions headerDimensions = readPngDimensions(realImageFile);
            if (headerDimensions == null) {
                return Optional.empty();
            }
            try (InputStream input = Files.newInputStream(realImageFile)) {
                nativeImage = NativeImage.read(input);
            }
            if (nativeImage.getWidth() != headerDimensions.width()
                    || nativeImage.getHeight() != headerDimensions.height()) {
                nativeImage.close();
                return Optional.empty();
            }

            PageImageLoader.Dimensions dimensions =
                    new PageImageLoader.Dimensions(nativeImage.getWidth(), nativeImage.getHeight());
            ResourceLocation textureId = new ResourceLocation(JournalMod.MOD_ID,
                    "external_pages/" + path.getFileName().toString().replace('.', '_'));
            Minecraft.getInstance().getTextureManager().register(textureId, new DynamicTexture(nativeImage));
            nativeImage = null; // DynamicTexture owns the decoded image.
            return Optional.of(new LoadedImage(textureId, dimensions));
        } catch (IOException | RuntimeException exception) {
            JournalMod.LOGGER.warn("Could not load JournalMod page image {}", source, exception);
            return Optional.empty();
        } finally {
            if (nativeImage != null) {
                nativeImage.close();
            }
        }
    }

    private static PageImageLoader.Dimensions readPngDimensions(Path path) throws IOException {
        try (DataInputStream input = new DataInputStream(Files.newInputStream(path))) {
            byte[] header = input.readNBytes(24);
            if (header.length != 24 || header[0] != (byte) 0x89 || header[1] != 'P'
                    || header[2] != 'N' || header[3] != 'G' || header[12] != 'I'
                    || header[13] != 'H' || header[14] != 'D' || header[15] != 'R') {
                return null;
            }
            ByteBuffer dimensions = ByteBuffer.wrap(header, 16, 8).order(ByteOrder.BIG_ENDIAN);
            int width = dimensions.getInt();
            int height = dimensions.getInt();
            if (width <= 0 || height <= 0 || width > MAX_DIMENSION || height > MAX_DIMENSION) {
                return null;
            }
            return new PageImageLoader.Dimensions(width, height);
        }
    }

    record LoadedImage(ResourceLocation texture, PageImageLoader.Dimensions dimensions) {}
}
