package com.pression.compressedbotanics.mixin.jei;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.pression.compressedbotanics.mixin_interface.IInfusionRecipe;
import mezz.jei.api.gui.builder.IIngredientAcceptor;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.LiquidBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.api.recipe.StateIngredient;
import vazkii.botania.client.integration.jei.ManaPoolRecipeCategory;
import vazkii.botania.client.integration.shared.OrechidUIHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

@Mixin(ManaPoolRecipeCategory.class)
public class InfusionJEIMixin {

    @Inject(method = "draw(Lvazkii/botania/api/recipe/ManaInfusionRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V", at = @At("TAIL"), remap = false)
    private void drawTooltipIcon(ManaInfusionRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics gui, double mouseX, double mouseY, CallbackInfo ci){
        String tooltip = ((IInfusionRecipe)recipe).getTooltip();
        if (tooltip.isEmpty()) return;
        Font font = Minecraft.getInstance().font;
        Component text = Component.literal("[?]");
        gui.drawString(font, text, 0,0, 0x888888, true);
    }

    @WrapOperation(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lvazkii/botania/api/recipe/ManaInfusionRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V",
    at = @At(value = "INVOKE", target = "Lmezz/jei/api/gui/builder/IRecipeSlotBuilder;addItemStacks(Ljava/util/List;)Lmezz/jei/api/gui/builder/IIngredientAcceptor;"), remap = false)
    private IIngredientAcceptor checkForFluidCatalyst(IRecipeSlotBuilder instance, List<ItemStack> list, Operation<IIngredientAcceptor> original, @Local(argsOnly = true) ManaInfusionRecipe recipe){
        if(recipe.getRecipeCatalyst() != null) {
            if(recipe.getRecipeCatalyst().getDisplayed().get(0).getBlock() instanceof LiquidBlock liquid){
               return instance.addFluidStack(liquid.getFluid().getSource(), 1000);
            }
        }
        return original.call(instance, list);
    }


    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lvazkii/botania/api/recipe/ManaInfusionRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V", at = @At("TAIL"), remap = false)
    private void addCatalystOutput(IRecipeLayoutBuilder builder, ManaInfusionRecipe recipe, IFocusGroup focusGroup, CallbackInfo ci){
        Map<StateIngredient, Float> replacements = ((IInfusionRecipe)recipe).getCatalystReplacements();
        if(replacements.isEmpty()) return;
        float totalChance = replacements.values().stream().reduce(0f, Float::sum);
        AtomicInteger placed = new AtomicInteger();
        replacements.forEach((output, chance) ->{
            int posY = 0;
            if(placed.get()%2 != 0) posY = 22;
            else posY = replacements.size() - placed.get() > 1 ? 3 : 12;
            int posX = 113 + (placed.get()/2)*18;
            if(output.getDisplayed().get(0).getBlock() instanceof LiquidBlock liquid){
                builder.addSlot(RecipeIngredientRole.OUTPUT, posX, posY)
                        .addFluidStack(liquid.getFluid().getSource(), 1000)
                        .addTooltipCallback((recipeSlotView, tooltip) -> {
                            tooltip.add(Component.translatable("compressedbotanics.gui.catalyst_tooltip").withStyle(ChatFormatting.GREEN));
                            tooltip.add(Component.translatable("compressedbotanics.gui.catalyst_chance").append(OrechidUIHelper.getPercentageComponent(chance / totalChance)).withStyle(ChatFormatting.GOLD));
                        });
            }
            else {
                builder.addSlot(RecipeIngredientRole.OUTPUT, posX, posY)
                        .addItemStacks(output.getDisplayedStacks())
                        .addTooltipCallback((recipeSlotView, tooltip) -> {
                            tooltip.add(Component.translatable("compressedbotanics.gui.catalyst_chance").append(OrechidUIHelper.getPercentageComponent(chance / totalChance)).withStyle(ChatFormatting.GOLD));
                        });
            }
            placed.getAndIncrement();
        });
        //builder.addSlot(RecipeIngredientRole.OUTPUT, 113, 12)
    }



    public List<Component> getTooltipStrings(Object obj, IRecipeSlotsView slots, double mouseX, double mouseY){
        List<Component> output = new ArrayList<>();
        if(obj instanceof ManaInfusionRecipe recipe) {
            String tooltipID = ((IInfusionRecipe) recipe).getTooltip();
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
