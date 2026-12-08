package com.pycoder.journalmod.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PageEntryParserTest {
    @Test
    void keepsImageResourceColonsInsidePageContent() {
        PageEntryParser.Entry entry = PageEntryParser.parse(
                "\"Forest\":\"Follow the trail [[image:journalmod:textures/gui/pages/forest.png]] to the river.\"");

        assertEquals("Forest", entry.name());
        assertEquals("Follow the trail [[image:journalmod:textures/gui/pages/forest.png]] to the river.", entry.content());
    }

    @Test
    void keepsColonsInsideQuotedNameAndContent() {
        PageEntryParser.Entry parsed = PageEntryParser.parse("\"Chapter: One\":\"A note: with detail\"");

        assertEquals("Chapter: One", parsed.name());
        assertEquals("A note: with detail", parsed.content());
    }

    @Test
    void keepsExistingEscapedCharactersAndLiteralNewlineMarkers() {
        PageEntryParser.Entry parsed = PageEntryParser.parse("\"A\\\"B\":\"Line 1\\nLine 2\"");

        assertEquals("A\\\"B", parsed.name());
        assertEquals("Line 1\\nLine 2", parsed.content());
    }

    @Test
    void preservesFallbackForEntriesWithoutSeparator() {
        PageEntryParser.Entry parsed = PageEntryParser.parse("  Unstructured entry  ");

        assertEquals("Unstructured entry", parsed.name());
        assertEquals("", parsed.content());
    }
}
