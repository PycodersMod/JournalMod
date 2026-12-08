package com.pycoder.journalmod.client.gui;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageImagePathTest {
    @TempDir Path gameDirectory;

    @Test
    void resolvesOnlyTheFlatFileWithinJournalModImages() {
        assertEquals(gameDirectory.resolve("journalmod/images/journalmod_logo.png").toAbsolutePath().normalize(),
                PageImagePath.resolve(gameDirectory,
                        new ResourceLocation("journalmod", "external/journalmod_logo.png")).orElseThrow());
    }

    @Test
    void rejectsOtherNamespacesNestedPathsAndTraversal() {
        assertTrue(PageImagePath.resolve(gameDirectory,
                new ResourceLocation("othermod", "external/image.png")).isEmpty());
        assertTrue(PageImagePath.resolve(gameDirectory,
                new ResourceLocation("journalmod", "external/folder/image.png")).isEmpty());
        assertTrue(PageImagePath.resolve(gameDirectory,
                new ResourceLocation("journalmod", "external/../outside.png")).isEmpty());
        assertTrue(PageImagePath.resolve(gameDirectory,
                new ResourceLocation("journalmod", "textures/gui/image.png")).isEmpty());
    }
}
