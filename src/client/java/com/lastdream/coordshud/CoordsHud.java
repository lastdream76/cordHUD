package com.lastdream.coordshud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class CoordsHud implements ClientModInitializer {

    private static boolean hudVisible = true;
    private static final int MIN_ZOOM_FOV = 30;
    private static final float ZOOM_FOV_MULTIPLIER = 0.4f;

    private static KeyBinding toggleHudKey;
    private static KeyBinding zoomKey;
    private static KeyBinding copyCoordinatesKey;
    private static Integer fovBeforeZoom;

    @Override
    public void onInitializeClient() {
        CoordsHudConfig.load();
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> CoordsHudConfig.save());

        toggleHudKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.coordshud.toggle",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_H,
                        KeyBinding.Category.MISC
                )
        );
        zoomKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.coordshud.zoom",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_Z,
                        KeyBinding.Category.MISC
                )
        );
        copyCoordinatesKey = KeyBindingHelper.registerKeyBinding(
                new KeyBinding(
                        "key.coordshud.copy_coordinates",
                        InputUtil.Type.KEYSYM,
                        GLFW.GLFW_KEY_C,
                        KeyBinding.Category.MISC
                )
        );

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null) {
                return;
            }

            while (toggleHudKey.wasPressed()) {
                hudVisible = !hudVisible;
            }
            while (copyCoordinatesKey.wasPressed()) {
                copyCoordinates(client);
            }
            handleZoom(client);
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            if (hudVisible && client.player != null && client.world != null) {
                HudRenderer.render(context, client, false);
            }
        });
    }

    private static void copyCoordinates(MinecraftClient client) {
        var position = client.player.getBlockPos();
        String coordinates = "X: " + position.getX() + " Y: " + position.getY() + " Z: " + position.getZ();
        client.keyboard.setClipboard(coordinates);
        client.player.sendMessage(Text.literal("Coordinates copied: " + coordinates), true);
    }

    private static void handleZoom(MinecraftClient client) {
        if (!CoordsHudConfig.enableZoom) {
            return;
        }

        if (zoomKey.isPressed()) {
            if (fovBeforeZoom == null) {
                fovBeforeZoom = client.options.getFov().getValue();
                client.options.getFov().setValue(getZoomFov(fovBeforeZoom));
            }
            return;
        }

        if (fovBeforeZoom != null) {
            client.options.getFov().setValue(fovBeforeZoom);
            fovBeforeZoom = null;
        }
    }

    private static int getZoomFov(int baseFov) {
        return Math.max(MIN_ZOOM_FOV, Math.round(baseFov * ZOOM_FOV_MULTIPLIER));
    }
}
