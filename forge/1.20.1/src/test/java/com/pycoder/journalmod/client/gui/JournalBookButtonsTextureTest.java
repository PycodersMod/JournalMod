package com.pycoder.journalmod.client.gui;

import org.junit.jupiter.api.Test;

import javax.imageio.ImageIO;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class JournalBookButtonsTextureTest {
    @Test
    void providesThreeBookStyleIconsWithSeparateHoverRows() throws IOException {
        try (InputStream input = getClass().getResourceAsStream(
                "/assets/journalmod/textures/gui/journal_book_buttons.png")) {
            assertNotNull(input, "custom JournalMod button texture must be packaged");
            BufferedImage image = ImageIO.read(input);
            assertNotNull(image, "custom button texture must be a readable PNG");
            assertEquals(72, image.getWidth());
            assertEquals(48, image.getHeight());
            assertNotEquals(255, image.getRGB(0, 0) >>> 24,
                    "rounded book-button corners must retain their soft transparent edge");

            for (int iconX : new int[]{0, 24, 48}) {
                assertNotNull(firstVisiblePixel(image, iconX, 0, 24, 24),
                        "normal icon must contain visible pixels");
                assertNotNull(firstVisiblePixel(image, iconX, 24, 24, 24),
                        "hover icon must contain visible pixels");
                assertNotEquals(image.getRGB(iconX + 3, 3), image.getRGB(iconX + 3, 27),
                        "normal and hover rows must have distinct button backgrounds");
            }
        }
    }

    private static int[] firstVisiblePixel(BufferedImage image, int startX, int startY, int width, int height) {
        for (int y = startY; y < startY + height; y++) {
            for (int x = startX; x < startX + width; x++) {
                if ((image.getRGB(x, y) >>> 24) != 0) {
                    return new int[]{x, y};
                }
            }
        }
        return null;
    }
}
