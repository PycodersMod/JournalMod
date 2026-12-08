package com.pycoder.journalmod;

import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.config.ConfigFileFormatter;
import com.pycoder.journalmod.config.JournalImageDirectory;
import com.pycoder.journalmod.item.ModCreativeTabs;
import com.pycoder.journalmod.item.ModItems;
import com.pycoder.journalmod.network.ModMessages;
import com.pycoder.journalmod.progress.JournalMilestoneTrigger;
import com.pycoder.journalmod.progress.ProgressionAwardPack;
import com.pycoder.journalmod.player.JournalBookSpaceData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(JournalMod.MOD_ID)
public class JournalMod {
    public static final String MOD_ID = "journalmod";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    public JournalMod() {
        IEventBus modEventBus = FMLJavaModLoadingContext.get().getModEventBus();
        
        ModLoadingContext.get().registerConfig(Type.COMMON, ModConfig.SPEC, "journalmod-common.toml");
        
        ModItems.register(modEventBus);
        ModCreativeTabs.register(modEventBus);
        
        modEventBus.addListener(this::commonSetup);
        modEventBus.addListener(ProgressionAwardPack::register);
        
        MinecraftForge.EVENT_BUS.register(this);
    }

    private void commonSetup(final FMLCommonSetupEvent event) {
        event.enqueueWork(() -> {
            ConfigFileFormatter.formatPageChapters();
            try {
                JournalImageDirectory.initialize();
            } catch (java.io.IOException exception) {
                LOGGER.warn("Could not initialize the JournalMod instance image directory", exception);
            }
            ModMessages.register();
            LOGGER.info("Journal Mod initialized successfully!");
        });
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.side != net.minecraftforge.fml.LogicalSide.SERVER
                || (event.player.tickCount % 20) != 0 || !(event.player instanceof ServerPlayer player)) return;
        for (ItemStack stack : player.getInventory().items) {
            scanProgressItems(player, stack);
        }
        scanProgressItems(player, player.getOffhandItem());
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public void onPlayerClone(PlayerEvent.Clone event) {
        JournalBookSpaceData.copyForClone(event.getOriginal().getPersistentData(), event.getEntity().getPersistentData());
    }

    private static void scanProgressItems(ServerPlayer player, ItemStack stack) {
        if (stack.isEmpty()) return;
        if (stack.getItem() == ModItems.JOURNAL_BOOK.get()) {
            JournalMilestoneTrigger.fire(player, "book_first_obtained");
        }
    }
}
