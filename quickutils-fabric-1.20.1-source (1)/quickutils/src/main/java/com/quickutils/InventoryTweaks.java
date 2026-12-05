package com.quickutils;

import com.quickutils.mixin.HandledScreenAccessor;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.CreativeInventoryScreen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.inventory.CraftingResultInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.ScreenHandler;
import net.minecraft.screen.slot.Slot;
import net.minecraft.screen.slot.SlotActionType;

import java.util.HashSet;
import java.util.Set;

/** Mouse Tweaks-style helpers: wheel transfers one item, shift+drag quick-moves slots. */
public final class InventoryTweaks {
    private static final Set<Integer> VISITED = new HashSet<>();

    private InventoryTweaks() {}

    // ---- slot classification ----
    private static boolean isResult(Slot s) {
        return s.inventory instanceof CraftingResultInventory;
    }

    /** 1 = player main inventory/hotbar, 2 = container slot, 0 = other (armor, offhand, result) */
    private static int side(Slot s) {
        if (isResult(s)) return 0;
        if (s.inventory instanceof PlayerInventory) return s.getIndex() < 36 ? 1 : 0;
        return 2;
    }

    private static boolean canAccept(Slot dest, ItemStack stack) {
        if (!dest.canInsert(stack)) return false;
        ItemStack cur = dest.getStack();
        if (cur.isEmpty()) return true;
        return ItemStack.canCombine(cur, stack)
                && cur.getCount() < Math.min(cur.getMaxCount(), dest.getMaxItemCount(cur));
    }

    private static void click(MinecraftClient c, ScreenHandler h, int slotId, int button, SlotActionType type) {
        c.interactionManager.clickSlot(h.syncId, slotId, button, type, c.player);
    }

    private static boolean usable(MinecraftClient c, HandledScreen<?> screen) {
        return Settings.mouseTweaks
                && c.interactionManager != null
                && c.player != null
                && !(screen instanceof CreativeInventoryScreen);
    }

    // ---- mouse wheel ----
    public static boolean onScroll(MinecraftClient c, HandledScreen<?> screen, double amount) {
        if (!usable(c, screen) || amount == 0) return false;
        ScreenHandler h = screen.getScreenHandler();
        if (!h.getCursorStack().isEmpty()) return false;

        Slot hovered = ((HandledScreenAccessor) screen).quickutils$getFocusedSlot();
        if (hovered == null || side(hovered) == 0) return false;

        if (amount > 0) {
            // scroll up: push ONE item from hovered slot to the other side
            if (!hovered.hasStack()) return false;
            Slot dest = findDest(h, hovered, hovered.getStack());
            if (dest == null) return false;
            transferOne(c, h, hovered, dest);
            return true;
        } else {
            // scroll down: pull ONE matching item from the other side into hovered slot
            if (!hovered.hasStack()) return false;
            ItemStack stack = hovered.getStack();
            for (Slot s : h.slots) {
                int sd = side(s);
                if (s == hovered || sd == 0 || sd == side(hovered)) continue;
                if (!s.hasStack() || !ItemStack.canCombine(s.getStack(), stack)) continue;
                if (!canAccept(hovered, s.getStack())) continue;
                transferOne(c, h, s, hovered);
                return true;
            }
            return false;
        }
    }

    private static Slot findDest(ScreenHandler h, Slot from, ItemStack stack) {
        int fromSide = side(from);
        for (int pass = 0; pass < 2; pass++) {
            for (Slot d : h.slots) {
                int ds = side(d);
                if (d == from || ds == 0 || ds == fromSide) continue;
                if ((pass == 0) == d.getStack().isEmpty()) continue; // pass 0: stack onto existing, pass 1: empty slots
                if (canAccept(d, stack)) return d;
            }
        }
        return null;
    }

    private static void transferOne(MinecraftClient c, ScreenHandler h, Slot src, Slot dst) {
        click(c, h, src.id, 0, SlotActionType.PICKUP); // pick up stack
        click(c, h, dst.id, 1, SlotActionType.PICKUP); // right click: place one
        click(c, h, src.id, 0, SlotActionType.PICKUP); // put the rest back
    }

    // ---- shift + drag ----
    public static void onClick(MinecraftClient c, HandledScreen<?> screen, int button) {
        VISITED.clear();
        if (!usable(c, screen) || button != 0 || !HandledScreen.hasShiftDown()) return;
        Slot s = ((HandledScreenAccessor) screen).quickutils$getFocusedSlot();
        if (s != null) VISITED.add(s.id); // vanilla already handles this first click
    }

    public static void onDrag(MinecraftClient c, HandledScreen<?> screen, int button) {
        if (!usable(c, screen) || button != 0 || !HandledScreen.hasShiftDown()) return;
        ScreenHandler h = screen.getScreenHandler();
        if (!h.getCursorStack().isEmpty()) return;
        Slot s = ((HandledScreenAccessor) screen).quickutils$getFocusedSlot();
        if (s == null || isResult(s) || !s.hasStack()) return;
        if (VISITED.add(s.id)) {
            click(c, h, s.id, 0, SlotActionType.QUICK_MOVE);
        }
    }

    public static void onRelease() {
        VISITED.clear();
    }
}
