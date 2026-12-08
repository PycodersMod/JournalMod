package com.pycoder.journalmod.item;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

/** Resolves the legacy canonical NBT spelling and the lowercase /give alias. */
final class PageIdKey {
    private static final String CANONICAL = "PageId";
    private static final String LOWERCASE_ALIAS = "pageid";

    private PageIdKey() {}

    static int read(int canonical, String lowercase) {
        if (canonical > 0) {
            return canonical;
        }
        if (lowercase != null) {
            try {
                int parsed = Integer.parseInt(lowercase);
                if (parsed > 0) return parsed;
            } catch (NumberFormatException ignored) {
                // Invalid user-supplied alias falls back to the historical default.
            }
        }
        return 1;
    }

    static int readAndNormalize(CompoundTag tag) {
        if (tag.contains(CANONICAL, Tag.TAG_INT)) {
            int pageId = tag.getInt(CANONICAL);
            tag.remove(LOWERCASE_ALIAS);
            return pageId;
        }

        if (!tag.contains(LOWERCASE_ALIAS, Tag.TAG_INT)) {
            return 1;
        }

        int pageId = tag.getInt(LOWERCASE_ALIAS);
        if (pageId > 0) {
            tag.putInt(CANONICAL, pageId);
            tag.remove(LOWERCASE_ALIAS);
            return pageId;
        }
        return 1;
    }
}
