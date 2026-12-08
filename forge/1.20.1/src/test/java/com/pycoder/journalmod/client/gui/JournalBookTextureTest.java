package com.pycoder.journalmod.client.gui;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JournalBookTextureTest {
    @Test
    void textureDimensionsMatchTheScreenSourceRegion() throws IOException {
        try (InputStream texture = getClass().getResourceAsStream(
                "/assets/journalmod/textures/gui/journal_book.png")) {
            assertNotNull(texture, "Journal book GUI texture must be packaged");
            var image = ImageIO.read(texture);

            assertEquals(JournalBookScreen.BOOK_TEXTURE_WIDTH, image.getWidth());
            assertEquals(JournalBookScreen.BOOK_TEXTURE_HEIGHT, image.getHeight());
        }
    }

    @Test
    void bookAndPageItemTexturesArePackagedAtTheirDeclaredDimensions() throws IOException {
        assertTextureDimensions("/assets/journalmod/textures/item/journal_book.png", 32, 32);
        assertTextureDimensions("/assets/journalmod/textures/item/journal_page.png", 32, 32);
    }

    private void assertTextureDimensions(String resourcePath, int expectedWidth, int expectedHeight)
            throws IOException {
        try (InputStream texture = getClass().getResourceAsStream(resourcePath)) {
            assertNotNull(texture, "Journal item texture must be packaged: " + resourcePath);
            var image = ImageIO.read(texture);
            assertNotNull(image, "Journal item texture must decode as PNG: " + resourcePath);
            assertEquals(expectedWidth, image.getWidth());
            assertEquals(expectedHeight, image.getHeight());
        }
    }
}
