package com.pycoder.journalmod.client.input;

import com.pycoder.journalmod.JournalMod;
import com.pycoder.journalmod.network.ModMessages;
import com.pycoder.journalmod.network.OpenJournalSpaceRequestPacket;
import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = JournalMod.MOD_ID, value = Dist.CLIENT, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class JournalBookKeyInput {
    private JournalBookKeyInput() {}

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Minecraft minecraft = Minecraft.getInstance();
        while (JournalBookKeyMapping.OPEN_JOURNAL_SPACE.consumeClick()) {
            if (minecraft.player != null && minecraft.level != null && minecraft.screen == null) {
                ModMessages.INSTANCE.sendToServer(new OpenJournalSpaceRequestPacket());
            }
        }
    }
}
