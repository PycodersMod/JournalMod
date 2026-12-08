package com.pycoder.journalmod.config;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import javax.imageio.ImageIO;
import java.io.ByteArrayInputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;

class JournalImageDirectoryTest {
    @TempDir Path gameDirectory;

    @Test
    void seedsTheModIconAndAuthorAvatarAsDifferentImages() throws Exception {
        Path images = JournalImageDirectory.initialize(gameDirectory);

        assertEqualsPath(gameDirectory.resolve("journalmod/images"), images);
        byte[] logo = Files.readAllBytes(images.resolve("journalmod_logo.png"));
        byte[] avatar = Files.readAllBytes(images.resolve("pycoder_avatar.png"));
        assertTrue(logo.length > 100);
        assertTrue(Arrays.equals(new byte[]{(byte) 0x89, 'P', 'N', 'G'},
                Arrays.copyOf(logo, 4)));
        assertFalse(Arrays.equals(logo, avatar));
        assertArrayEquals(resource("/assets/journalmod/textures/item/journal_book.png"), logo);
        assertArrayEquals(resource("/logo.png"), avatar);
    }

    @Test
    void advancementTabBackgroundIsOpaqueWhite() throws Exception {
        var image = ImageIO.read(new ByteArrayInputStream(resource(
                "/assets/journalmod/textures/gui/advancements/white.png")));
        assertNotNull(image);
        assertEquals(0xFFFFFFFF, image.getRGB(0, 0));
    }

    @Test
    void migratesOnlyTheOldBundledAvatarThatWasMistakenlySeededAsTheLogo() throws Exception {
        Path images = gameDirectory.resolve("journalmod/images");
        Files.createDirectories(images);
        Files.write(images.resolve("journalmod_logo.png"), resource("/logo.png"));

        JournalImageDirectory.initialize(gameDirectory);

        assertArrayEquals(resource("/assets/journalmod/textures/item/journal_book.png"),
                Files.readAllBytes(images.resolve("journalmod_logo.png")));
        assertArrayEquals(resource("/logo.png"), Files.readAllBytes(images.resolve("pycoder_avatar.png")));
    }

    @Test
    void doesNotOverwriteExistingUserImageFiles() throws Exception {
        Path images = gameDirectory.resolve("journalmod/images");
        Files.createDirectories(images);
        byte[] custom = new byte[]{7, 6, 5, 4};
        Files.write(images.resolve("journalmod_logo.png"), custom);

        JournalImageDirectory.initialize(gameDirectory);

        assertArrayEquals(custom, Files.readAllBytes(images.resolve("journalmod_logo.png")));
        assertTrue(Files.exists(images.resolve("pycoder_avatar.png")));
    }

    private static byte[] resource(String name) throws Exception {
        try (var input = JournalImageDirectoryTest.class.getResourceAsStream(name)) {
            assertNotNull(input, "missing test resource " + name);
            return input.readAllBytes();
        }
    }

    private static void assertEqualsPath(Path expected, Path actual) {
        org.junit.jupiter.api.Assertions.assertEquals(expected.toAbsolutePath().normalize(), actual);
    }
}
