package com.pycoder.journalmod.item;

import net.minecraft.nbt.CompoundTag;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

class PageIdKeyCompatibilityTest {
    @Test
    void recognizesCanonicalAndLowercaseCommandKeys() {
        assertEquals(9, PageIdKey.read(9, null));
        assertEquals(9, PageIdKey.read(0, "9"));
    }

    @Test
    void canonicalKeyWinsWhenBothSpellingsArePresent() {
        assertEquals(4, PageIdKey.read(4, "9"));
    }

    @Test
    void ignoresInvalidLowercaseValue() {
        assertEquals(1, PageIdKey.read(0, "nope"));
    }

    @Test
    void normalizesLowercaseCommandKeyToCanonicalNbtKey() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("pageid", 9);

        assertEquals(9, PageIdKey.readAndNormalize(tag));
        assertEquals(9, tag.getInt("PageId"));
        assertFalse(tag.contains("pageid"));
    }

    @Test
    void canonicalNbtWinsAndRemovesLowercaseAlias() {
        CompoundTag tag = new CompoundTag();
        tag.putInt("PageId", 4);
        tag.putInt("pageid", 9);

        assertEquals(4, PageIdKey.readAndNormalize(tag));
        assertEquals(4, tag.getInt("PageId"));
        assertFalse(tag.contains("pageid"));
    }
}
