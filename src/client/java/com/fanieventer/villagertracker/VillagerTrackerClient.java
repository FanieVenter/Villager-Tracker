package com.fanieventer.villagertracker;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class VillagerTrackerClient implements ClientModInitializer {

    // Keybind – toggling the HUD on/off
    public static KeyBinding TOGGLE_KEY;

    @Override
    public void onInitializeClient() {
        // 1) Register keybind  (default: V)
        TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.villagertracker.toggle",
                net.minecraft.client.input.InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_V,
                "key.category.villagertracker"
        ));

        // 2) Register HUD layer – placed right after the boss bar so it
        //    sits above most vanilla elements but below chat.
        HudElementRegistry.attachElementAfter(
                VanillaHudElements.BOSS_BAR,
                Identifier.of(VillagerTracker.MOD_ID, "tracker_hud"),
                new VillagerTrackerHud()
        );

        VillagerTracker.LOGGER.info("Villager Tracker (client) loaded. Press V to toggle.");
    }
}