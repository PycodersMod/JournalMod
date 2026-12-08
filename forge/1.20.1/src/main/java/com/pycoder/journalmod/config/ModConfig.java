package com.pycoder.journalmod.config;

import net.minecraftforge.common.ForgeConfigSpec;
import net.minecraftforge.common.ForgeConfigSpec.ConfigValue;
import net.minecraftforge.common.ForgeConfigSpec.BooleanValue;

import java.util.ArrayList;
import java.util.List;

public class ModConfig {
    public static final ForgeConfigSpec.Builder BUILDER = new ForgeConfigSpec.Builder();
    public static final ForgeConfigSpec SPEC;

    public static final ConfigValue<String> JOURNAL_BOOK_NAME;
    public static final ConfigValue<String> COVER_TITLE;
    public static final ConfigValue<String> INTRODUCTION_TEXT;
    public static final ConfigValue<List<? extends Object>> PAGE_CHAPTERS;
    public static final BooleanValue JOURNAL_ITEM_FIRE_RESISTANCE;
    public static final BooleanValue JOURNAL_ITEM_LAVA_RESISTANCE;
    public static final BooleanValue JOURNAL_ITEM_VOID_RESISTANCE;
    public static final BooleanValue JOURNAL_BOOK_SPACE_ENABLED;
    public static final ConfigValue<List<? extends String>> PROGRESSION_AWARDS;

    static {
        BUILDER.push("General Settings");

        JOURNAL_BOOK_NAME = BUILDER
                .comment("日志书在游戏中的默认名称 / Default name of the journal book in game")
                .define("journalBookName", "Journal Book");

        COVER_TITLE = BUILDER
                .comment("显示在日志书封面上的标题 / Title shown on the journal book cover")
                .define("coverTitle", "Adventure Log");

        INTRODUCTION_TEXT = BUILDER
                .comment("日志书简介（使用 \\n 换行）/ Journal introduction text (use \\n for line breaks)")
                .define("introductionText", "This is a journal that records your adventures.\\nCollect the scattered pages found across the world to unlock more content.\\n\\nGood luck, adventurer!");

        JOURNAL_ITEM_FIRE_RESISTANCE = BUILDER
                .comment("日志书和书页掉落后是否免疫火焰伤害 / Whether dropped journal books and pages survive fire damage.")
                .define("fireResistance", false);
        JOURNAL_ITEM_LAVA_RESISTANCE = BUILDER
                .comment("日志书和书页掉落后是否免疫熔岩伤害 / Whether dropped journal books and pages survive lava.")
                .define("lavaResistance", false);
        JOURNAL_ITEM_VOID_RESISTANCE = BUILDER
                .comment("日志书和书页掉入虚空后是否漂浮在当前维度的最低建筑高度上方 / Whether dropped journal books and pages float above the dimension's minimum build height.")
                .define("voidResistance", false);

        JOURNAL_BOOK_SPACE_ENABLED = BUILDER
                .comment("启用绑定到玩家的日志书空间；首次右键会消耗一本日志书以激活空间 / Enables the player-bound Journal Book Space; the first right-click consumes one Journal Book to activate it.")
                .define("journalBookSpaceEnabled", false);

        BUILDER.pop();

        BUILDER.push("Page Settings");

        PAGE_CHAPTERS = BUILDER
                .comment("按章节分组的日志书页面。/ Journal pages grouped by chapter.",
                        "外层列表交替包含章节信息和该章节的页面列表。/ The outer list alternates between chapter info and chapter page lists.",
                        "章节信息依次填写章节名称和章节简介。/ Enter the chapter name and introduction in that order.",
                        "每个章节信息后面的内层列表包含该章节的页面。/ Each following inner list contains the pages for that chapter.",
                        "页面依次填写页面名称和页面内容。/ Enter the page name and content in that order.",
                        "章节简介和页面内容使用 \\n 换行。/ Use \\n for line breaks in chapter introductions and page content.",
                        "图片标记示例：[[image:journalmod:external/example.png]]；图片放在游戏实例目录的 journalmod/images 文件夹中。/ Image marker example: [[image:journalmod:external/example.png]]; place PNG files in the instance's journalmod/images folder.",
                        "图片仅接受该文件夹内的单层 PNG 文件名，不支持任意绝对路径。/ Images are limited to flat PNG filenames in that folder; arbitrary absolute paths are not supported.")
                .defineList("pageChapters", DefaultConfigExamples.pageChapters(), ModConfig::isChapterEntry);

        PROGRESSION_AWARDS = BUILDER
                .comment("可选的自定义进度条目，共 7 项：1 id | 2 trigger | 3 target | 4 frame | 5 title | 6 description | 7 icon。/ Optional custom advancement entries with 7 fields: 1 id | 2 trigger | 3 target | 4 frame | 5 title | 6 description | 7 icon.",
                        "示例：first_page|first_page_collected||task|第一页|首次收录书页|minecraft:book。连续的 || 表示第 3 项 target 留空；task 是第 4 项 frame。/ Example: first_page|first_page_collected||task|First Page|Record a page|minecraft:book. The adjacent || means field 3 (target) is blank; task is field 4 (frame).",
                        "触发类型含义：book_first_obtained=首次获得日志书（空间模式为首次激活）；page_first_obtained=指定书页首次被收录；chapter_any_page=指定章节首次收录任意一页。/ Trigger meanings: book_first_obtained=first Journal Book obtained (or first Space activation); page_first_obtained=specified page first recorded; chapter_any_page=first page recorded from the specified chapter.",
                        "chapter_complete=指定章节的全部已配置书页均被收录；first_page_collected=首次收录任意书页；book_complete=全部已配置书页均被收录。拾取书页本身不触发任何书页进度。/ chapter_complete=all configured pages in the specified chapter are recorded; first_page_collected=first page recorded; book_complete=all configured pages recorded. Picking up a page alone never triggers page progress.",
                        "target 规则：page_first_obtained 填书页 ID；chapter_any_page/chapter_complete 填从 1 开始的章节编号；book_first_obtained/first_page_collected/book_complete 必须留空，因为它们不对应单个页面或章节。必填目标缺失或不应填写目标却填写时，该条目无效。/ target rules: page_first_obtained takes a page ID; chapter_any_page/chapter_complete take a one-based chapter number; book_first_obtained/first_page_collected/book_complete must be blank because they do not target one page or chapter. An entry is invalid if a required target is missing or an unused target is supplied.",
                        "进度 ID 必须唯一；重复 ID 的所有条目都会被忽略并输出警告。/ Award IDs must be unique; every entry sharing a duplicate ID is ignored with a warning.",
                        "进度框类型：task、goal、challenge。留空列表则不添加 JournalMod 进度。/ Frames: task, goal, challenge. Leave the list empty to add no JournalMod advancements.",
                        "图标填写物品 ID，例如 minecraft:book。/ The icon is an item ID such as minecraft:book.")
                .defineListAllowEmpty("progressionAwards", DefaultConfigExamples.progressionAwards(),
                        value -> value instanceof String text && AdvancementAward.parse(text).isPresent());

        BUILDER.pop();

        SPEC = BUILDER.build();
    }

    public static int getPageCount() {
        return getPages().size();
    }

    public static String getPageName(int id) {
        PageEntry page = getPage(id);
        if (page != null) {
            return page.name();
        }
        return "Unknown Page #" + id;
    }

    public static String getPageContent(int id) {
        PageEntry page = getPage(id);
        if (page != null) {
            return page.content().replace("\\n", "\n");
        }
        return "The contents of this page have been lost...";
    }

    public static List<ChapterEntry> getChapters() {
        List<ChapterEntry> chapters = new ArrayList<>();
        PageEntryParser.Entry currentChapter = null;
        int pageId = 1;

        for (Object chapterConfig : PAGE_CHAPTERS.get()) {
            if (chapterConfig instanceof String chapterInfo) {
                currentChapter = PageEntryParser.parse(chapterInfo);
                continue;
            }
            if (!(chapterConfig instanceof List<?> pageConfigs)) {
                continue;
            }

            List<PageEntry> pages = new ArrayList<>();
            for (Object pageConfig : pageConfigs) {
                if (!(pageConfig instanceof String pageText)) {
                    continue;
                }
                PageEntryParser.Entry parsed = PageEntryParser.parse(pageText);
                pages.add(new PageEntry(pageId, parsed.name(), parsed.content()));
                pageId++;
            }

            String chapterName = currentChapter != null ? currentChapter.name() : "Chapter " + (chapters.size() + 1);
            String chapterIntroduction = currentChapter != null ? currentChapter.content() : "";
            chapters.add(new ChapterEntry(chapters.size() + 1, chapterName, chapterIntroduction, pages));
            currentChapter = null;
        }

        return chapters;
    }

    public static List<PageEntry> getPages() {
        List<PageEntry> pages = new ArrayList<>();
        for (ChapterEntry chapter : getChapters()) {
            pages.addAll(chapter.pages());
        }
        return pages;
    }

    public static int getChapterNumberForPage(int pageId) {
        for (ChapterEntry chapter : getChapters()) {
            for (PageEntry page : chapter.pages()) {
                if (page.id() == pageId) {
                    return chapter.number();
                }
            }
        }
        return 1;
    }

    public static List<Integer> getChapterPageIds(int chapterNumber) {
        for (ChapterEntry chapter : getChapters()) {
            if (chapter.number() == chapterNumber) {
                return chapter.pages().stream().map(PageEntry::id).toList();
            }
        }
        return List.of();
    }

    public static String getIntroduction() {
        return INTRODUCTION_TEXT.get().replace("\\n", "\n");
    }

    public static String getCoverTitle() {
        return COVER_TITLE.get();
    }

    public static String getJournalBookName() {
        return JOURNAL_BOOK_NAME.get();
    }

    private static PageEntry getPage(int id) {
        for (PageEntry page : getPages()) {
            if (page.id() == id) {
                return page;
            }
        }
        return null;
    }

    private static boolean isChapterEntry(Object obj) {
        if (obj instanceof String) {
            return true;
        }
        if (!(obj instanceof List<?> list)) {
            return false;
        }
        for (Object entry : list) {
            if (!(entry instanceof String)) {
                return false;
            }
        }
        return true;
    }

    public record ChapterEntry(int number, String name, String introduction, List<PageEntry> pages) {}

    public record PageEntry(int id, String name, String content) {}
}
