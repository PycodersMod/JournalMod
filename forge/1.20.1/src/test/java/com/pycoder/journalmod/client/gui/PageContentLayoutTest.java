package com.pycoder.journalmod.client.gui;

import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageContentLayoutTest {
    private static final ResourceLocation IMAGE = new ResourceLocation("journalmod", "textures/gui/pages/test.png");

    @Test
    void movesAnAtomicImageToTheNextPageWhenItCannotFitAfterText() {
        List<PageContentLayout.Page> pages = PageContentLayout.paginate(List.of(
                line("before"),
                image(100, 75),
                line("after")
        ), 100, 80, 10);

        assertEquals(3, pages.size());
        assertEquals(1, pages.get(0).elements().size());
        assertEquals(0.0, ((PageContentLayout.PlacedImage) pages.get(1).elements().get(0)).y());
        assertEquals(0.0, ((PageContentLayout.PlacedText) pages.get(2).elements().get(0)).y());
    }

    @Test
    void startsFollowingTextOnANewPageWhenImageLeavesExactlyOneLine() {
        List<PageContentLayout.Page> pages = PageContentLayout.paginate(List.of(
                image(100, 70),
                line("after")
        ), 100, 80, 10);

        assertEquals(2, pages.size());
        assertEquals(0.0, ((PageContentLayout.PlacedText) pages.get(1).elements().get(0)).y());
    }

    @Test
    void allowsTextBelowWidthLimitedImageWhenMoreThanOneLineRemains() {
        List<PageContentLayout.Page> pages = PageContentLayout.paginate(List.of(
                image(100, 40),
                line("after")
        ), 100, 80, 10);

        assertEquals(1, pages.size());
        assertEquals(40.0, ((PageContentLayout.PlacedText) pages.get(0).elements().get(1)).y());
    }

    @Test
    void movesFollowingTextWhenImageLeavesExactlyOneLineAfterEarlierText() {
        List<PageContentLayout.Page> pages = PageContentLayout.paginate(List.of(
                line("first"),
                line("second"),
                line("third"),
                image(100, 40),
                line("after")
        ), 100, 80, 10);

        assertEquals(2, pages.size());
        assertEquals(0.0, ((PageContentLayout.PlacedText) pages.get(1).elements().get(0)).y());
    }

    @Test
    void heightLimitedImageOccupiesItsOwnPage() {
        List<PageContentLayout.Page> pages = PageContentLayout.paginate(List.of(
                line("before"),
                image(50, 80),
                line("after")
        ), 100, 80, 10);

        assertEquals(3, pages.size());
        assertEquals(1, pages.get(1).elements().size());
        assertEquals(25.0, ((PageContentLayout.PlacedImage) pages.get(1).elements().get(0)).xOffset());
        assertEquals(80.0, ((PageContentLayout.PlacedImage) pages.get(1).elements().get(0)).height());
    }

    private static PageContentLayout.TextLine line(String value) {
        return new PageContentLayout.TextLine(FormattedCharSequence.forward(value, Style.EMPTY));
    }

    private static PageContentLayout.ImageBlock image(int width, int height) {
        return new PageContentLayout.ImageBlock(IMAGE, width, height);
    }
}
