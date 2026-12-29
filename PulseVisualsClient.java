package com.example.pulsevisuals;

import com.example.pulsevisuals.config.VisualConfig;
import com.example.pulsevisuals.gui.VisualsScreen;
import com.example.pulsevisuals.render.HudRenderer;
import com.example.pulsevisuals.render.WorldVisualsRenderer;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

public class PulseVisualsClient implements ClientModInitializer {
    public static final String MOD_ID = "pulsevisuals";
    public static final VisualConfig CONFIG = VisualConfig.load();
    public static KeyBinding openMenuKey;

    @Override
    public void onInitializeClient() {
        openMenuKey = KeyBindingHelper.registerKeyBinding(new KeyBinding(
                "key.pulsevisuals.menu",
                InputUtil.Type.KEYSYM,
                GLFW.GLFW_KEY_RIGHT_SHIFT,
                "key.categories.pulsevisuals"
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenuKey.wasPressed()) {
                if (client.player != null) {
                    client.setScreen(new VisualsScreen());
                }
            }
            WorldVisualsRenderer.tick(client);
        });

        HudRenderCallback.EVENT.register(new HudRenderer());
        WorldRenderEvents.AFTER_TRANSLUCENT.register(new WorldVisualsRenderer());
    }
}
