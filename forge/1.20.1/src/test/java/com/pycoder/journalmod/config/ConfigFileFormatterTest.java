package com.pycoder.journalmod.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class ConfigFileFormatterTest {
    @Test
    void preservesInlineImageMarkersWhenFormattingPageEntries() {
        String marker = "[[image:journalmod:textures/gui/pages/forest.png]]";
        String input = "pageChapters = [\"Beginnings\":\"Intro\", [\"Forest\":\"Trail "
                + marker + " river\"]]";

        String formatted = ConfigFileFormatter.formatPageChapters(input);

        assertTrue(formatted.contains(marker));
        assertTrue(formatted.contains("\"Forest\":\"Trail " + marker + " river\""));
    }

    @Test
    void doesNotFormatACommentThatMentionsPageChapters() {
        String comment = "# pageChapters = [\"comment only\"]";
        String input = comment + System.lineSeparator()
                + "pageChapters = [\"Chapter\":\"Intro\"]";

        String formatted = ConfigFileFormatter.formatPageChapters(input);

        assertTrue(formatted.startsWith(comment + System.lineSeparator()));
        assertTrue(formatted.contains("pageChapters = [" + System.lineSeparator()));
    }

    @Test
    void doesNotTreatLongerKeysAsPageChapters() {
        String unrelated = "oldPageChapters = [\"untouched\"]";
        String input = unrelated + System.lineSeparator()
                + "pageChapters = [\"Chapter\":\"Intro\"]";

        String formatted = ConfigFileFormatter.formatPageChapters(input);

        assertTrue(formatted.contains(unrelated + System.lineSeparator()));
    }

    @Test
    void leavesPageChaptersArrayWithTomlCommentsUntouched() {
        String input = "pageChapters = [ # keep this explanation"
                + System.lineSeparator()
                + "    \"Chapter\":\"Intro\" # keep this note"
                + System.lineSeparator()
                + "]";

        String formatted = ConfigFileFormatter.formatPageChapters(input);

        org.junit.jupiter.api.Assertions.assertEquals(input, formatted);
    }
}
