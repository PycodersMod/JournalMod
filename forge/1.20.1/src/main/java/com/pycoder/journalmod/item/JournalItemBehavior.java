package com.pycoder.journalmod.item;

import com.pycoder.journalmod.config.ModConfig;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.phys.Vec3;

final class JournalItemBehavior {
    private static final String VOID_RESCUE_ANCHORED_TAG = "journalmod:void_rescue_anchored";

    enum VoidAction {
        NONE,
        ANCHOR,
        RELEASE
    }

    private JournalItemBehavior() {}

    static VoidAction resolveVoidAction(boolean enabled, boolean ownedAnchor, boolean belowBoundary) {
        if (enabled && (belowBoundary || ownedAnchor)) {
            return VoidAction.ANCHOR;
        }
        if (ownedAnchor && !enabled) {
            return VoidAction.RELEASE;
        }
        return VoidAction.NONE;
    }

    static boolean onEntityItemUpdate(ItemEntity entity) {
        if (entity.level().isClientSide) {
            return false;
        }

        if (ModConfig.JOURNAL_ITEM_LAVA_RESISTANCE.get() && entity.isInLava()) {
            entity.setRemainingFireTicks(0);
        }

        double boundaryY = entity.level().getMinBuildHeight();
        var persistentData = entity.getPersistentData();
        boolean ownedAnchor = persistentData.getBoolean(VOID_RESCUE_ANCHORED_TAG);
        VoidAction action = resolveVoidAction(
                ModConfig.JOURNAL_ITEM_VOID_RESISTANCE.get(),
                ownedAnchor,
                entity.getY() < boundaryY);

        if (action == VoidAction.ANCHOR) {
            entity.setNoGravity(true);
            persistentData.putBoolean(VOID_RESCUE_ANCHORED_TAG, true);
            entity.setPos(entity.getX(), boundaryY + 0.05D, entity.getZ());
            entity.setDeltaMovement(Vec3.ZERO);
        } else if (action == VoidAction.RELEASE) {
            entity.setNoGravity(false);
            persistentData.remove(VOID_RESCUE_ANCHORED_TAG);
        }
        return false;
    }
}
