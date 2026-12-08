package com.pycoder.journalmod.player;

import com.pycoder.journalmod.item.JournalBookItem;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;

/** Server-owned, player-persistent journal data for Journal Book Space. */
public final class JournalBookSpaceData {
    private static final String ROOT = "journalmod:journal_book_space";
    private static final String OPEN = "open";
    private static final String BOOK = "book";

    private JournalBookSpaceData() {}

    public static boolean isOpen(CompoundTag playerData) {
        return playerData.contains(ROOT, CompoundTag.TAG_COMPOUND)
                && playerData.getCompound(ROOT).getBoolean(OPEN);
    }

    /** Initializes the player's space with a copy of the activating book, preserving its collected pages. */
    public static boolean activate(CompoundTag playerData, ItemStack activatingBook) {
        if (isOpen(playerData) || activatingBook.isEmpty()) return false;
        ItemStack storedBook = activatingBook.copy();
        storedBook.setCount(1);
        CompoundTag space = new CompoundTag();
        space.putBoolean(OPEN, true);
        space.put(BOOK, storedBook.save(new CompoundTag()));
        playerData.put(ROOT, space);
        return true;
    }

    /** Returns an independent in-memory copy; callers must explicitly save modifications with {@link #storeBook}. */
    public static ItemStack readBook(CompoundTag playerData) {
        if (!isOpen(playerData)) return ItemStack.EMPTY;
        CompoundTag space = playerData.getCompound(ROOT);
        if (!space.contains(BOOK, CompoundTag.TAG_COMPOUND)) return ItemStack.EMPTY;
        return ItemStack.of(space.getCompound(BOOK).copy());
    }

    public static void storeBook(CompoundTag playerData, ItemStack book) {
        if (!isOpen(playerData) || book.isEmpty()) return;
        playerData.getCompound(ROOT).put(BOOK, book.copyWithCount(1).save(new CompoundTag()));
    }

    public static AddPageResult addPage(CompoundTag playerData, int pageId) {
        if (!isOpen(playerData)) return AddPageResult.SPACE_NOT_OPEN;
        ItemStack book = readBook(playerData);
        if (book.isEmpty()) return AddPageResult.STORAGE_INVALID;
        if (JournalBookItem.hasPage(book, pageId)) return AddPageResult.ALREADY_COLLECTED;
        if (!JournalBookItem.addPage(book, pageId)) return AddPageResult.ALREADY_COLLECTED;
        storeBook(playerData, book);
        return AddPageResult.ADDED;
    }

    /** Copies only JournalMod's namespaced state to a replacement player, leaving other persistent data untouched. */
    public static void copyForClone(CompoundTag originalData, CompoundTag replacementData) {
        if (originalData.contains(ROOT, CompoundTag.TAG_COMPOUND)) {
            replacementData.put(ROOT, originalData.getCompound(ROOT).copy());
        } else {
            replacementData.remove(ROOT);
        }
    }

    public enum AddPageResult {
        ADDED,
        ALREADY_COLLECTED,
        SPACE_NOT_OPEN,
        STORAGE_INVALID
    }
}
