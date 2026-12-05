package com.quickutils.mixin;

import com.quickutils.InventoryTweaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Mouse.class)
public abstract class MouseMixin {
    @Shadow @Final private MinecraftClient client;

    @Inject(method = "onMouseScroll", at = @At("HEAD"), cancellable = true)
    private void quickutils$scroll(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (window != client.getWindow().getHandle()) return;
        if (client.currentScreen instanceof HandledScreen<?> screen
                && InventoryTweaks.onScroll(client, screen, vertical)) {
            ci.cancel();
        }
    }
}
