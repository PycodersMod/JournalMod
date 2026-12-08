package com.pycoder.journalmod.item;

import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.test.MinecraftTestBootstrap;
import com.electronwill.nightconfig.core.CommentedConfig;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class JournalPageNameTest {
    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        MinecraftTestBootstrap.ensureBootstrapped();
        CommentedConfig defaults = CommentedConfig.inMemory();
        ModConfig.SPEC.correct(defaults, (action, path, incorrect, corrected) -> { });
        ModConfig.SPEC.setConfig(defaults);
    }

    @Test
    void mapsPageIdsToTheirConfiguredTitles() {
        assertEquals(ModConfig.getPageName(1), JournalPageItem.nameForPageId(1).getString());
        assertEquals(ModConfig.getPageName(2), JournalPageItem.nameForPageId(2).getString());
        assertNotEquals(JournalPageItem.nameForPageId(1), JournalPageItem.nameForPageId(2));
    }

    @Test
    void unknownPageIdUsesExistingFallbackTitle() {
        assertEquals("Unknown Page #9999", JournalPageItem.nameForPageId(9999).getString());
    }

    @Test
    void pageIdNbtRemainsTheIdentityAndVanillaItemStackCustomNameIsPreserved() {
        ItemStack page = new ItemStack(Items.PAPER);
        JournalPageItem.setPageId(page, 2);
        assertEquals(2, JournalPageItem.getPageId(page));

        page.setHoverName(Component.literal("My field notes"));

        assertEquals("My field notes", page.getHoverName().getString());
        assertFalse(page.getTag().contains("PageName"));
    }

    @Test
    void missingPageIdKeepsTheExistingFirstPageFallback() {
        ItemStack page = new ItemStack(Items.PAPER);

        assertEquals(1, JournalPageItem.getPageId(page));
        assertEquals(ModConfig.getPageName(1), JournalPageItem.nameForPageId(1).getString());
    }

    @Test
    void malformedPageIdTypeUsesFallbackWithoutRewritingTheOriginalNbt() {
        ItemStack page = new ItemStack(Items.PAPER);
        page.getOrCreateTag().putString("PageId", "two");

        assertEquals(1, JournalPageItem.getPageId(page));
        assertEquals(Tag.TAG_STRING, page.getTag().getTagType("PageId"));
        assertEquals("two", page.getTag().getString("PageId"));
    }
}
