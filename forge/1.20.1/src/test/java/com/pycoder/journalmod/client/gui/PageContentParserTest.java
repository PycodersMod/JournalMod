package com.pycoder.journalmod.client.gui;

import net.minecraft.resources.ResourceLocation;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageContentParserTest {
    @Test
    void preservesPlainTextAndNewlines() {
        assertEquals(List.of(new PageContentParser.Text("first line\nsecond line")),
                PageContentParser.parse("first line\nsecond line"));
    }

    @Test
    void parsesImageBetweenTextWithoutChangingOrder() {
        assertEquals(List.of(
                        new PageContentParser.Text("before\n"),
                        new PageContentParser.Image(new ResourceLocation("journalmod", "textures/gui/pages/forest.png")),
                        new PageContentParser.Text("\n after")),
                PageContentParser.parse("before\n[[image:journalmod:textures/gui/pages/forest.png]]\n after"));
    }

    @Test
    void parsesAdjacentImagesAndKeepsTextBetweenThem() {
        assertEquals(List.of(
                        new PageContentParser.Image(new ResourceLocation("a", "textures/one.png")),
                        new PageContentParser.Text(" middle "),
                        new PageContentParser.Image(new ResourceLocation("b", "textures/two.png"))),
                PageContentParser.parse("[[image:a:textures/one.png]] middle [[image:b:textures/two.png]]"));
    }

    @Test
    void keepsMalformedImageMarkersAsVisibleLegacyText() {
        String malformed = "left [[image:bad namespace:textures/a.png]] right";
        assertEquals(List.of(new PageContentParser.Text(malformed)), PageContentParser.parse(malformed));
    }

    @Test
    void keepsImageLikeTextWithExtraBracketsVisibleInsteadOfParsingAnInnerMarker() {
        String malformed = "[[[image:journalmod:textures/gui/pages/forest.png]]]";

        assertEquals(List.of(new PageContentParser.Text(malformed)), PageContentParser.parse(malformed));
    }

    @Test
    void keepsNonPngResourceMarkersAsVisibleText() {
        String marker = "[[image:journalmod:textures/gui/pages/movie.gif]]";
        assertEquals(List.of(new PageContentParser.Text(marker)), PageContentParser.parse(marker));
    }

    @Test
    void emptyInputProducesNoContentBlocks() {
        assertEquals(List.of(), PageContentParser.parse(""));
    }
}
