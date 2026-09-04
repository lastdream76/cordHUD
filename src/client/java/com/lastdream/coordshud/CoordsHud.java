package com.lastdream.coordshud;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.registry.RegistryKey;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;
import net.minecraft.util.math.Direction;
import net.minecraft.world.biome.Biome;
import org.lwjgl.glfw.GLFW;

public class CoordsHud implements ClientModInitializer {

    private static boolean hudVisible = true;
    private static final int MIN_ZOOM_FOV = 30;
    private static final float ZOOM_FOV_MULTIPLIER = 0.4f;

    private static KeyBinding toggleHudKey;
    private static KeyBinding zoomKey;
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

        ClientTickEvents.END_CLIENT_TICK.register(client -> {

            if (client.player == null) return;

            while (toggleHudKey.wasPressed()) {
                hudVisible = !hudVisible;
            }

            handleZoom(client);
        });

        HudRenderCallback.EVENT.register((context, tickDelta) -> {

            if (!hudVisible) return;

            MinecraftClient client = MinecraftClient.getInstance();

            if (client.player == null || client.world == null) return;

            int x = CoordsHudConfig.hudX;
            int y = CoordsHudConfig.hudY;
            float scale = CoordsHudConfig.guiScale;

            int offset = 6;

            int px = (int) client.player.getX();
            int py = (int) client.player.getY();
            int pz = (int) client.player.getZ();

            Direction dir = client.player.getHorizontalFacing();

            String facing = switch (dir) {
                case NORTH -> "N";
                case SOUTH -> "S";
                case EAST -> "E";
                case WEST -> "W";
                default -> "?";
            };

            RegistryKey<Biome> biomeKey =
                    client.world.getBiome(client.player.getBlockPos()).getKey().orElse(null);

            String biomeName = "Unknown";

            if (biomeKey != null) {
                biomeName = biomeKey.getValue().getPath();
                biomeName =
                        biomeName.substring(0, 1).toUpperCase()
                                + biomeName.substring(1);
            }

            double vx = client.player.getVelocity().x;
            double vz = client.player.getVelocity().z;

            double speed = Math.sqrt(vx * vx + vz * vz) * 20;

            float yaw = client.player.getYaw();
            float pitch = client.player.getPitch();

            long time = client.world.getTimeOfDay() % 24000;

            int hours = (int) ((time / 1000 + 6) % 24);
            int minutes = (int) ((time % 1000) * 60 / 1000);

            long day = client.world.getTimeOfDay() / 24000 + 1;

            String timeText = String.format("%02d:%02d (Day %d)", hours, minutes, day);

            context.getMatrices().pushMatrix();
            context.getMatrices().translate(x, y);
            context.getMatrices().scale(scale, scale);

            context.fill(0, 0, CoordsHudConfig.HUD_WIDTH, CoordsHudConfig.HUD_HEIGHT, CoordsHudConfig.getBackgroundColor(0x000000));

            if (CoordsHudConfig.showCoords) {
                context.drawText(client.textRenderer,
                        Text.literal("X: " + px + " Y: " + py + " Z: " + pz)
                                .formatted(Formatting.WHITE),
                        8, offset, 0xFFFFFFFF, false);
                offset += 12;
            }

            if (CoordsHudConfig.showFacing) {
                context.drawText(client.textRenderer,
                        Text.literal("Facing: " + facing)
                                .formatted(Formatting.AQUA),
                        8, offset, 0xFFFFFFFF, false);
                offset += 12;
            }

            if (CoordsHudConfig.showBiome) {
                context.drawText(client.textRenderer,
                        Text.literal("Biome: " + biomeName)
                                .formatted(Formatting.GREEN),
                        8, offset, 0xFFFFFFFF, false);
                offset += 12;
            }

            if (CoordsHudConfig.showSpeed) {
                context.drawText(client.textRenderer,
                        Text.literal(String.format("Speed: %.2f m/s", speed))
                                .formatted(Formatting.YELLOW),
                        8, offset, 0xFFFFFFFF, false);
                offset += 12;
            }

            if (CoordsHudConfig.showAngle) {
                context.drawText(client.textRenderer,
                        Text.literal("Angle: " + (int) yaw + " / " + (int) pitch)
                                .formatted(Formatting.LIGHT_PURPLE),
                        8, offset, 0xFFFFFFFF, false);
                offset += 12;
            }

            if (CoordsHudConfig.showTime) {
                context.drawText(client.textRenderer,
                        Text.literal(timeText)
                                .formatted(Formatting.GOLD),
                        8, offset, 0xFFFFFFFF, false);
            }

            context.getMatrices().popMatrix();

        });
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
