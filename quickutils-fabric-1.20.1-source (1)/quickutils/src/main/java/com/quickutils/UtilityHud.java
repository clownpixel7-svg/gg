package com.quickutils;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.util.math.Direction;

import java.util.Locale;

public final class UtilityHud {
    private UtilityHud() {}

    public static void render(DrawContext ctx, float tickDelta) {
        MinecraftClient c = MinecraftClient.getInstance();
        if (c.player == null || c.options.hudHidden || c.options.debugEnabled) return;
        TextRenderer tr = c.textRenderer;

        if (Settings.hud) {
            Direction dir = c.player.getHorizontalFacing();
            String facing = dir.getName().substring(0, 1).toUpperCase(Locale.ROOT) + dir.getName().substring(1);
            String[] lines = {
                    String.format(Locale.ROOT, "XYZ: %.1f / %.1f / %.1f", c.player.getX(), c.player.getY(), c.player.getZ()),
                    "Facing: " + facing,
                    "Totems: " + countItem(c.player.getInventory())
            };
            int y = 4;
            for (String line : lines) {
                ctx.drawTextWithShadow(tr, line, 4, y, 0xFFFFFF);
                y += 10;
            }
        }

        if (Settings.healthIndicator && c.targetedEntity instanceof LivingEntity target && target.isAlive()) {
            float hp = target.getHealth() + target.getAbsorptionAmount();
            String s = target.getDisplayName().getString() + "  "
                    + String.format(Locale.ROOT, "%.1f / %.1f", hp, target.getMaxHealth());
            int color = hp > target.getMaxHealth() * 0.7f ? 0x55FF55 : hp > target.getMaxHealth() * 0.35f ? 0xFFFF55 : 0xFF5555;
            int x = (ctx.getScaledWindowWidth() - tr.getWidth(s)) / 2;
            int y = ctx.getScaledWindowHeight() / 2 + 14;
            ctx.drawTextWithShadow(tr, s, x, y, color);
        }
    }

    private static int countItem(PlayerInventory inv) {
        int n = 0;
        for (int i = 0; i < inv.size(); i++) {
            if (inv.getStack(i).isOf(Items.TOTEM_OF_UNDYING)) n += inv.getStack(i).getCount();
        }
        return n;
    }
}
