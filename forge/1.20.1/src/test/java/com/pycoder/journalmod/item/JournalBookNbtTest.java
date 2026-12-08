package com.pycoder.journalmod.item;

import com.pycoder.journalmod.test.MinecraftTestBootstrap;
import net.minecraft.nbt.Tag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class JournalBookNbtTest {
    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        MinecraftTestBootstrap.ensureBootstrapped();
    }

    @Test
    void collectedPagesRemainSortedAndDuplicateCollectionIsRejected() {
        ItemStack stack = new ItemStack(Items.PAPER);

        assertTrue(JournalBookItem.addPage(stack, 3));
        assertTrue(JournalBookItem.addPage(stack, 1));
        assertFalse(JournalBookItem.addPage(stack, 3));

        assertEquals(List.of(1, 3), JournalBookItem.getCollectedPages(stack));
        assertEquals(2, JournalBookItem.getCollectedPageCount(stack));
    }

    @Test
    void malformedCollectedPagesTagIsIgnoredWithoutDiscardingUnrelatedNbt() {
        ItemStack stack = new ItemStack(Items.PAPER);
        stack.getOrCreateTag().putString("CollectedPages", "legacy-invalid-shape");
        stack.getTag().putString("otherModData", "preserved");

        assertTrue(JournalBookItem.getCollectedPages(stack).isEmpty());
        assertEquals("preserved", stack.getTag().getString("otherModData"));
        assertEquals(Tag.TAG_STRING, stack.getTag().getTagType("CollectedPages"));
    }
}
