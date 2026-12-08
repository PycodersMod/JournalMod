package com.pycoder.journalmod.config;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AdvancementAwardTest {
    @Test
    void parsesOptionalPageAwardAndBuildsStableMilestoneKey() {
        AdvancementAward award = AdvancementAward.parse(
                "page_03|page_first_obtained|3|challenge|Lost Page|Find page three|minecraft:paper").orElseThrow();

        assertEquals("page_first_obtained:3", award.milestoneKey());
        assertEquals("challenge", award.frame());
        assertEquals("Lost Page", award.title());
    }

    @Test
    void acceptsNonTargetMilestonesWithAnEmptyTarget() {
        assertEquals("book_complete", AdvancementAward.parse(
                "complete|book_complete||goal|Complete|Collect all pages|minecraft:book")
                .orElseThrow().milestoneKey());
    }

    @Test
    void rejectsInvalidFrameTargetIconAndPathTraversalId() {
        assertTrue(AdvancementAward.parse("x|book_complete||achievement|T|D|minecraft:book").isEmpty());
        assertTrue(AdvancementAward.parse("x|page_first_obtained|zero|task|T|D|minecraft:book").isEmpty());
        assertTrue(AdvancementAward.parse("../escape|book_complete||task|T|D|minecraft:book").isEmpty());
        assertTrue(AdvancementAward.parse("x|book_complete||task|T|D|not valid").isEmpty());
    }
}
