package com.lastdream.coordshud.mixins;

import com.lastdream.coordshud.screen.ConfigScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(OptionsScreen.class)
public class OptionsScreenMixin extends Screen {

    protected OptionsScreenMixin(Text title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void addCoordsHudButton(CallbackInfo ci) {
        int buttonWidth = 150;
        int buttonX = this.width / 2 - 155;
        // Place it somewhere it doesn't overlap default options, 
        // usually near the top or bottom. We'll put it at the very top right corner.
        int buttonY = 5;

        this.addDrawableChild(ButtonWidget.builder(
                        Text.literal("CoordsHUD"),
                        button -> this.client.setScreen(new ConfigScreen()))
                .dimensions(this.width - 110, buttonY, 100, 20)
                .build());
    }
}
