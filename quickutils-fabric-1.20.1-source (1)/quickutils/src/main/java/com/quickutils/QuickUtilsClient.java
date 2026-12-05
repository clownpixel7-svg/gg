package com.quickutils;

import com.quickutils.mixin.SimpleOptionAccessor;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.option.SimpleOption;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class QuickUtilsClient implements ClientModInitializer {
    private static final String CATEGORY = "category.quickutils";

    public static KeyBinding fullbrightKey, zoomKey, sprintKey, hudKey, healthKey, mouseKey;
    private static Double savedGamma = null;

    @Override
    public void onInitializeClient() {
        fullbrightKey = reg("fullbright", GLFW.GLFW_KEY_B);
        zoomKey = reg("zoom", GLFW.GLFW_KEY_Z);
        sprintKey = reg("autosprint", GLFW.GLFW_KEY_V);
        hudKey = reg("hud", GLFW.GLFW_KEY_H);
        healthKey = reg("health", GLFW.GLFW_KEY_J);
        mouseKey = reg("mousetweaks", GLFW.GLFW_KEY_UNKNOWN);

        ClientTickEvents.END_CLIENT_TICK.register(QuickUtilsClient::tick);
        HudRenderCallback.EVENT.register(UtilityHud::render);
        ClientLifecycleEvents.CLIENT_STOPPING.register(c -> {
            Settings.fullbright = false;
            applyGamma(c);
        });
    }

    private static KeyBinding reg(String name, int key) {
        return KeyBindingHelper.registerKeyBinding(
                new KeyBinding("key.quickutils." + name, InputUtil.Type.KEYSYM, key, CATEGORY));
    }

    private static void tick(MinecraftClient client) {
        if (client.player == null) return;

        while (fullbrightKey.wasPressed()) {
            Settings.fullbright = !Settings.fullbright;
            applyGamma(client);
            toast(client, "Fullbright", Settings.fullbright);
        }
        while (sprintKey.wasPressed()) {
            Settings.autoSprint = !Settings.autoSprint;
            toast(client, "Auto Sprint", Settings.autoSprint);
        }
        while (hudKey.wasPressed()) {
            Settings.hud = !Settings.hud;
            toast(client, "Info HUD", Settings.hud);
        }
        while (healthKey.wasPressed()) {
            Settings.healthIndicator = !Settings.healthIndicator;
            toast(client, "Health Indicators", Settings.healthIndicator);
        }
        while (mouseKey.wasPressed()) {
            Settings.mouseTweaks = !Settings.mouseTweaks;
            toast(client, "Mouse Tweaks", Settings.mouseTweaks);
        }

        // keep gamma boosted even if the options screen touched it
        if (Settings.fullbright) applyGamma(client);

        // auto sprint
        if (Settings.autoSprint) {
            ClientPlayerEntity p = client.player;
            if (client.options.forwardKey.isPressed()
                    && !p.isSneaking()
                    && !p.horizontalCollision
                    && !p.isUsingItem()
                    && p.getHungerManager().getFoodLevel() > 6) {
                p.setSprinting(true);
            }
        }
    }

    @SuppressWarnings("unchecked")
    private static void applyGamma(MinecraftClient client) {
        if (client.options == null) return;
        SimpleOption<Double> gamma = client.options.getGamma();
        if (Settings.fullbright) {
            if (savedGamma == null) savedGamma = gamma.getValue();
            ((SimpleOptionAccessor<Double>) (Object) gamma).quickutils$setRawValue(16.0);
        } else if (savedGamma != null) {
            gamma.setValue(savedGamma);
            savedGamma = null;
        }
    }

    private static void toast(MinecraftClient client, String name, boolean on) {
        client.player.sendMessage(Text.literal(name + ": " + (on ? "ON" : "OFF")), true);
    }
}
