package com.pycoder.journalmod.config;

import java.util.ArrayList;
import java.util.List;

/** Source of the fresh-install story and progression examples. */
final class DefaultConfigExamples {
    private DefaultConfigExamples() {}

    static List<Object> pageChapters() {
        List<Object> chapters = new ArrayList<>();

        List<String> chapterOne = new ArrayList<>();
        chapterOne.add("\"Departure\":\"Your adventure begins in a small village.\\nWith hope for the future, you set out on an unknown journey.\\nWhat awaits you ahead?\"");
        chapterOne.add("\"Exploration\":\"You crossed dense forests and climbed steep mountains.\\nThis world is far larger than you imagined.\\nEvery corner may hide a surprise.\"");
        chapters.add("\"Beginnings\":\"Every journey starts with a single step. [[image:journalmod:external/journalmod_logo.png]]\\nThis chapter records the first traces of your adventure.\"");
        chapters.add(chapterOne);

        List<String> chapterTwo = new ArrayList<>();
        chapterTwo.add("\"Discovery\":\"During an unexpected exploration, you discovered an ancient ruin.\\nThe murals on the walls tell stories from long ago.\\nWhat once happened here?\"");
        chapterTwo.add("\"Challenge\":\"The road of adventure is not always smooth.\\nYou faced powerful enemies and endured difficult battles.\\nBut these trials made you stronger.\"");
        chapterTwo.add("\"Growth\":\"After countless hardships, you are no longer the inexperienced novice you once were.\\nYour skills have grown steadily,\\nand your name has begun to spread far and wide.\"");
        chapters.add("\"Trials\":\"The world begins to reveal its dangers and secrets.\\nThese pages record the challenges that shaped you.\"");
        chapters.add(chapterTwo);

        List<String> chapterThree = new ArrayList<>();
        chapterThree.add("\"Secrets\":\"In a hidden corner of the world, you uncovered an astonishing secret.\\nThis secret may change everything.\\nAre you ready to face the truth?\"");
        chapterThree.add("\"Legend\":\"An ancient legend spoke of a relic.\\nIt is said to hold the power to change the world.\\nYou decide to search for this legendary treasure.\"");
        chapterThree.add("\"Finale\":\"Your adventure has finally reached its end.\\nBut this is not the end; it is a new beginning. [[image:journalmod:external/pycoder_avatar.png]]\\nBecause a true adventure never stops.\"");
        chapters.add("\"Legends\":\"Old stories point toward a truth hidden beyond the horizon.\\nThis chapter gathers the final pieces of the tale.\"");
        chapters.add(chapterThree);

        return chapters;
    }

    static List<String> progressionAwards() {
        return List.of(
                "first_page|first_page_collected||task|第一页|首次将任意书页添加到日志书。|minecraft:book",
                "chapter_two|chapter_any_page|2|goal|第二章|首次将第二章的任意书页添加到日志书。|minecraft:writable_book",
                "chapter_three_complete|chapter_complete|3|goal|第三章完成|在日志书中收集齐第三章全部书页。|minecraft:knowledge_book",
                "first_chapter_first_page|page_first_obtained|1|goal|第一章第一节|将第一章第一节 Departure 添加到日志书。|minecraft:paper",
                "all_complete|book_complete||challenge|全部完成|在日志书中收集齐整本书的全部内容。|minecraft:enchanted_book"
        );
    }
}
