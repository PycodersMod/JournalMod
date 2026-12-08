package com.pycoder.journalmod.item;

import com.pycoder.journalmod.config.ModConfig;
import com.pycoder.journalmod.player.JournalBookSpaceData;
import com.pycoder.journalmod.progress.JournalMilestoneTrigger;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageTypes;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

import java.util.List;

public class JournalPageItem extends Item {
    
    private static final String PAGE_ID_TAG = "PageId";

    public JournalPageItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean isFireResistant() {
        return ModConfig.JOURNAL_ITEM_FIRE_RESISTANCE.get();
    }

    @Override
    public boolean canBeHurtBy(DamageSource source) {
        if (source.is(DamageTypes.LAVA)) {
            return !ModConfig.JOURNAL_ITEM_LAVA_RESISTANCE.get();
        }
        if (source.is(DamageTypeTags.IS_FIRE)) {
            return !ModConfig.JOURNAL_ITEM_FIRE_RESISTANCE.get();
        }
        return super.canBeHurtBy(source);
    }

    @Override
    public boolean onEntityItemUpdate(ItemStack stack, ItemEntity entity) {
        return JournalItemBehavior.onEntityItemUpdate(entity);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack pageStack = player.getItemInHand(hand);
        if (level.isClientSide) return InteractionResultHolder.sidedSuccess(pageStack, true);
        if (!(player instanceof ServerPlayer serverPlayer)) return InteractionResultHolder.fail(pageStack);

        int pageId = getPageId(pageStack);
        boolean usingSpace = ModConfig.JOURNAL_BOOK_SPACE_ENABLED.get();
        ItemStack journalBook;

        if (usingSpace) {
            if (!JournalBookSpaceData.isOpen(serverPlayer.getPersistentData())) {
                serverPlayer.displayClientMessage(Component.translatable("message.journalmod.space_not_open"), true);
                return InteractionResultHolder.fail(pageStack);
            }
            journalBook = JournalBookSpaceData.readBook(serverPlayer.getPersistentData());
            if (journalBook.isEmpty() || !(journalBook.getItem() instanceof JournalBookItem)) {
                serverPlayer.displayClientMessage(Component.translatable("message.journalmod.space_storage_invalid"), true);
                return InteractionResultHolder.fail(pageStack);
            }
        } else {
            journalBook = findJournalBook(player);
            if (journalBook.isEmpty()) {
                player.displayClientMessage(Component.translatable("message.journalmod.no_journal_book"), true);
                return InteractionResultHolder.fail(pageStack);
            }
        }

        if (JournalBookItem.hasPage(journalBook, pageId)) {
            player.displayClientMessage(Component.translatable("message.journalmod.page_already_added"), true);
            return InteractionResultHolder.fail(pageStack);
        }

        if (usingSpace) {
            JournalBookSpaceData.AddPageResult result =
                    JournalBookSpaceData.addPage(serverPlayer.getPersistentData(), pageId);
            if (result != JournalBookSpaceData.AddPageResult.ADDED) {
                if (result == JournalBookSpaceData.AddPageResult.STORAGE_INVALID) {
                    player.displayClientMessage(Component.translatable("message.journalmod.space_storage_invalid"), true);
                }
                return InteractionResultHolder.fail(pageStack);
            }
            journalBook = JournalBookSpaceData.readBook(serverPlayer.getPersistentData());
        } else if (!JournalBookItem.addPage(journalBook, pageId)) {
            return InteractionResultHolder.fail(pageStack);
        }
        JournalMilestoneTrigger.fireForCollectedBook(serverPlayer, journalBook);

        player.displayClientMessage(Component.translatable("message.journalmod.page_added"), true);
        pageStack.shrink(1);
        level.playSound(null, player.blockPosition(),
                SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.2F);
        return InteractionResultHolder.sidedSuccess(pageStack, false);
    }

    private ItemStack findJournalBook(Player player) {
        ItemStack offhand = player.getOffhandItem();
        if (offhand.getItem() instanceof JournalBookItem) {
            return offhand;
        }
        
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            if (stack.getItem() instanceof JournalBookItem) {
                return stack;
            }
        }
        
        return ItemStack.EMPTY;
    }

    public static int getPageId(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag == null ? 1 : PageIdKey.readAndNormalize(tag);
    }

    public static void setPageId(ItemStack stack, int pageId) {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt(PAGE_ID_TAG, pageId);
    }

    @Override
    @OnlyIn(Dist.CLIENT)
    public void appendHoverText(ItemStack stack, @Nullable Level level, 
                                List<Component> tooltip, TooltipFlag flag) {
        int pageId = getPageId(stack);
        tooltip.add(Component.translatable("item.journalmod.journal_page.tooltip.id", pageId));
        tooltip.add(Component.literal("§7" + ModConfig.getPageName(pageId)));
        tooltip.add(Component.empty());
        tooltip.add(Component.translatable("item.journalmod.journal_page.tooltip.hint"));
        
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public Component getName(ItemStack stack) {
        return nameForPageId(getPageId(stack));
    }

    static Component nameForPageId(int pageId) {
        return Component.literal(ModConfig.getPageName(pageId));
    }
}
