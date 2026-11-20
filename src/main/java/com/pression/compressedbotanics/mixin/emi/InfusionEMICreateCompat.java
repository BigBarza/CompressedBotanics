package com.pression.compressedbotanics.mixin.emi;

import com.simibubi.create.compat.jei.category.animations.AnimatedBlazeBurner;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.client.integration.emi.ManaInfusionEmiRecipe;

import java.util.List;

import static com.simibubi.create.AllItems.BLAZE_CAKE;

@Mixin(ManaInfusionEmiRecipe.class)
public class InfusionEMICreateCompat {

    @Unique
    private BlazeBurnerBlock.HeatLevel heat = null;
    @Unique
    private final AnimatedBlazeBurner heater = new AnimatedBlazeBurner();

    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void captureHeatLevel(ManaInfusionRecipe recipe, CallbackInfo ci){
        if(recipe.getRecipeCatalyst() == null) return;
        List<BlockState> catalystStates = recipe.getRecipeCatalyst().getDisplayed();
        if(!catalystStates.isEmpty()){
            for(BlockState state : catalystStates){
                if(state.getBlock() instanceof BlazeBurnerBlock){
                    heat = state.getValue(BlazeBurnerBlock.HEAT_LEVEL);
                    return;
                }
            }
        }
    }


    @Inject(method = "addWidgets", at = @At("TAIL"), remap = false)
    private void addBlaze(WidgetHolder widgets, CallbackInfo ci){
        if(heat == null) return;
        widgets.addDrawable(heat == BlazeBurnerBlock.HeatLevel.SEETHING ? 4: 13,26, 16, 16, (gui, x, y, delta) -> {
            gui.pose().pushPose();
            gui.pose().scale(0.5f,0.5f,1f);
            heater.withHeat(heat).draw(gui, 0, 0);
            gui.pose().popPose();
        });
        if(heat == BlazeBurnerBlock.HeatLevel.SEETHING){
            widgets.addSlot(EmiStack.of(BLAZE_CAKE.asStack()), 19,31).catalyst(true).drawBack(false);
        }
    }




}
