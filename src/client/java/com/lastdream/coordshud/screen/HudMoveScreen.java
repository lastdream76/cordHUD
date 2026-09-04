package com.lastdream.coordshud.screen;

import com.lastdream.coordshud.CoordsHudConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudMoveScreen extends Screen {

    private boolean dragging;
    private boolean leftMouseWasPressed;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudMoveScreen() {
        super(Text.literal("Move HUD"));
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);

        boolean leftMousePressed = GLFW.glfwGetMouseButton(
                MinecraftClient.getInstance().getWindow().getHandle(),
                GLFW.GLFW_MOUSE_BUTTON_LEFT
        ) == GLFW.GLFW_PRESS;

        if (leftMousePressed && !leftMouseWasPressed && isInsideHud(mouseX, mouseY)) {
            dragging = true;
            dragOffsetX = mouseX - CoordsHudConfig.hudX;
            dragOffsetY = mouseY - CoordsHudConfig.hudY;
        }

        if (dragging && leftMousePressed) {
            CoordsHudConfig.hudX = Math.max(0, Math.min(mouseX - dragOffsetX, this.width - CoordsHudConfig.getScaledHudWidth()));
            CoordsHudConfig.hudY = Math.max(0, Math.min(mouseY - dragOffsetY, this.height - CoordsHudConfig.getScaledHudHeight()));
        }

        if (!leftMousePressed) {
            dragging = false;
        }

        leftMouseWasPressed = leftMousePressed;

        float scale = CoordsHudConfig.guiScale;

        context.getMatrices().pushMatrix();
        context.getMatrices().translate(CoordsHudConfig.hudX, CoordsHudConfig.hudY);
        context.getMatrices().scale(scale, scale);

        context.fill(0, 0, CoordsHudConfig.HUD_WIDTH, CoordsHudConfig.HUD_HEIGHT, CoordsHudConfig.getBackgroundColor(0x00FF00));
        context.drawText(
                MinecraftClient.getInstance().textRenderer,
                Text.literal("Drag with LMB"),
                8,
                8,
                0xFFFFFF,
                false
        );

        context.drawText(
                MinecraftClient.getInstance().textRenderer,
                Text.literal("ESC to return"),
                8,
                22,
                0xFFFFFF,
                false
        );

        context.getMatrices().popMatrix();

        super.render(context, mouseX, mouseY, delta);
    }

    private boolean isInsideHud(int mouseX, int mouseY) {
        return mouseX >= CoordsHudConfig.hudX
                && mouseX <= CoordsHudConfig.hudX + CoordsHudConfig.getScaledHudWidth()
                && mouseY >= CoordsHudConfig.hudY
                && mouseY <= CoordsHudConfig.hudY + CoordsHudConfig.getScaledHudHeight();
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }
}
