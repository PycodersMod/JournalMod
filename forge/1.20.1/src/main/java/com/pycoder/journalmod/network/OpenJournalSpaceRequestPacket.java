package com.pycoder.journalmod.network;

import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.item.ModItems;
import com.pycoder.journalmod.player.JournalBookSpaceData;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.network.NetworkEvent;
import net.minecraftforge.network.PacketDistributor;

import java.util.function.Supplier;

/** Empty client request; all journal data is read from the authenticated server player. */
public final class OpenJournalSpaceRequestPacket {
    public OpenJournalSpaceRequestPacket() {}
    public OpenJournalSpaceRequestPacket(FriendlyByteBuf ignored) {}

    public void toBytes(FriendlyByteBuf ignored) {}

    public void handle(Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player == null || !ModConfig.JOURNAL_BOOK_SPACE_ENABLED.get()
                    || !JournalBookSpaceData.isOpen(player.getPersistentData())) return;
            ItemStack book = JournalBookSpaceData.readBook(player.getPersistentData());
            if (book.isEmpty() || book.getItem() != ModItems.JOURNAL_BOOK.get()) return;
            ModMessages.INSTANCE.send(PacketDistributor.PLAYER.with(() -> player), new OpenJournalBookPacket(book));
        });
        context.setPacketHandled(true);
    }
}
