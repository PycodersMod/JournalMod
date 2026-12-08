package com.pycoder.journalmod.config;

import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.Set;

public record AdvancementAward(String id, Trigger trigger, int target, String frame,
                               String title, String description, ResourceLocation icon) {
    private static final Set<String> FRAMES = Set.of("task", "goal", "challenge");

    public static Optional<AdvancementAward> parse(String raw) {
        if (raw == null) return Optional.empty();
        String[] fields = raw.split("\\|", -1);
        if (fields.length != 7) return Optional.empty();
        String id = fields[0].trim();
        String frame = fields[3].trim().toLowerCase();
        if (!id.matches("[a-z0-9][a-z0-9._-]{0,63}") || !FRAMES.contains(frame)
                || fields[4].isBlank() || fields[5].isBlank()) return Optional.empty();
        Trigger trigger = Trigger.parse(fields[1].trim()).orElse(null);
        if (trigger == null) return Optional.empty();
        int target = -1;
        if (trigger.needsTarget()) {
            try {
                target = Integer.parseInt(fields[2].trim());
                if (target < 1) return Optional.empty();
            } catch (NumberFormatException exception) {
                return Optional.empty();
            }
        } else if (!fields[2].isBlank()) return Optional.empty();
        ResourceLocation icon = ResourceLocation.tryParse(fields[6].trim());
        if (icon == null) return Optional.empty();
        return Optional.of(new AdvancementAward(id, trigger, target, frame,
                fields[4].trim(), fields[5].trim(), icon));
    }

    public String milestoneKey() {
        return trigger.needsTarget() ? trigger.key + ":" + target : trigger.key;
    }

    public enum Trigger {
        BOOK_FIRST_OBTAINED("book_first_obtained", false),
        PAGE_FIRST_OBTAINED("page_first_obtained", true),
        CHAPTER_ANY_PAGE("chapter_any_page", true),
        CHAPTER_COMPLETE("chapter_complete", true),
        FIRST_PAGE_COLLECTED("first_page_collected", false),
        BOOK_COMPLETE("book_complete", false);

        private final String key;
        private final boolean needsTarget;
        Trigger(String key, boolean needsTarget) { this.key = key; this.needsTarget = needsTarget; }
        public boolean needsTarget() { return needsTarget; }
        public String key() { return key; }
        static Optional<Trigger> parse(String value) {
            for (Trigger trigger : values()) if (trigger.key.equals(value)) return Optional.of(trigger);
            return Optional.empty();
        }
    }
}
