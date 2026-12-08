package com.pycoder.journalmod.client.gui;

import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class PageContentPaginatorTest {
    private static final ResourceLocation IMAGE =
            new ResourceLocation("journalmod", "textures/gui/pages/forest.png");

    @Test
    void laysOutTextImageAndFollowingTextInSourceOrder() {
        List<PageContentLayout.Page> pages = PageContentPaginator.paginate(
                "before [[image:journalmod:textures/gui/pages/forest.png]] after",
                PageContentPaginatorTest::oneLine,
                location -> Optional.of(new PageImageLoader.Dimensions(100, 40)),
                100, 80, 10);

        assertEquals(1, pages.size());
        List<PageContentLayout.PlacedElement> elements = pages.get(0).elements();
        assertEquals(3, elements.size());
        assertInstanceOf(PageContentLayout.PlacedText.class, elements.get(0));
        PageContentLayout.PlacedImage image = assertInstanceOf(PageContentLayout.PlacedImage.class, elements.get(1));
        assertEquals(IMAGE, image.resource());
        assertEquals(10.0, image.y());
        PageContentLayout.PlacedText after = assertInstanceOf(PageContentLayout.PlacedText.class, elements.get(2));
        assertEquals(50.0, after.y());
    }

    @Test
    void keepsMissingImageMarkerAsTextAndContinuesThePage() {
        List<String> wrapped = new ArrayList<>();
        List<PageContentLayout.Page> pages = PageContentPaginator.paginate(
                "before [[image:journalmod:textures/gui/pages/forest.png]] after",
                text -> {
                    wrapped.add(text);
                    return oneLine(text);
                },
                location -> Optional.empty(),
                100, 80, 10);

        assertEquals(1, pages.size());
        assertEquals(3, pages.get(0).elements().size());
        assertInstanceOf(PageContentLayout.PlacedText.class, pages.get(0).elements().get(0));
        assertInstanceOf(PageContentLayout.PlacedText.class, pages.get(0).elements().get(1));
        assertInstanceOf(PageContentLayout.PlacedText.class, pages.get(0).elements().get(2));
        assertEquals("before ", wrapped.get(0));
        assertEquals("[[image:journalmod:textures/gui/pages/forest.png]]", wrapped.get(1));
        assertEquals(" after", wrapped.get(2));
    }

    @Test
    void expandsEscapedNewlineMarkersBeforeWrappingText() {
        List<PageContentLayout.Page> pages = PageContentPaginator.paginate(
                "first\\nsecond", PageContentPaginatorTest::splitLines,
                location -> Optional.empty(), 100, 80, 10);

        assertEquals(1, pages.size());
        List<PageContentLayout.PlacedElement> elements = pages.get(0).elements();
        assertEquals(2, elements.size());
        assertEquals(0.0, ((PageContentLayout.PlacedText) elements.get(0)).y());
        assertEquals(10.0, ((PageContentLayout.PlacedText) elements.get(1)).y());
    }

    private static List<FormattedCharSequence> oneLine(String text) {
        return List.of(FormattedCharSequence.forward(text, Style.EMPTY));
    }

    private static List<FormattedCharSequence> splitLines(String text) {
        return java.util.Arrays.stream(text.split("\\n", -1)).map(PageContentPaginatorTest::oneLine)
                .flatMap(List::stream).toList();
    }
}
