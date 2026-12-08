package com.pycoder.journalmod.config;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class DefaultConfigExamplesTest {
    @Test
    void suppliesAllRequestedAdvancementFramesAndMilestones() {
        List<AdvancementAward> awards = DefaultConfigExamples.progressionAwards().stream()
                .map(AdvancementAward::parse)
                .map(java.util.Optional::orElseThrow)
                .toList();

        assertEquals(5, awards.size());
        assertTrue(awards.stream().anyMatch(a -> a.trigger().key().equals("first_page_collected")
                && a.frame().equals("task") && a.title().equals("第一页")));
        assertTrue(awards.stream().anyMatch(a -> a.trigger().key().equals("chapter_any_page")
                && a.target() == 2 && a.frame().equals("goal") && a.title().equals("第二章")));
        assertTrue(awards.stream().anyMatch(a -> a.trigger().key().equals("chapter_complete")
                && a.target() == 3 && a.frame().equals("goal") && a.title().equals("第三章完成")));
        assertTrue(awards.stream().anyMatch(a -> a.trigger().key().equals("page_first_obtained")
                && a.target() == 1 && a.frame().equals("goal") && a.title().equals("第一章第一节")));
        assertTrue(awards.stream().anyMatch(a -> a.trigger().key().equals("book_complete")
                && a.frame().equals("challenge") && a.title().equals("全部完成")));
    }

    @Test
    void placesTheModLogoAndAvatarAfterTheirRequestedSentences() {
        List<String> entries = flatten(DefaultConfigExamples.pageChapters());

        assertTrue(entries.stream().anyMatch(value -> value.contains(
                "Every journey starts with a single step. [[image:journalmod:external/journalmod_logo.png]]")));
        assertTrue(entries.stream().anyMatch(value -> value.contains(
                "But this is not the end; it is a new beginning. [[image:journalmod:external/pycoder_avatar.png]]")));
    }

    private static List<String> flatten(List<?> entries) {
        List<String> result = new ArrayList<>();
        for (Object entry : entries) {
            if (entry instanceof String text) result.add(text);
            else if (entry instanceof List<?> nested) result.addAll(flatten(nested));
        }
        return result;
    }
}
