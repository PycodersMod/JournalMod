package com.pycoder.journalmod.progress;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.Gson;
import com.pycoder.journalmod.JournalMod;
import com.pycoder.journalmod.config.AdvancementAward;
import com.pycoder.journalmod.config.ModConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.repository.FolderRepositorySource;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraftforge.event.AddPackFindersEvent;
import net.minecraftforge.fml.loading.FMLPaths;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class ProgressionAwardPack {
    private static final String PACK_NAME = "journalmod_progression";
    private ProgressionAwardPack() {}

    public static void register(AddPackFindersEvent event) {
        if (event.getPackType() != PackType.SERVER_DATA) return;
        List<AdvancementAward> awards = parseAwards();
        Path packRoot = FMLPaths.CONFIGDIR.get().resolve("journalmod").resolve("generated_datapacks").resolve(PACK_NAME);
        try {
            writePack(packRoot, awards);
            event.addRepositorySource(new FolderRepositorySource(packRoot.getParent(), PackType.SERVER_DATA, PackSource.BUILT_IN));
        } catch (IOException exception) {
            JournalMod.LOGGER.error("Unable to generate the configured JournalMod advancement data pack", exception);
        }
    }

    static List<AdvancementAward> parseAwards() {
        return parseAwards(ModConfig.PROGRESSION_AWARDS.get());
    }

    static List<AdvancementAward> parseAwards(List<? extends String> entries) {
        Map<String, Integer> idCounts = new HashMap<>();
        List<AdvancementAward> parsed = new ArrayList<>();
        for (String raw : entries) {
            AdvancementAward.parse(raw).ifPresent(award -> {
                parsed.add(award);
                idCounts.merge(award.id(), 1, Integer::sum);
            });
        }

        List<AdvancementAward> awards = new ArrayList<>();
        Set<String> warnedIds = new HashSet<>();
        for (AdvancementAward award : parsed) {
            if (idCounts.get(award.id()) == 1) {
                awards.add(award);
            } else if (warnedIds.add(award.id())) {
                JournalMod.LOGGER.warn("Ignoring JournalMod progression awards with duplicate ID '{}'", award.id());
            }
        }
        return awards;
    }

    static void writePack(Path root, List<AdvancementAward> awards) throws IOException {
        Files.createDirectories(root);
        Path meta = root.resolve("pack.mcmeta");
        Files.writeString(meta, "{\"pack\":{\"pack_format\":15,\"description\":\"JournalMod configured advancements\"}}", StandardCharsets.UTF_8);
        Path directory = root.resolve("data").resolve(JournalMod.MOD_ID).resolve("advancements").resolve("user");
        Files.createDirectories(directory);
        Path advancementRoot = directory.getParent().resolve("root.json");
        try (var stream = Files.list(directory)) {
            for (Path file : stream.filter(path -> path.getFileName().toString().endsWith(".json")).toList()) {
                Files.deleteIfExists(file);
            }
        }
        if (awards.isEmpty()) {
            Files.deleteIfExists(advancementRoot);
            return;
        }

        JsonObject tabRoot = new JsonObject();
        JsonObject rootDisplay = new JsonObject();
        JsonObject rootIcon = new JsonObject();
        rootIcon.addProperty("item", "minecraft:book");
        rootDisplay.add("icon", rootIcon);
        rootDisplay.add("title", text("JournalMod"));
        rootDisplay.add("description", text("JournalMod progress"));
        rootDisplay.addProperty("background", "journalmod:textures/gui/advancements/white.png");
        rootDisplay.addProperty("show_toast", false);
        rootDisplay.addProperty("announce_to_chat", false);
        tabRoot.add("display", rootDisplay);
        JsonObject rootCriterion = new JsonObject();
        rootCriterion.addProperty("trigger", "minecraft:impossible");
        JsonObject rootCriteria = new JsonObject();
        rootCriteria.add("impossible", rootCriterion);
        tabRoot.add("criteria", rootCriteria);
        Files.writeString(advancementRoot, new Gson().toJson(tabRoot), StandardCharsets.UTF_8);

        for (AdvancementAward award : awards) {
            JsonObject rootJson = new JsonObject();
            rootJson.addProperty("parent", "journalmod:root");
            JsonObject display = new JsonObject();
            JsonObject icon = new JsonObject();
            icon.addProperty("item", award.icon().toString());
            display.add("icon", icon);
            display.add("title", text(award.title()));
            display.add("description", text(award.description()));
            display.addProperty("frame", award.frame());
            display.addProperty("show_toast", true);
            display.addProperty("announce_to_chat", true);
            display.addProperty("hidden", true);
            rootJson.add("display", display);
            JsonObject criterion = new JsonObject();
            criterion.addProperty("trigger", JournalMilestoneTrigger.ID.toString());
            JsonObject conditions = new JsonObject();
            conditions.addProperty("milestone", award.milestoneKey());
            criterion.add("conditions", conditions);
            JsonObject criteria = new JsonObject();
            criteria.add("milestone", criterion);
            rootJson.add("criteria", criteria);
            JsonArray requirements = new JsonArray();
            JsonArray one = new JsonArray();
            one.add("milestone");
            requirements.add(one);
            rootJson.add("requirements", requirements);
            Path output = directory.resolve(award.id() + ".json").normalize();
            if (!output.startsWith(directory.normalize())) throw new IOException("Advancement path escaped its output directory");
            Files.writeString(output, new Gson().toJson(rootJson), StandardCharsets.UTF_8);
        }
    }

    private static JsonObject text(String value) {
        JsonObject component = new JsonObject();
        component.addProperty("text", value);
        return component;
    }
}
