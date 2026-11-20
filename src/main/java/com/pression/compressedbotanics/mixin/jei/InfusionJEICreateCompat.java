package com.pression.compressedbotanics.mixin.jei;

import com.simibubi.create.AllItems;
import com.simibubi.create.compat.jei.category.animations.AnimatedBlazeBurner;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.RecipeIngredientRole;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.client.integration.jei.ManaPoolRecipeCategory;

import javax.annotation.Nullable;
import java.util.List;

@Mixin(ManaPoolRecipeCategory.class)
public class InfusionJEICreateCompat {

    @Unique
    private final AnimatedBlazeBurner heater = new AnimatedBlazeBurner();

    @Inject(method = "draw(Lvazkii/botania/api/recipe/ManaInfusionRecipe;Lmezz/jei/api/gui/ingredient/IRecipeSlotsView;Lnet/minecraft/client/gui/GuiGraphics;DD)V", at = @At("TAIL"), remap = false)
    private void drawBlaze(ManaInfusionRecipe recipe, IRecipeSlotsView slotsView, GuiGraphics gui, double mouseX, double mouseY, CallbackInfo ci){
        BlazeBurnerBlock.HeatLevel heat = getHeat(recipe);
        if(heat == null) return;
        gui.pose().pushPose();
        gui.pose().scale(0.5f, 0.5f, 1f);
        heater.withHeat(heat).draw(gui, heat == BlazeBurnerBlock.HeatLevel.SEETHING ? 28: 46, 47);
        gui.pose().popPose();
    }

    @Inject(method = "setRecipe(Lmezz/jei/api/gui/builder/IRecipeLayoutBuilder;Lvazkii/botania/api/recipe/ManaInfusionRecipe;Lmezz/jei/api/recipe/IFocusGroup;)V", at = @At("TAIL"), remap = false)
    private void addBlazeCake(IRecipeLayoutBuilder builder, ManaInfusionRecipe recipe, IFocusGroup focusGroup, CallbackInfo ci){
        BlazeBurnerBlock.HeatLevel heat = getHeat(recipe);
        if(heat == null) return;
        if(heat == BlazeBurnerBlock.HeatLevel.SEETHING){
            builder.addSlot(RecipeIngredientRole.CATALYST, 31,30).addItemStack(AllItems.BLAZE_CAKE.asStack());
        }
    }


    @Nullable @Unique
    private BlazeBurnerBlock.HeatLevel getHeat(ManaInfusionRecipe recipe){
        if(recipe.getRecipeCatalyst() == null) return null;
        List<BlockState> states = recipe.getRecipeCatalyst().getDisplayed();
        if(states.isEmpty()) return null;
        for(BlockState state : states){
            if(state.getBlock() instanceof BlazeBurnerBlock){
                return state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
            }
        }
        return null;
    }


}
