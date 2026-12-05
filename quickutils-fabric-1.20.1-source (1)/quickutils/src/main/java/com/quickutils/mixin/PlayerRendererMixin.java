package com.quickutils.mixin;

import com.quickutils.Settings;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Locale;

@Mixin(PlayerEntityRenderer.class)
public abstract class PlayerRendererMixin {
    private static final String TARGET =
            "renderLabelIfPresent(Lnet/minecraft/client/network/AbstractClientPlayerEntity;"
                    + "Lnet/minecraft/text/Text;Lnet/minecraft/client/util/math/MatrixStack;"
                    + "Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    private static AbstractClientPlayerEntity quickutils$current;

    @Inject(method = TARGET, at = @At("HEAD"))
    private void quickutils$capture(AbstractClientPlayerEntity player, Text text, MatrixStack matrices,
                                    VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        quickutils$current = player;
    }

    @ModifyVariable(method = TARGET, at = @At("HEAD"), argsOnly = true)
    private Text quickutils$addHealth(Text original) {
        AbstractClientPlayerEntity p = quickutils$current;
        if (!Settings.healthIndicator || p == null) return original;
        float hp = p.getHealth() + p.getAbsorptionAmount();
        Formatting color = hp > 14 ? Formatting.GREEN : hp > 7 ? Formatting.YELLOW : Formatting.RED;
        return original.copy().append(
                Text.literal(String.format(Locale.ROOT, " %.1f \u2764", hp)).formatted(color));
    }
}
