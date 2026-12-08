package com.pycoder.journalmod.client.acceptance;

import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.item.JournalBookItem;
import com.pycoder.journalmod.item.JournalPageItem;
import com.pycoder.journalmod.item.ModItems;
import com.pycoder.journalmod.player.JournalBookSpaceData;
import com.pycoder.journalmod.client.gui.JournalBookScreen;
import com.pycoder.journalmod.client.input.JournalBookKeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.client.KeyMapping;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

@Mod.EventBusSubscriber(modid = "journalmod", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JournalV4RuntimeAcceptanceHarness {
    private static final Logger LOG = LoggerFactory.getLogger("JournalV4Acceptance");
    private static final Path OUTPUT = Path.of(System.getProperty("journal.v4.output", "journal-v4-acceptance"));
    private static final Map<String, String> AWARDS = Map.of(
            "book_found", "book_first_obtained",
            "page_1_found", "page_first_obtained:1",
            "chapter_1_started", "chapter_any_page:1",
            "chapter_1_complete", "chapter_complete:1",
            "first_page_added", "first_page_collected",
            "journal_complete", "book_complete");
    private static boolean worldRequested;
    private static boolean started;
    private static volatile boolean finished;
    private static int titleTicks;
    private static int finishAtTick;
    private static volatile int stage;
    private static volatile boolean spaceKeyGuiOpened;
    private static ItemEntity fireItem;
    private static ItemEntity lavaItem;
    private static ItemEntity voidItem;

    private JournalV4RuntimeAcceptanceHarness() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!Boolean.getBoolean("journal.v4.acceptance") || event.phase != TickEvent.Phase.END) return;
        Minecraft mc = Minecraft.getInstance();
        if (finished) {
            mc.stop();
            return;
        }
        if (stage == 2 && mc.screen instanceof JournalBookScreen && !spaceKeyGuiOpened) {
            spaceKeyGuiOpened = true;
            LOG.info("JOURNAL_SPACE_KEY_OPEN_PASS: default J binding opened the existing journal GUI");
            mc.setScreen(null);
        }
        if (mc.getOverlay() != null) return;
        if (!worldRequested) {
            if (mc.screen instanceof AccessibilityOnboardingScreen onboarding) {
                onboarding.onClose();
                return;
            }
            if (!(mc.screen instanceof TitleScreen) || ++titleTicks < 40) return;
            LevelSettings settings = new LevelSettings("Journal v4 Runtime Acceptance", GameType.CREATIVE,
                    false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
            if (Boolean.getBoolean("journal.v4.rejoinCheck")) {
                mc.createWorldOpenFlows().loadLevel(mc.screen, "journalmod-v4-runtime-acceptance");
                LOG.info("V4_REJOIN_WORLD_LOAD_REQUESTED: journalmod-v4-runtime-acceptance");
            } else {
                mc.createWorldOpenFlows().createFreshLevel("journalmod-v4-runtime-acceptance", settings,
                        WorldOptions.defaultWithRandomSeed(), WorldPresets::createNormalWorldDimensions);
            }
            worldRequested = true;
            LOG.info("V4_TEST_WORLD_REQUESTED: journalmod-v4-runtime-acceptance");
            return;
        }
        MinecraftServer server = mc.getSingleplayerServer();
        if (mc.player == null || mc.level == null || server == null) return;
        if (!started) {
            started = true;
            server.execute(() -> startRuntimeChecks(server));
        } else if (finishAtTick > 0 && server.getTickCount() >= finishAtTick) {
            finishAtTick = -1;
            server.execute(() -> finishRuntimeChecks(server));
        } else if (finished) {
            mc.stop();
        }
    }

    private static void startRuntimeChecks(MinecraftServer server) {
        try {
            ServerPlayer player = server.getPlayerList().getPlayers().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("Integrated test player is missing"));
            checkConfig();
            checkConfiguredAdvancements(server);
            checkLowercasePageId();
            require(ModConfig.JOURNAL_BOOK_SPACE_ENABLED.get(),
                    "journalBookSpaceEnabled must be true for this isolated space acceptance run");
            if (Boolean.getBoolean("journal.v4.rejoinCheck")) {
                require(JournalBookSpaceData.isOpen(player.getPersistentData()),
                        "Journal Book Space was not restored after closing and restarting the client");
                ItemStack restoredBook = JournalBookSpaceData.readBook(player.getPersistentData());
                require(JournalBookItem.getCollectedPageCount(restoredBook) == ModConfig.getPageCount(),
                        "collected journal pages were not restored after closing and restarting the client");
                verifyAward(player, "page_1_found");
                verifyAward(player, "journal_complete");
                complete(server, "PASS: the saved player Journal Book Space, all configured pages, and advancement progress survived a full client/world shutdown and relaunch");
                return;
            }
            ItemStack book = new ItemStack(ModItems.JOURNAL_BOOK.get());
            player.getInventory().setItem(0, book);
            ItemStack firstPage = new ItemStack(ModItems.JOURNAL_PAGE.get());
            firstPage.getOrCreateTag().putInt("PageId", 1);
            player.getInventory().setItem(1, firstPage);
            player.getInventory().selected = 2;
            player.setItemInHand(InteractionHand.MAIN_HAND, firstPage);
            ModItems.JOURNAL_PAGE.get().use(player.level(), player, InteractionHand.MAIN_HAND);
            require(firstPage.getCount() == 1, "page was consumed before the Journal Book Space was activated");
            require(!JournalBookSpaceData.isOpen(player.getPersistentData()),
                    "page use must not activate Journal Book Space");
            stage = 1;
            finishAtTick = server.getTickCount() + 21;
            LOG.info("V4_ACQUISITION_CHECK_STARTED: loose page remained unconsumed before Journal Book Space activation");
        } catch (Throwable error) {
            fail(server, error);
        }
    }

    private static void checkConfig() {
        require(ModConfig.JOURNAL_ITEM_FIRE_RESISTANCE.get(), "configured fireResistance=true was not loaded");
        require(ModConfig.JOURNAL_ITEM_LAVA_RESISTANCE.get(), "configured lavaResistance=true was not loaded");
        require(ModConfig.JOURNAL_ITEM_VOID_RESISTANCE.get(), "configured voidResistance=true was not loaded");
    }

    private static void checkConfiguredAdvancements(MinecraftServer server) {
        ResourceLocation rootId = new ResourceLocation("journalmod", "root");
        var tabRoot = server.getAdvancements().getAdvancement(rootId);
        require(tabRoot != null, "JournalMod advancement tab root was not loaded");
        for (Map.Entry<String, String> entry : AWARDS.entrySet()) {
            ResourceLocation id = new ResourceLocation("journalmod", "user/" + entry.getKey());
            var advancement = server.getAdvancements().getAdvancement(id);
            require(advancement != null, "configured advancement was not loaded: " + id);
            require(advancement.getParent() == tabRoot,
                    "configured advancement is not grouped under the JournalMod tab: " + id);
        }
        LOG.info("V4_ADVANCEMENT_PACK_LOADED: all six configured entries share the JournalMod tab root");
    }

    private static void checkLowercasePageId() {
        ItemStack page = new ItemStack(ModItems.JOURNAL_PAGE.get());
        page.getOrCreateTag().putInt("pageid", 7);
        require(JournalPageItem.getPageId(page) == 7, "lowercase pageid was not parsed");
        require(page.getTag().getInt("PageId") == 7, "lowercase pageid was not normalized to PageId");
        require(!page.getTag().contains("pageid"), "lowercase pageid remains in canonical item NBT");
        LOG.info("V4_PAGE_ID_PASS: pageid:7 normalized to PageId:7");
    }

    private static void checkJournalMilestones(ServerPlayer player) {
        ItemStack book = JournalBookSpaceData.readBook(player.getPersistentData());
        require(book.getItem() == ModItems.JOURNAL_BOOK.get(), "activated Journal Book Space did not retain its journal");
        player.getInventory().selected = 2;
        for (int pageId = 1; pageId <= ModConfig.getPageCount(); pageId++) {
            ItemStack page = new ItemStack(ModItems.JOURNAL_PAGE.get());
            JournalPageItem.setPageId(page, pageId);
            player.setItemInHand(InteractionHand.MAIN_HAND, page);
            ModItems.JOURNAL_PAGE.get().use(player.level(), player, InteractionHand.MAIN_HAND);
            require(page.isEmpty(), "new page was not consumed after successful Journal Book Space insertion: " + pageId);
        }
        for (String awardId : AWARDS.keySet()) verifyAward(player, awardId);
        ItemStack duplicate = new ItemStack(ModItems.JOURNAL_PAGE.get());
        JournalPageItem.setPageId(duplicate, 1);
        player.setItemInHand(InteractionHand.MAIN_HAND, duplicate);
        ModItems.JOURNAL_PAGE.get().use(player.level(), player, InteractionHand.MAIN_HAND);
        require(duplicate.getCount() == 1, "duplicate page was consumed");
        ItemStack storedBook = JournalBookSpaceData.readBook(player.getPersistentData());
        require(JournalBookItem.getCollectedPageCount(storedBook) == ModConfig.getPageCount(),
                "test journal space did not collect every configured page");
        LOG.info("V4_MILESTONE_TRIGGER_PASS: successful space insertion awarded page/chapter/book milestones; duplicate page was retained");
    }

    private static void verifyAward(ServerPlayer player, String id) {
        ResourceLocation advancementId = new ResourceLocation("journalmod", "user/" + id);
        var advancement = player.getServer().getAdvancements().getAdvancement(advancementId);
        require(advancement != null, "advancement missing: " + advancementId);
        require(player.getAdvancements().getOrStartProgress(advancement).isDone(),
                "configured milestone did not award advancement: " + advancementId);
    }

    private static boolean isAwarded(ServerPlayer player, String id) {
        ResourceLocation advancementId = new ResourceLocation("journalmod", "user/" + id);
        var advancement = player.getServer().getAdvancements().getAdvancement(advancementId);
        require(advancement != null, "advancement missing: " + advancementId);
        return player.getAdvancements().getOrStartProgress(advancement).isDone();
    }

    private static void spawnProtectionItems(ServerLevel level, BlockPos origin) {
        BlockPos firePos = origin.offset(3, 0, 0);
        level.setBlockAndUpdate(firePos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(firePos, Blocks.FIRE.defaultBlockState());
        fireItem = spawn(level, firePos, new ItemStack(ModItems.JOURNAL_PAGE.get()));

        BlockPos lavaPos = origin.offset(6, 0, 0);
        level.setBlockAndUpdate(lavaPos.below(), Blocks.STONE.defaultBlockState());
        level.setBlockAndUpdate(lavaPos, Blocks.LAVA.defaultBlockState());
        lavaItem = spawn(level, lavaPos, new ItemStack(ModItems.JOURNAL_BOOK.get()));

        int minimumY = level.getMinBuildHeight();
        voidItem = new ItemEntity(level, origin.getX() + 9.5D, minimumY - 2.0D,
                origin.getZ() + 0.5D, new ItemStack(ModItems.JOURNAL_PAGE.get()));
        voidItem.setPickUpDelay(Short.MAX_VALUE);
        level.addFreshEntity(voidItem);
    }

    private static ItemEntity spawn(ServerLevel level, BlockPos pos, ItemStack stack) {
        ItemEntity entity = new ItemEntity(level, pos.getX() + 0.5D, pos.getY() + 0.15D,
                pos.getZ() + 0.5D, stack);
        entity.setPickUpDelay(Short.MAX_VALUE);
        level.addFreshEntity(entity);
        return entity;
    }

    private static void finishRuntimeChecks(MinecraftServer server) {
        try {
            ServerPlayer player = server.getPlayerList().getPlayers().stream().findFirst()
                    .orElseThrow(() -> new IllegalStateException("Integrated test player is missing"));
            if (stage == 1) {
                verifyAward(player, "book_found");
                require(!isAwarded(player, "page_1_found"),
                        "holding a loose page must not award its page milestone before it is recorded");
                ItemStack activatingBook = player.getInventory().getItem(0);
                int countBeforeActivation = activatingBook.getCount();
                player.setItemInHand(InteractionHand.MAIN_HAND, activatingBook);
                ModItems.JOURNAL_BOOK.get().use(player.level(), player, InteractionHand.MAIN_HAND);
                require(JournalBookSpaceData.isOpen(player.getPersistentData()), "right-clicking a Journal Book did not activate the space");
                require(activatingBook.getCount() == countBeforeActivation - 1,
                        "activation must consume exactly one Journal Book");
                ItemStack extraBook = new ItemStack(ModItems.JOURNAL_BOOK.get());
                player.setItemInHand(InteractionHand.MAIN_HAND, extraBook);
                ModItems.JOURNAL_BOOK.get().use(player.level(), player, InteractionHand.MAIN_HAND);
                require(extraBook.getCount() == 1, "an extra Journal Book was consumed after space activation");
                ItemStack loosePage = player.getInventory().getItem(1);
                require(loosePage.getCount() == 1, "pre-activation loose page was not preserved");
                player.setItemInHand(InteractionHand.MAIN_HAND, loosePage);
                checkJournalMilestones(player);
                verifyAward(player, "page_1_found");
                stage = 2;
                finishAtTick = server.getTickCount() + 60;
                Minecraft.getInstance().execute(() -> KeyMapping.click(JournalBookKeyMapping.OPEN_JOURNAL_SPACE.getKey()));
                LOG.info("V4_SPACE_ACTIVATION_PASS: one book consumed, subsequent book retained; requesting GUI with default J key");
                return;
            }
            if (stage == 2) {
                require(spaceKeyGuiOpened, "default J key did not open the Journal Book Space GUI");
                ItemStack storedBook = JournalBookSpaceData.readBook(player.getPersistentData());
                require(JournalBookItem.getCollectedPageCount(storedBook) == ModConfig.getPageCount(),
                        "the server-side Journal Book Space lost collected pages");
                spawnProtectionItems(player.serverLevel(), player.blockPosition());
                stage = 3;
                finishAtTick = server.getTickCount() + 120;
                LOG.info("V4_SPACE_GUI_AND_STORAGE_PASS: J opened GUI and stored pages remained server-side; observing dropped items");
                return;
            }
            require(fireItem != null && fireItem.isAlive(), "fire-protected page did not survive fire");
            require(lavaItem != null && lavaItem.isAlive(), "lava-protected book did not survive lava");
            require(voidItem != null && voidItem.isAlive(), "void-protected page did not survive below the boundary");
            require(voidItem.isNoGravity(), "void-protected page was not held by no-gravity at the boundary");
            require(voidItem.getY() >= voidItem.level().getMinBuildHeight(),
                    "void-protected page remained below its dimension minimum build height");
            complete(server, "PASS: config, hidden 6 configured advancements, page awards only after insertion, player Journal Book Space activation/server-side storage/duplicate behavior, default J GUI open, lowercase pageid, fire/lava/void item behavior");
        } catch (Throwable error) {
            fail(server, error);
        }
    }

    private static void complete(MinecraftServer server, String detail) {
        finished = true;
        writeResult("PASS", detail);
        LOG.info("V4_RUNTIME_ACCEPTANCE_PASS: {}", detail);
    }

    private static void fail(MinecraftServer server, Throwable error) {
        finished = true;
        writeResult("FAIL", error.toString());
        LOG.error("V4_RUNTIME_ACCEPTANCE_FAIL", error);
    }

    private static void writeResult(String status, String detail) {
        try {
            Files.createDirectories(OUTPUT);
            Files.writeString(OUTPUT.resolve("result.txt"), status + System.lineSeparator() + detail);
        } catch (Exception exception) {
            LOG.error("Could not write v4 runtime result.", exception);
        }
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

}
