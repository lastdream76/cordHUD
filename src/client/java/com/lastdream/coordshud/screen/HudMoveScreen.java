package com.lastdream.coordshud.screen;

import com.lastdream.coordshud.CoordsHudConfig;
import com.lastdream.coordshud.HudModule;
import com.lastdream.coordshud.HudRenderer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

public class HudMoveScreen extends Screen {

    private HudModule activeModule;
    private final Screen parent;
    private boolean dragging;
    private int dragOffsetX;
    private int dragOffsetY;

    public HudMoveScreen(HudModule initialModule, Screen parent) {
        super(Text.literal("Move HUD Modules"));
        activeModule = initialModule;
        this.parent = parent;
    }

    @Override
    public void close() {
        MinecraftClient.getInstance().setScreen(parent);
    }

    @Override
    public void render(DrawContext context, int mouseX, int mouseY, float delta) {
        renderBackground(context, mouseX, mouseY, delta);
        MinecraftClient client = MinecraftClient.getInstance();
        HudRenderer.render(context, client, true);

        String selection = activeModule == null ? "" : "Selected: " + activeModule.label + " | ";
        context.drawCenteredTextWithShadow(
                this.textRenderer,
                Text.literal(selection + "Drag modules to move them; hidden modules appear dim."),
                this.width / 2,
                this.height - 24,
                0xFFFFFFFF
        );
        super.render(context, mouseX, mouseY, delta);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubleClick) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            MinecraftClient client = MinecraftClient.getInstance();
            activeModule = HudRenderer.getModuleAt(client, click.x(), click.y());
            if (activeModule != null) {
                CoordsHudConfig.ModuleSettings settings = CoordsHudConfig.getModuleSettings(activeModule);
                dragOffsetX = (int) click.x() - settings.x;
                dragOffsetY = (int) click.y() - settings.y;
                dragging = true;
                return true;
            }
        }
        return super.mouseClicked(click, doubleClick);
    }

    @Override
    public boolean mouseDragged(Click click, double deltaX, double deltaY) {
        if (dragging && activeModule != null && click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT) {
            MinecraftClient client = MinecraftClient.getInstance();
            CoordsHudConfig.ModuleSettings settings = CoordsHudConfig.getModuleSettings(activeModule);
            int width = Math.round(HudRenderer.getModuleWidth(client, activeModule) * settings.scale);
            int height = Math.round(14 * settings.scale);
            int x = Math.max(0, Math.min((int) click.x() - dragOffsetX, this.width - width));
            int y = Math.max(0, Math.min((int) click.y() - dragOffsetY, this.height - height));
            CoordsHudConfig.setModulePosition(activeModule, x, y);
            return true;
        }
        return super.mouseDragged(click, deltaX, deltaY);
    }

    @Override
    public boolean mouseReleased(Click click) {
        if (click.button() == GLFW.GLFW_MOUSE_BUTTON_LEFT && dragging) {
            dragging = false;
            CoordsHudConfig.save();
            return true;
        }
        return super.mouseReleased(click);
    }

    @Override
    public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
    }
}
