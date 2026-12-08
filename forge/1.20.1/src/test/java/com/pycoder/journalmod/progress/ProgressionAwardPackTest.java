package com.pycoder.journalmod.progress;

import com.google.gson.JsonParser;
import com.pycoder.journalmod.config.AdvancementAward;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ProgressionAwardPackTest {
    @TempDir Path temporaryDirectory;

    @Test
    void writesPackMetadataAndConfiguredAdvancementTrigger() throws Exception {
        AdvancementAward award = AdvancementAward.parse(
                "page_three|page_first_obtained|3|challenge|Page Three|Find the page|minecraft:paper").orElseThrow();
        AdvancementAward second = AdvancementAward.parse(
                "chapter_two|chapter_any_page|2|goal|Chapter Two|Record a chapter page|minecraft:book").orElseThrow();

        ProgressionAwardPack.writePack(temporaryDirectory, List.of(award, second));

        var meta = JsonParser.parseString(Files.readString(temporaryDirectory.resolve("pack.mcmeta"))).getAsJsonObject();
        var advancement = JsonParser.parseString(Files.readString(temporaryDirectory.resolve(
                "data/journalmod/advancements/user/page_three.json"))).getAsJsonObject();
        var tabRoot = JsonParser.parseString(Files.readString(temporaryDirectory.resolve(
                "data/journalmod/advancements/root.json"))).getAsJsonObject();
        assertEquals(15, meta.getAsJsonObject("pack").get("pack_format").getAsInt());
        assertEquals("JournalMod", tabRoot.getAsJsonObject("display").getAsJsonObject("title").get("text").getAsString());
        assertEquals("journalmod:textures/gui/advancements/white.png",
                tabRoot.getAsJsonObject("display").get("background").getAsString());
        assertEquals("minecraft:impossible", tabRoot.getAsJsonObject("criteria")
                .getAsJsonObject("impossible").get("trigger").getAsString());
        assertEquals("journalmod:root", advancement.get("parent").getAsString());
        var secondAdvancement = JsonParser.parseString(Files.readString(temporaryDirectory.resolve(
                "data/journalmod/advancements/user/chapter_two.json"))).getAsJsonObject();
        assertEquals("journalmod:root", secondAdvancement.get("parent").getAsString());
        assertEquals("challenge", advancement.getAsJsonObject("display").get("frame").getAsString());
        assertTrue(advancement.getAsJsonObject("display").get("hidden").getAsBoolean());
        assertEquals("journalmod:milestone", advancement.getAsJsonObject("criteria")
                .getAsJsonObject("milestone").get("trigger").getAsString());
        assertEquals("page_first_obtained:3", advancement.getAsJsonObject("criteria")
                .getAsJsonObject("milestone").getAsJsonObject("conditions").get("milestone").getAsString());
    }

    @Test
    void emptyAwardsRemoveOnlyGeneratedJournalModAdvancementsAndLeaveNoTab() throws Exception {
        Path generated = temporaryDirectory.resolve("data/journalmod/advancements/user/old.json");
        Path root = temporaryDirectory.resolve("data/journalmod/advancements/root.json");
        Path manual = temporaryDirectory.resolve("data/journalmod/advancements/manual/keep.json");
        Path vanilla = temporaryDirectory.resolve("data/minecraft/advancements/story/root.json");
        Files.createDirectories(generated.getParent());
        Files.createDirectories(manual.getParent());
        Files.createDirectories(vanilla.getParent());
        Files.writeString(generated, "{}");
        Files.writeString(root, "{}");
        Files.writeString(manual, "{\"keep\":true}");
        Files.writeString(vanilla, "{\"vanilla\":true}");

        ProgressionAwardPack.writePack(temporaryDirectory, List.of());

        assertFalse(Files.exists(generated));
        assertFalse(Files.exists(root));
        assertEquals("{\"keep\":true}", Files.readString(manual));
        assertEquals("{\"vanilla\":true}", Files.readString(vanilla));
        assertTrue(Files.exists(temporaryDirectory.resolve("pack.mcmeta")));
    }

    @Test
    void duplicateAdvancementIdsDoNotSilentlyReplaceAnEarlierAward() {
        List<AdvancementAward> awards = ProgressionAwardPack.parseAwards(List.of(
                "same_id|book_first_obtained||task|Book|Obtain a book|minecraft:book",
                "same_id|book_complete||goal|Complete|Collect all pages|minecraft:paper",
                "unique_id|first_page_collected||task|First Page|Record a page|minecraft:paper"));

        assertEquals(List.of("unique_id"), awards.stream().map(AdvancementAward::id).toList());
    }

    @Test
    void generationLeavesSeparateManualAdvancementFilesUntouched() throws Exception {
        Path advancementDirectory = temporaryDirectory.resolve("data/journalmod/advancements/manual");
        Files.createDirectories(advancementDirectory);
        Path custom = advancementDirectory.resolve("custom.json");
        Files.writeString(custom, "{\"custom\":true}");

        ProgressionAwardPack.writePack(temporaryDirectory, List.of(AdvancementAward.parse(
                "generated|book_complete||goal|Complete|Collect all pages|minecraft:book").orElseThrow()));

        assertEquals("{\"custom\":true}", Files.readString(custom));
        assertTrue(Files.exists(temporaryDirectory.resolve("data/journalmod/advancements/user/generated.json")));
    }
}
