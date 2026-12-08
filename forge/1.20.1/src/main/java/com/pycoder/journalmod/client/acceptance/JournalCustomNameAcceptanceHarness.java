package com.pycoder.journalmod.client.acceptance;

import com.pycoder.journalmod.client.gui.JournalBookScreen;
import com.pycoder.journalmod.item.JournalBookItem;
import com.pycoder.journalmod.item.JournalPageItem;
import com.pycoder.journalmod.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.DisconnectedScreen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ScreenEvent;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;

@Mod.EventBusSubscriber(modid = "journalmod", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JournalCustomNameAcceptanceHarness {
    private static final Logger LOG = LoggerFactory.getLogger("JournalAcceptanceHarness");
    private static final String ROLE = System.getProperty("journal.lan.role", "custom-name");
    private static final boolean ENABLED = Boolean.getBoolean("journal.customname.acceptance")
            || System.getProperty("journal.lan.role") != null;
    private static final Path MARKER = Path.of(System.getProperty("journal.lan.marker", "journal-lan-guest-pass.txt"));
    private static int titleTicks;
    private static int actionTicks;
    private static boolean worldRequested;
    private static boolean ready;
    private static boolean actionSent;
    private static boolean captured;
    private static boolean bookGrantRequested;

    private JournalCustomNameAcceptanceHarness() {}

    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (!ENABLED || !(event.getNewScreen() instanceof DisconnectedScreen screen)) return;
        try {
            Field reasonField = DisconnectedScreen.class.getDeclaredField("reason");
            reasonField.setAccessible(true);
            Component reason = (Component) reasonField.get(screen);
            LOG.error("DISCONNECTED_SCREEN_DETAIL: title='{}'; reason='{}'",
                    screen.getTitle().getString(), reason.getString());
        } catch (ReflectiveOperationException e) {
            LOG.error("Could not read disconnect screen reason.", e);
        }
    }

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!ENABLED || event.phase != TickEvent.Phase.END || captured) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getOverlay() != null) return;
        if (ROLE.equals("guest")) {
            tickGuest(mc);
            return;
        }
        if (!worldRequested) {
            if (mc.screen instanceof AccessibilityOnboardingScreen onboarding) {
                onboarding.onClose();
                return;
            }
            if (!(mc.screen instanceof TitleScreen) || ++titleTicks < 40) return;
            String worldName = ROLE.equals("host") ? "JournalMod LAN Acceptance" : "JournalMod Custom Name Acceptance";
            String levelId = ROLE.equals("host") ? "journalmod-lan-acceptance" : "journalmod-custom-name-acceptance";
            LevelSettings settings = new LevelSettings(worldName, GameType.SURVIVAL, false,
                    Difficulty.NORMAL, false, new GameRules(), WorldDataConfiguration.DEFAULT);
            mc.createWorldOpenFlows().createFreshLevel(levelId, settings, WorldOptions.defaultWithRandomSeed(),
                    WorldPresets::createNormalWorldDimensions);
            worldRequested = true;
            LOG.info("Requested isolated Survival world: role={}, level={}", ROLE, levelId);
            return;
        }
        if (mc.player == null || mc.level == null) return;
        if (ROLE.equals("host")) {
            tickHost(mc);
        } else {
            tickCustomName(mc);
        }
    }

    private static void tickCustomName(Minecraft mc) {
        if (!ready) {
            ItemStack page = new ItemStack(ModItems.JOURNAL_PAGE.get());
            JournalPageItem.setPageId(page, 3);
            page.setHoverName(Component.literal("My field notes"));
            mc.player.getInventory().setItem(0, page);
            mc.player.getInventory().selected = 0;
            try {
                Field highlighted = Gui.class.getDeclaredField("lastToolHighlight");
                highlighted.setAccessible(true);
                highlighted.set(mc.gui, page);
                Field timer = Gui.class.getDeclaredField("toolHighlightTimer");
                timer.setAccessible(true);
                timer.setInt(mc.gui, 100);
            } catch (ReflectiveOperationException e) {
                LOG.error("Could not prepare vanilla item-name overlay.", e);
                mc.stop();
                return;
            }
            ready = true;
            LOG.info("Page name check: PageId={}, default={}, custom={}", JournalPageItem.getPageId(page),
                    ModItems.JOURNAL_PAGE.get().getName(page).getString(), page.getHoverName().getString());
            return;
        }
        if (++actionTicks < 30) return;
        capture(mc, "journalmod-custom-name-hud.png", "CUSTOM_NAME_SCREENSHOT_PASS");
    }

    private static void tickHost(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) return;
        if (!ready) {
            int port = Integer.getInteger("journal.lan.port", -1);
            if (!Boolean.getBoolean("journal.lan.allowOfflineAuth")) {
                LOG.error("Refusing offline LAN acceptance without explicit local-test authentication opt-in.");
                mc.stop();
                return;
            }
            server.setUsesAuthentication(false);
            LOG.info("HOST_OFFLINE_AUTH_DISABLED: acceptance-only local offline identity test");
            if (port < 1 || !server.publishServer(GameType.SURVIVAL, true, port)) {
                LOG.error("Host failed to publish Integrated LAN at configured port {}.", port);
                mc.stop();
                return;
            }
            ready = true;
            LOG.info("HOST_LAN_READY: port={}, cheats=enabled", port);
            return;
        }
        ServerPlayer guest = server.getPlayerList().getPlayerByName("Guest");
        if (guest != null && !actionSent) {
            server.execute(() -> {
                ItemStack book = new ItemStack(ModItems.JOURNAL_BOOK.get());
                JournalBookItem.addPage(book, 3);
                guest.getInventory().add(book);
                guest.getInventory().setChanged();
                LOG.info("HOST_GAVE_BOOK: guest={}, collectedPages={}", guest.getGameProfile().getName(),
                        JournalBookItem.getCollectedPages(book));
            });
            actionSent = true;
            return;
        }
        if (Files.exists(MARKER)) {
            LOG.info("GUEST_PACKET_AND_GUI_PASS: {}", MARKER);
            captured = true;
            mc.stop();
        }
    }

    private static void tickGuest(Minecraft mc) {
        if (mc.player == null || mc.level == null) return;
        if (!actionSent) {
            ItemStack book = findBook(mc);
            if (book.isEmpty() && Boolean.getBoolean("journal.lan.requestBook") && !bookGrantRequested) {
                mc.player.connection.sendCommand("give @s journalmod:journal_book{CollectedPages:[3]} 1");
                bookGrantRequested = true;
                LOG.info("GUEST_REQUESTED_TEST_BOOK_GRANT: PageId=3");
                return;
            }
            if (book.isEmpty() || JournalBookItem.getCollectedPages(book).stream().noneMatch(id -> id == 3)) return;
            LOG.info("GUEST_INVENTORY_SYNC_PASS: collectedPages={}", JournalBookItem.getCollectedPages(book));
            mc.player.getInventory().selected = mc.player.getInventory().findSlotMatchingItem(book);
            mc.gameMode.useItem(mc.player, InteractionHand.MAIN_HAND);
            actionSent = true;
            return;
        }
        if (!(mc.screen instanceof JournalBookScreen)) return;
        if (++actionTicks < 30) return;
        capture(mc, "journalmod-lan-guest-book.png", "GUEST_BOOK_PACKET_GUI_PASS");
    }

    private static ItemStack findBook(Minecraft mc) {
        for (ItemStack stack : mc.player.getInventory().items) {
            if (stack.is(ModItems.JOURNAL_BOOK.get())) return stack;
        }
        return ItemStack.EMPTY;
    }

    private static void capture(Minecraft mc, String fileName, String markerText) {
        captured = true;
        Screenshot.grab(mc.gameDirectory, fileName, mc.getMainRenderTarget(), result -> {
            LOG.info("{}: {}", markerText, result.getString());
            if (ROLE.equals("guest")) {
                try {
                    Files.createDirectories(MARKER.getParent());
                    Files.writeString(MARKER, markerText + System.lineSeparator());
                } catch (Exception e) {
                    LOG.error("Could not write guest acceptance marker.", e);
                }
            }
            mc.execute(mc::stop);
        });
    }
}
