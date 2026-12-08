package com.pycoder.journalmod.client.gui;

import com.mojang.blaze3d.systems.RenderSystem;
import com.pycoder.journalmod.JournalMod;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

/** A small book-themed icon button that keeps vanilla focus, click, and narration behavior. */
final class JournalBookIconButton extends Button {
    static final int ICON_SIZE = 24;
    static final int TEXTURE_WIDTH = 72;
    static final int TEXTURE_HEIGHT = 48;
    static final ResourceLocation TEXTURE =
            new ResourceLocation(JournalMod.MOD_ID, "textures/gui/journal_book_buttons.png");

    private final Icon icon;

    JournalBookIconButton(int x, int y, Icon icon, Component label, OnPress onPress) {
        super(x, y, ICON_SIZE, ICON_SIZE, label, onPress, DEFAULT_NARRATION);
        this.icon = icon;
        setTooltip(Tooltip.create(label));
    }

    @Override
    public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
        int v = isHoveredOrFocused() ? ICON_SIZE : 0;
        graphics.blit(TEXTURE, getX(), getY(), (float) this.icon.u, (float) v,
                ICON_SIZE, ICON_SIZE, TEXTURE_WIDTH, TEXTURE_HEIGHT);
    }

    /** The page actions already play the book's page-turn sound. */
    @Override
    public void playDownSound(SoundManager soundManager) {}

    enum Icon {
        PREVIOUS(0),
        NEXT(24),
        CONTENTS(48);

        private final int u;

        Icon(int u) {
            this.u = u;
        }
    }
}
