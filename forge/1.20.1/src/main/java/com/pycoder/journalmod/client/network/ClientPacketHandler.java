package com.pycoder.journalmod.client.network;

import com.pycoder.journalmod.client.gui.JournalBookScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;

/** Client-only receiver actions for common network packets. */
@OnlyIn(Dist.CLIENT)
public final class ClientPacketHandler {
    private ClientPacketHandler() {}

    public static void openJournalBook(ItemStack bookStack) {
        Minecraft.getInstance().setScreen(new JournalBookScreen(bookStack));
    }
}
