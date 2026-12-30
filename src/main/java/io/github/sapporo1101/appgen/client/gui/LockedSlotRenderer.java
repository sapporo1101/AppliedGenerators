package io.github.sapporo1101.appgen.client.gui;

import io.github.sapporo1101.appgen.client.button.AGIcon;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.inventory.Slot;

public final class LockedSlotRenderer {
    private static final int BACKGROUND_OVERLAY = 0x73F8F9FC;
    private static final int FOREGROUND_OVERLAY = 0x46F5F6FC;
    private static final int LOCK_ICON_OFFSET_X = 11;
    private static final int LOCK_ICON_OFFSET_Y = 10;

    private LockedSlotRenderer() {
    }

    public static void drawBackground(GuiGraphics guiGraphics, Slot slot) {
        guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, BACKGROUND_OVERLAY);
    }

    public static void drawForeground(GuiGraphics guiGraphics, Slot slot) {
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(0.0F, 0.0F, 350.0F);
        guiGraphics.fill(slot.x, slot.y, slot.x + 16, slot.y + 16, FOREGROUND_OVERLAY);
        AGIcon.SLOT_LOCKED.getBlitter()
                .dest(slot.x + LOCK_ICON_OFFSET_X, slot.y + LOCK_ICON_OFFSET_Y)
                .blit(guiGraphics);
        guiGraphics.pose().popPose();
    }
}
