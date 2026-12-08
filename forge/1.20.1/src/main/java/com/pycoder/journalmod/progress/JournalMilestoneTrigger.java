package com.pycoder.journalmod.progress;

import com.google.gson.JsonObject;
import com.pycoder.journalmod.JournalMod;
import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.item.JournalBookItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.AbstractCriterionTriggerInstance;
import net.minecraft.advancements.critereon.ContextAwarePredicate;
import net.minecraft.advancements.critereon.DeserializationContext;
import net.minecraft.advancements.critereon.SimpleCriterionTrigger;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;

public final class JournalMilestoneTrigger extends SimpleCriterionTrigger<JournalMilestoneTrigger.Instance> {
    public static final ResourceLocation ID = new ResourceLocation(JournalMod.MOD_ID, "milestone");
    public static final JournalMilestoneTrigger INSTANCE = CriteriaTriggers.register(new JournalMilestoneTrigger());

    private JournalMilestoneTrigger() {}

    @Override
    public ResourceLocation getId() {
        return ID;
    }

    @Override
    protected Instance createInstance(JsonObject json, ContextAwarePredicate player,
                                      DeserializationContext context) {
        return new Instance(player, json.get("milestone").getAsString());
    }

    public static void fire(ServerPlayer player, String milestone) {
        INSTANCE.trigger(player, instance -> instance.milestone.equals(milestone));
    }

    /** Awards milestones from the contents actually stored in a book, including pages imported into Journal Book Space. */
    public static void fireForCollectedBook(ServerPlayer player, ItemStack book) {
        if (book.isEmpty() || !(book.getItem() instanceof JournalBookItem)) return;
        var collected = JournalBookItem.getCollectedPages(book);
        if (collected.isEmpty()) return;

        for (int pageId : collected) fire(player, "page_first_obtained:" + pageId);
        fire(player, "first_page_collected");

        for (var chapter : ModConfig.getChapters()) {
            var chapterPages = chapter.pages().stream().map(ModConfig.PageEntry::id).toList();
            if (chapterPages.stream().anyMatch(collected::contains)) {
                fire(player, "chapter_any_page:" + chapter.number());
            }
            if (!chapterPages.isEmpty() && chapterPages.stream().allMatch(collected::contains)) {
                fire(player, "chapter_complete:" + chapter.number());
            }
        }

        var configuredPages = ModConfig.getPages().stream().map(ModConfig.PageEntry::id).toList();
        if (!configuredPages.isEmpty() && configuredPages.stream().allMatch(collected::contains)) {
            fire(player, "book_complete");
        }
    }

    public static final class Instance extends AbstractCriterionTriggerInstance {
        private final String milestone;

        private Instance(ContextAwarePredicate player, String milestone) {
            super(ID, player);
            this.milestone = milestone;
        }
    }
}
