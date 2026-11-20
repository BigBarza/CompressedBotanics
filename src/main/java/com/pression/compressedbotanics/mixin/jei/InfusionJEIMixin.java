package com.pression.compressedbotanics.mixin.jei;

import com.pression.compressedbotanics.mixin_interface.IInfusionTooltip;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.client.integration.jei.ManaPoolRecipeCategory;

import java.util.ArrayList;
import java.util.List;

@Mixin(ManaPoolRecipeCategory.class)
public class InfusionJEIMixin {

    @Inject(method = "draw(Lvazkii/botania/api/recipe/ManaInfusionRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V", at = @At("TAIL"), remap = false)
    private void drawTooltipIcon(ManaInfusionRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics gui, double mouseX, double mouseY, CallbackInfo ci){
        String tooltip = ((IInfusionTooltip)recipe).getTooltip();
        if (tooltip.isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        Component text = Component.literal("[?]");
        gui.drawString(font, text, 0,0, 0x888888, true);
    }

    public List<Component> getTooltipStrings(Object obj, IRecipeSlotsView slots, double mouseX, double mouseY){
        List<Component> output = new ArrayList<>();
        if(obj instanceof ManaInfusionRecipe recipe) {
            String tooltipID = ((IInfusionTooltip) recipe).getTooltip();
            if (tooltipID.isEmpty()) return output;
            Component text = Component.literal("[?]");
            Component tooltip = Component.translatable(tooltipID);
            Font font = Minecraft.getInstance().font;
            if (mouseX > 0 && mouseX < font.width(text.getVisualOrderText()) && mouseY > 0 && mouseY < font.lineHeight) {
                output.add(tooltip);
            }
        }
        return output;
    }


}
