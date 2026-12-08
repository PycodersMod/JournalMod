package com.pycoder.journalmod.item;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JournalItemBehaviorTest {
    @Test
    void disabledVoidProtectionDoesNotOverrideGravityOwnedByOtherBehavior() {
        assertEquals(JournalItemBehavior.VoidAction.NONE,
                JournalItemBehavior.resolveVoidAction(false, false, false));
    }

    @Test
    void disablingProtectionReleasesOnlyAnEntityAnchoredByJournalMod() {
        assertEquals(JournalItemBehavior.VoidAction.RELEASE,
                JournalItemBehavior.resolveVoidAction(false, true, false));
    }

    @Test
    void enabledProtectionAnchorsItemsOnlyAfterCrossingTheDimensionBoundary() {
        assertEquals(JournalItemBehavior.VoidAction.ANCHOR,
                JournalItemBehavior.resolveVoidAction(true, false, true));
        assertEquals(JournalItemBehavior.VoidAction.ANCHOR,
                JournalItemBehavior.resolveVoidAction(true, true, false));
        assertEquals(JournalItemBehavior.VoidAction.NONE,
                JournalItemBehavior.resolveVoidAction(true, false, false));
    }
}
