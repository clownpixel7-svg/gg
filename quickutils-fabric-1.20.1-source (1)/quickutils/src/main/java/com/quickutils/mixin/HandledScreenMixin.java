package com.quickutils.mixin;

import com.quickutils.InventoryTweaks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HandledScreen.class)
public abstract class HandledScreenMixin {
    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void quickutils$click(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        InventoryTweaks.onClick(MinecraftClient.getInstance(), (HandledScreen<?>) (Object) this, button);
    }

    @Inject(method = "mouseDragged", at = @At("HEAD"))
    private void quickutils$drag(double mouseX, double mouseY, int button, double dx, double dy,
                                 CallbackInfoReturnable<Boolean> cir) {
        InventoryTweaks.onDrag(MinecraftClient.getInstance(), (HandledScreen<?>) (Object) this, button);
    }

    @Inject(method = "mouseReleased", at = @At("HEAD"))
    private void quickutils$release(double mouseX, double mouseY, int button, CallbackInfoReturnable<Boolean> cir) {
        InventoryTweaks.onRelease();
    }
}
