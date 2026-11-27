package com.lastdream.coordshud.screen;

import com.lastdream.coordshud.CoordsHudConfig;
import com.lastdream.coordshud.HudModule;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.Text;

public class ConfigScreen extends Screen {

    private static final int BUTTON_WIDTH = 200;
    private static final int BUTTON_HEIGHT = 20;
    private HudModule selectedModule = HudModule.COORDS;
    private TextFieldWidget scaleField;
    private ButtonWidget scaleButton;

    public ConfigScreen() {
        super(Text.literal("CoordsHUD Settings"));
    }

    @Override
    protected void init() {
        int center = this.width / 2;
        int y = Math.max(12, this.height / 10 - 12);

        addDrawableChild(ButtonWidget.builder(Text.literal("<"), button -> selectModule(-1))
                .dimensions(center - 100, y, 35, BUTTON_HEIGHT).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(selectedModule.label), button -> selectModule(1))
                .dimensions(center - 62, y, 124, BUTTON_HEIGHT).build());
        addDrawableChild(ButtonWidget.builder(Text.literal(">"), button -> selectModule(1))
                .dimensions(center + 65, y, 35, BUTTON_HEIGHT).build());
        y += 26;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Visible: " + (CoordsHudConfig.isModuleEnabled(selectedModule) ? "ON" : "OFF")),
                button -> {
                    CoordsHudConfig.setModuleEnabled(
                            selectedModule,
                            !CoordsHudConfig.isModuleEnabled(selectedModule)
                    );
                    CoordsHudConfig.save();
                    clearAndInit();
                }
        ).dimensions(center - 100, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        y += 26;

        scaleField = new TextFieldWidget(
                this.textRenderer,
                center - 100,
                y,
                90,
                BUTTON_HEIGHT,
                Text.literal("Scale")
        );
        scaleField.setMaxLength(4);
        scaleField.setText(String.valueOf(CoordsHudConfig.getModuleSettings(selectedModule).scale));
        addDrawableChild(scaleField);
        scaleButton = ButtonWidget.builder(Text.literal("Apply scale"), button -> applyScale())
                .dimensions(center - 4, y, 104, BUTTON_HEIGHT).build();
        addDrawableChild(scaleButton);
        y += 26;

        SliderWidget opacitySlider = new SliderWidget(
                center - 100,
                y,
                BUTTON_WIDTH,
                BUTTON_HEIGHT,
                Text.literal("Module opacity"),
                CoordsHudConfig.getModuleSettings(selectedModule).opacity / 255.0
        ) {
            @Override
            protected void updateMessage() {
                int percent = (int) Math.round(this.value * 100.0);
                this.setMessage(Text.literal("Module opacity: " + percent + "%"));
            }

            @Override
            protected void applyValue() {
                CoordsHudConfig.setModuleOpacity(selectedModule, (int) Math.round(this.value * 255.0));
                CoordsHudConfig.save();
            }
        };
        addDrawableChild(opacitySlider);
        y += 26;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Enable Zoom: " + (CoordsHudConfig.enableZoom ? "ON" : "OFF")),
                button -> {
                    CoordsHudConfig.enableZoom = !CoordsHudConfig.enableZoom;
                    CoordsHudConfig.save();
                    clearAndInit();
                }
        ).dimensions(center - 100, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        y += 26;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Move HUD Modules"),
                button -> MinecraftClient.getInstance().setScreen(new HudMoveScreen(selectedModule, this))
        ).dimensions(center - 100, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
        y += 26;

        addDrawableChild(ButtonWidget.builder(
                Text.literal("Reset Module Layout"),
                button -> {
                    CoordsHudConfig.resetLayout();
                    CoordsHudConfig.save();
                    clearAndInit();
                }
        ).dimensions(center - 100, y, BUTTON_WIDTH, BUTTON_HEIGHT).build());
    }

    private void selectModule(int direction) {
        HudModule[] modules = HudModule.values();
        int index = (selectedModule.ordinal() + direction + modules.length) % modules.length;
        selectedModule = modules[index];
        clearAndInit();
    }

    private void applyScale() {
        try {
            float scale = Float.parseFloat(scaleField.getText().replace(',', '.'));
            if (!Float.isFinite(scale)) {
                scaleButton.setMessage(Text.literal("Enter scale 0.5-3.0"));
                return;
            }
            CoordsHudConfig.setModuleScale(selectedModule, scale);
            CoordsHudConfig.save();
        } catch (NumberFormatException ignored) {
            scaleButton.setMessage(Text.literal("Enter scale 0.5-3.0"));
            return;
        }
        clearAndInit();
    }
}
