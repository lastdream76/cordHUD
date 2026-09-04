package com.lastdream.coordshud.screen;

import com.lastdream.coordshud.CoordsHudConfig;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private TextFieldWidget scaleField;
    private SliderWidget opacitySlider;

    public ConfigScreen() {
        super(Text.literal("CoordsHUD Settings"));
    }

    @Override
    protected void init() {

        int y = Math.max(8, this.height / 10 - 24);

        addToggle("Coords: " + (CoordsHudConfig.showCoords ? "ON" : "OFF"), () -> CoordsHudConfig.showCoords = !CoordsHudConfig.showCoords, y);
        y += 24;

        addToggle("Facing: " + (CoordsHudConfig.showFacing ? "ON" : "OFF"), () -> CoordsHudConfig.showFacing = !CoordsHudConfig.showFacing, y);
        y += 24;

        addToggle("Biome: " + (CoordsHudConfig.showBiome ? "ON" : "OFF"), () -> CoordsHudConfig.showBiome = !CoordsHudConfig.showBiome, y);
        y += 24;

        addToggle("Speed: " + (CoordsHudConfig.showSpeed ? "ON" : "OFF"), () -> CoordsHudConfig.showSpeed = !CoordsHudConfig.showSpeed, y);
        y += 24;

        addToggle("Angle: " + (CoordsHudConfig.showAngle ? "ON" : "OFF"), () -> CoordsHudConfig.showAngle = !CoordsHudConfig.showAngle, y);
        y += 24;

        addToggle("Time: " + (CoordsHudConfig.showTime ? "ON" : "OFF"), () -> CoordsHudConfig.showTime = !CoordsHudConfig.showTime, y);
        y += 30;

        addToggle(
                "Enable Zoom: " + (CoordsHudConfig.enableZoom ? "ON" : "OFF"),
                () -> CoordsHudConfig.enableZoom = !CoordsHudConfig.enableZoom,
                y
        );
        y += 30;

        scaleField = new TextFieldWidget(
                this.textRenderer,
                this.width / 2 - 100,
                y,
                90,
                BUTTON_HEIGHT,
                Text.literal("Scale")
        );
        scaleField.setMaxLength(4);
        scaleField.setText(String.valueOf(CoordsHudConfig.guiScale));
        addDrawableChild(scaleField);

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Apply"),
                button -> applyScale()
        ).dimensions(this.width / 2 - 4, y, 50, BUTTON_HEIGHT).build());

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Reset"),
                button -> {
                    CoordsHudConfig.resetLayout();
                    CoordsHudConfig.save();
                    clearAndInit();
                }
        ).dimensions(this.width / 2 + 50, y, 50, BUTTON_HEIGHT).build());
        y += 30;

        opacitySlider = new SliderWidget(
                this.width / 2 - 100,
                y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                Text.literal("Background opacity"),
                CoordsHudConfig.backgroundOpacity / 255.0
        ) {
            @Override
            protected void updateMessage() {
                int percent = (int) Math.round(this.value * 100.0);
                this.setMessage(Text.literal("Background opacity: " + percent + "%"));
            }

            @Override
            protected void applyValue() {
                CoordsHudConfig.setBackgroundOpacity((int) Math.round(this.value * 255.0));
                CoordsHudConfig.save();
            }

            {
                updateMessage();
            }
        };
        addDrawableChild(opacitySlider);
        y += 30;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Move HUD"),
                button -> MinecraftClient.getInstance().setScreen(new HudMoveScreen())
        ).dimensions(this.width / 2 - 100, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private void applyScale() {
        try {
            float scale = Float.parseFloat(scaleField.getText().replace(',', '.'));
            CoordsHudConfig.setGuiScale(scale);
            CoordsHudConfig.save();
        } catch (NumberFormatException ignored) {
        }

        clearAndInit();
    }

    private void addToggle(String name, Runnable action, int y) {

        addDrawableChild(ButtonWidget.builder(
                Text.literal(name),
                button -> {
                    action.run();
                    CoordsHudConfig.save();
                    clearAndInit();
                }
        ).dimensions(this.width / 2 - 100, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());

    }
}
