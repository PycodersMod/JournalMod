package com.pycoder.journalmod.client.acceptance;

import com.pycoder.journalmod.client.gui.JournalBookScreen;
import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.item.JournalBookItem;
import com.pycoder.journalmod.item.ModItems;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.AccessibilityOnboardingScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.TitleScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.world.Difficulty;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.LevelSettings;
import net.minecraft.world.level.WorldDataConfiguration;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.presets.WorldPresets;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

@Mod.EventBusSubscriber(modid = "journalmod", value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JournalBookButtonsAcceptanceHarness {
    private static final Logger LOG = LoggerFactory.getLogger("JournalButtonsAcceptance");
    private static final Path OUTPUT = Path.of(System.getProperty("journal.buttons.output", "journal-buttons-acceptance"));
    private static boolean worldRequested;
    private static boolean bookOpened;
    private static boolean screenshotRequested;
    private static boolean controlsChecked;
    private static boolean finished;
    private static int titleTicks;
    private static int screenTicks;
    private static int closeTicks;

    private JournalBookButtonsAcceptanceHarness() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (!Boolean.getBoolean("journal.buttons.acceptance") || event.phase != TickEvent.Phase.END || finished) return;
        Minecraft mc = Minecraft.getInstance();
        try {
            if (mc.getOverlay() != null) return;
            if (!worldRequested) {
                if (mc.screen instanceof AccessibilityOnboardingScreen onboarding) {
                    onboarding.onClose();
                    return;
                }
                if (!(mc.screen instanceof TitleScreen) || ++titleTicks < 40) return;
                LevelSettings settings = new LevelSettings("Journal Buttons Acceptance", GameType.CREATIVE,
                        false, Difficulty.PEACEFUL, true, new GameRules(), WorldDataConfiguration.DEFAULT);
                mc.createWorldOpenFlows().createFreshLevel("journalmod-buttons-acceptance", settings,
                        WorldOptions.defaultWithRandomSeed(), WorldPresets::createNormalWorldDimensions);
                worldRequested = true;
                LOG.info("BUTTONS_TEST_WORLD_REQUESTED: journalmod-buttons-acceptance");
                return;
            }
            if (mc.player == null || mc.level == null) return;

            require(!ModConfig.JOURNAL_ITEM_FIRE_RESISTANCE.get(), "fire resistance must default to false");
            require(!ModConfig.JOURNAL_ITEM_LAVA_RESISTANCE.get(), "lava resistance must default to false");
            require(!ModConfig.JOURNAL_ITEM_VOID_RESISTANCE.get(), "void resistance must default to false");

            if (!bookOpened) {
                var book = new net.minecraft.world.item.ItemStack(ModItems.JOURNAL_BOOK.get());
                for (int id = 1; id <= Math.max(1, com.pycoder.journalmod.config.ModConfig.getPageCount()); id++) {
                    JournalBookItem.addPage(book, id);
                }
                mc.player.getInventory().setItem(0, book);
                mc.player.getInventory().selected = 0;
                mc.setScreen(new JournalBookScreen(book));
                bookOpened = true;
                LOG.info("BUTTONS_BOOK_OPENED: collectedPages={}", JournalBookItem.getCollectedPages(book));
                return;
            }

            if (!(mc.screen instanceof JournalBookScreen screen)) {
                if (controlsChecked) {
                    if (++closeTicks >= 12) finish(mc, true, "ESC closed the journal after its close animation");
                }
                return;
            }
            if (++screenTicks < 12) return;

            if (!screenshotRequested) {
                screenshotRequested = true;
                Screenshot.grab(mc.gameDirectory, "journal-book-buttons.png", mc.getMainRenderTarget(), result ->
                        LOG.info("BUTTONS_SCREENSHOT: {}", result.getString()));
            }

            if (controlsChecked) {
                screen.keyPressed(256, 0, 0);
                return;
            }

            int buttonCount = 0;
            for (Object child : screen.children()) {
                if (child instanceof Button) buttonCount++;
            }
            require(buttonCount == 3, "expected exactly 3 visible-control widgets, found " + buttonCount);

            AbstractWidget next = widget(screen, "forwardButton");
            AbstractWidget previous = widget(screen, "backButton");
            AbstractWidget contents = widget(screen, "menuButton");
            require("JournalBookIconButton".equals(next.getClass().getSimpleName()), "next control is not custom drawn");
            require("JournalBookIconButton".equals(previous.getClass().getSimpleName()), "previous control is not custom drawn");
            require("JournalBookIconButton".equals(contents.getClass().getSimpleName()), "contents control is not custom drawn");

            int totalSpreads = intField(screen, "totalSpreads");
            require(totalSpreads > 1, "test book must contain more than one spread");
            click(screen, next);
            require(intField(screen, "currentSpread") == 1, "next-page click did not advance one spread");
            click(screen, previous);
            require(intField(screen, "currentSpread") == 0, "previous-page click did not return to the first spread");

            setIntField(screen, "currentSpread", totalSpreads - 1);
            invoke(screen, "updateButtonVisibility");
            require(contents.visible, "contents button should be visible on a numbered page");
            click(screen, contents);
            require(!contents.visible, "contents button should hide after returning to the contents page");

            controlsChecked = true;
            screen.keyPressed(256, 0, 0);
            LOG.info("BUTTONS_INTERACTION_PASS: widgetCount=3; next=PASS; previous=PASS; contents=PASS; esc=PASS");
        } catch (Throwable error) {
            LOG.error("BUTTONS_ACCEPTANCE_FAIL", error);
            finish(mc, false, error.toString());
        }
    }

    private static AbstractWidget widget(Screen screen, String name) throws ReflectiveOperationException {
        Field field = JournalBookScreen.class.getDeclaredField(name);
        field.setAccessible(true);
        return (AbstractWidget) field.get(screen);
    }

    private static int intField(Object target, String name) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        return field.getInt(target);
    }

    private static void setIntField(Object target, String name, int value) throws ReflectiveOperationException {
        Field field = target.getClass().getDeclaredField(name);
        field.setAccessible(true);
        field.setInt(target, value);
    }

    private static void invoke(Object target, String name) throws ReflectiveOperationException {
        var method = target.getClass().getDeclaredMethod(name);
        method.setAccessible(true);
        method.invoke(target);
    }

    private static void click(Screen screen, AbstractWidget widget) {
        boolean handled = screen.mouseClicked(widget.getX() + widget.getWidth() / 2.0,
                widget.getY() + widget.getHeight() / 2.0, 0);
        require(handled, widget.getMessage().getString() + " click was not handled");
    }

    private static void require(boolean condition, String message) {
        if (!condition) throw new IllegalStateException(message);
    }

    private static void finish(Minecraft mc, boolean passed, String detail) {
        finished = true;
        try {
            Files.createDirectories(OUTPUT);
            Files.writeString(OUTPUT.resolve("result.txt"), (passed ? "PASS" : "FAIL") + System.lineSeparator() + detail);
        } catch (Exception writeFailure) {
            LOG.error("Could not write button acceptance result.", writeFailure);
        }
        LOG.info("BUTTONS_ACCEPTANCE_{}: {}", passed ? "PASS" : "FAIL", detail);
        MinecraftServer server = mc.getSingleplayerServer();
        if (server != null) server.execute(mc::stop);
        else mc.stop();
    }
}
