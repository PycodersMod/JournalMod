package com.pycoder.journalmod.client.input;

import com.mojang.blaze3d.platform.InputConstants;
import com.pycoder.journalmod.JournalMod;
import net.minecraft.client.KeyMapping;
import net.minecraftforge.client.event.RegisterKeyMappingsEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.api.distmarker.Dist;
import org.lwjgl.glfw.GLFW;

@Mod.EventBusSubscriber(modid = JournalMod.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class JournalBookKeyMapping {
    public static final KeyMapping OPEN_JOURNAL_SPACE = new KeyMapping(
            "key.journalmod.open_space", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_J,
            "key.categories.journalmod");

    private JournalBookKeyMapping() {}

    @SubscribeEvent
    public static void register(RegisterKeyMappingsEvent event) {
        event.register(OPEN_JOURNAL_SPACE);
    }
}
