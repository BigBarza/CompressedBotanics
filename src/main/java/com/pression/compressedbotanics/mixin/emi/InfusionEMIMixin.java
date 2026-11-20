package com.pression.compressedbotanics.mixin.emi;

import com.pression.compressedbotanics.mixin_interface.IInfusionTooltip;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.client.integration.emi.ManaInfusionEmiRecipe;

import java.awt.*;
import java.util.List;

@Mixin(ManaInfusionEmiRecipe.class)
public class InfusionEMIMixin {

    @Unique
    private String tooltip = "";

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void captureTooltip(ManaInfusionRecipe recipe, CallbackInfo ci){
        tooltip = ((IInfusionTooltip)recipe).getTooltip();
    }

    @Inject(method = "addWidgets", at = @At("TAIL"), remap = false)
    private void addTooltip(WidgetHolder widgets, CallbackInfo ci){
        if(tooltip.isEmpty()) return;
        Component text = Component.literal("[?]");
        Font font = Minecraft.getInstance().font;
        widgets.addText(text, 0,0,0x888888, true);
        widgets.addTooltipText(List.of(Component.translatable(tooltip)), 0,0, font.width(text.getVisualOrderText()), font.lineHeight);
    }

}
