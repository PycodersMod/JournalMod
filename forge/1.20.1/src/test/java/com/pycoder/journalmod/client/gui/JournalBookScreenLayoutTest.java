package com.pycoder.journalmod.client.gui;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertTrue;

class JournalBookScreenLayoutTest {
    @Test
    void contentAreaEndsBeforeThePageNumberFooter() {
        int contentBottomExclusive = JournalBookScreen.BODY_START_Y
                + JournalBookScreen.BODY_LINES_PER_PAGE * JournalBookScreen.LINE_STEP;

        assertTrue(contentBottomExclusive <= JournalBookScreen.PAGE_NUMBER_Y,
                "Text and full-height images must leave the page-number footer unobstructed");
    }
}
