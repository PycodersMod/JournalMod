package com.pycoder.journalmod.player;

import com.pycoder.journalmod.item.JournalBookItem;
import com.pycoder.journalmod.test.MinecraftTestBootstrap;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.*;

class JournalBookSpaceDataTest {
    @TempDir Path temporaryDirectory;

    @BeforeAll
    static void bootstrapMinecraftRegistries() {
        MinecraftTestBootstrap.ensureBootstrapped();
    }

    @Test
    void activationStoresOneCopyAndKeepsExistingCollectedPages() {
        CompoundTag playerData = new CompoundTag();
        ItemStack offeredBook = new ItemStack(Items.BOOK, 2);
        JournalBookItem.addPage(offeredBook, 4);

        assertTrue(JournalBookSpaceData.activate(playerData, offeredBook));
        assertFalse(JournalBookSpaceData.activate(playerData, offeredBook));
        assertEquals(2, offeredBook.getCount(), "the data helper must not consume the caller's item");
        assertEquals(java.util.List.of(4), JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(playerData)));
    }

    @Test
    void pageAdditionIsPlayerScopedAndDuplicateDoesNotMutateStoredBook() {
        CompoundTag firstPlayer = new CompoundTag();
        CompoundTag secondPlayer = new CompoundTag();
        assertTrue(JournalBookSpaceData.activate(firstPlayer, new ItemStack(Items.BOOK)));

        assertEquals(JournalBookSpaceData.AddPageResult.ADDED, JournalBookSpaceData.addPage(firstPlayer, 2));
        assertEquals(JournalBookSpaceData.AddPageResult.ALREADY_COLLECTED, JournalBookSpaceData.addPage(firstPlayer, 2));
        assertEquals(java.util.List.of(2), JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(firstPlayer)));
        assertTrue(JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(secondPlayer)).isEmpty());
    }

    @Test
    void serializedPlayerPersistentDataKeepsTheSpaceAndItsPages() {
        CompoundTag playerData = new CompoundTag();
        assertTrue(JournalBookSpaceData.activate(playerData, new ItemStack(Items.BOOK)));
        assertEquals(JournalBookSpaceData.AddPageResult.ADDED, JournalBookSpaceData.addPage(playerData, 5));

        CompoundTag savedPlayerData = playerData.copy();
        assertTrue(JournalBookSpaceData.isOpen(savedPlayerData));
        assertEquals(java.util.List.of(5),
                JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(savedPlayerData)));
    }

    @Test
    void compressedPlayerTagRoundTripKeepsTheSpaceAcrossSaveAndReload() throws Exception {
        CompoundTag playerData = new CompoundTag();
        assertTrue(JournalBookSpaceData.activate(playerData, new ItemStack(Items.BOOK)));
        assertEquals(JournalBookSpaceData.AddPageResult.ADDED, JournalBookSpaceData.addPage(playerData, 9));
        Path save = temporaryDirectory.resolve("player-data.dat");

        NbtIo.writeCompressed(playerData, save.toFile());
        CompoundTag restored = NbtIo.readCompressed(save.toFile());

        assertTrue(JournalBookSpaceData.isOpen(restored));
        assertEquals(java.util.List.of(9),
                JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(restored)));
    }

    @Test
    void cloneCopiesOnlyTheJournalSpaceAndKeepsItIndependent() {
        CompoundTag original = new CompoundTag();
        CompoundTag replacement = new CompoundTag();
        original.putString("other-mod-data", "preserve on original only");
        assertTrue(JournalBookSpaceData.activate(original, new ItemStack(Items.BOOK)));
        JournalBookSpaceData.addPage(original, 7);

        JournalBookSpaceData.copyForClone(original, replacement);
        assertTrue(JournalBookSpaceData.isOpen(replacement));
        assertEquals(java.util.List.of(7), JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(replacement)));
        JournalBookSpaceData.addPage(replacement, 8);
        assertEquals(java.util.List.of(7), JournalBookItem.getCollectedPages(JournalBookSpaceData.readBook(original)));
        assertFalse(replacement.contains("other-mod-data"));
    }

    @Test
    void pageUseBeforeActivationReportsClosedStateWithoutCreatingAStorage() {
        CompoundTag playerData = new CompoundTag();
        assertFalse(JournalBookSpaceData.isOpen(playerData));
        assertEquals(JournalBookSpaceData.AddPageResult.SPACE_NOT_OPEN, JournalBookSpaceData.addPage(playerData, 1));
        assertTrue(playerData.isEmpty());
    }
}
