package com.pycoder.journalmod.client.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PageImageLayoutTest {
    @Test
    void heightLimitedImageFillsPageHeightAndIsCentered() {
        PageImageLayout.Fit fit = PageImageLayout.fit(100, 80, 50, 80);

        assertEquals(1.0, fit.scale());
        assertEquals(50.0, fit.width());
        assertEquals(80.0, fit.height());
        assertEquals(25.0, fit.offsetX());
        assertTrue(fit.fillsHeight());
        assertFalse(fit.canTextFollow(10));
    }

    @Test
    void widthLimitedImageFillsWidthAndAllowsTextOnlyWhenRemainderExceedsLine() {
        PageImageLayout.Fit fit = PageImageLayout.fit(100, 80, 100, 40);

        assertEquals(1.0, fit.scale());
        assertEquals(100.0, fit.width());
        assertEquals(40.0, fit.height());
        assertEquals(0.0, fit.offsetX());
        assertFalse(fit.fillsHeight());
        assertTrue(fit.canTextFollow(10));

        PageImageLayout.Fit exactLineRemainder = PageImageLayout.fit(100, 50, 100, 40);
        assertEquals(10.0, exactLineRemainder.remainingHeight());
        assertFalse(exactLineRemainder.canTextFollow(10));

        PageImageLayout.Fit lessThanLine = PageImageLayout.fit(100, 49, 100, 40);
        assertFalse(lessThanLine.canTextFollow(10));
    }

    @Test
    void usesTheMinimumScaleForWideTallAndSquareImages() {
        PageImageLayout.Fit wide = PageImageLayout.fit(100, 80, 400, 100);
        assertEquals(0.25, wide.scale());
        assertEquals(100.0, wide.width());
        assertEquals(25.0, wide.height());

        PageImageLayout.Fit tall = PageImageLayout.fit(100, 80, 50, 200);
        assertEquals(0.4, tall.scale());
        assertEquals(20.0, tall.width());
        assertEquals(80.0, tall.height());

        PageImageLayout.Fit square = PageImageLayout.fit(100, 80, 100, 100);
        assertEquals(0.8, square.scale());
        assertEquals(80.0, square.width());
        assertEquals(80.0, square.height());
    }

    @Test
    void rejectsNonPositiveAndNonFiniteDimensions() {
        assertThrows(IllegalArgumentException.class, () -> PageImageLayout.fit(0, 80, 20, 20));
        assertThrows(IllegalArgumentException.class, () -> PageImageLayout.fit(100, 80, 20, 0));
        assertThrows(IllegalArgumentException.class, () -> PageImageLayout.fit(Double.NaN, 80, 20, 20));
        assertThrows(IllegalArgumentException.class, () -> PageImageLayout.fit(100, 80, Double.POSITIVE_INFINITY, 20));
    }
}
