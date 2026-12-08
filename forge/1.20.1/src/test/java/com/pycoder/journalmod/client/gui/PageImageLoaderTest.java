package com.pycoder.journalmod.client.gui;

import org.junit.jupiter.api.Test;
import net.minecraft.resources.ResourceLocation;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageImageLoaderTest {
    private static final ResourceLocation IMAGE = new ResourceLocation("journalmod", "textures/test.png");
    private static final byte[] ONE_PIXEL_PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+jz0sAAAAASUVORK5CYII=");

    @Test
    void loadsPngDimensionsFromTheRequestedResourceAndClosesTheStream() {
        TrackingInputStream input = new TrackingInputStream(ONE_PIXEL_PNG);

        PageImageLoader.Result result = PageImageLoader.load(IMAGE, location -> {
            assertEquals(IMAGE, location);
            return input;
        });

        assertEquals(PageImageLoader.Status.LOADED, result.status());
        assertEquals(new PageImageLoader.Dimensions(1, 1), result.dimensions());
        assertNull(result.failure());
        assertTrue(input.closed);
    }

    @Test
    void reportsAMissingResourceWithoutTreatingItAsLoaded() {
        PageImageLoader.Result result = PageImageLoader.load(IMAGE, location -> null);

        assertEquals(PageImageLoader.Status.MISSING, result.status());
        assertNull(result.dimensions());
        assertNull(result.failure());
    }

    @Test
    void reportsMalformedPngAsInvalidAndPreservesTheCause() {
        PageImageLoader.Result result = PageImageLoader.load(IMAGE,
                location -> new ByteArrayInputStream(new byte[]{1, 2, 3, 4}));

        assertEquals(PageImageLoader.Status.INVALID, result.status());
        assertNull(result.dimensions());
        assertNotNull(result.failure());
    }

    @Test
    void reportsResourceIoFailuresAsInvalid() {
        PageImageLoader.Result result = PageImageLoader.load(IMAGE, location -> {
            throw new IOException("synthetic read failure");
        });

        assertEquals(PageImageLoader.Status.INVALID, result.status());
        assertEquals("synthetic read failure", result.failure().getMessage());
    }

    private static final class TrackingInputStream extends ByteArrayInputStream {
        private boolean closed;

        private TrackingInputStream(byte[] bytes) {
            super(bytes);
        }

        @Override
        public void close() throws IOException {
            this.closed = true;
            super.close();
        }
    }
}
