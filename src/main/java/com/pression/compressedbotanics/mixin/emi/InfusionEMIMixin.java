package com.pression.compressedbotanics.mixin.emi;

import com.mojang.datafixers.util.Pair;
import com.pression.compressedbotanics.compat.emi.EmiWeightedSlotWidget;
import com.pression.compressedbotanics.mixin_interface.IInfusionRecipe;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.SlotWidget;
import dev.emi.emi.api.widget.WidgetHolder;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.block.LiquidBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.api.recipe.StateIngredient;
import vazkii.botania.client.integration.emi.ManaInfusionEmiRecipe;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(ManaInfusionEmiRecipe.class)
public class InfusionEMIMixin {

    @Unique
    private String tooltip = "";
    @Unique
    private List<Pair<EmiIngredient, Float>> replacements = new ArrayList<>();


    //addWidgets doesn't hold the actual recipe, so any extra data must be captured here
    @Inject(method = "<init>", at = @At("TAIL"), remap = false)
    private void captureTooltip(ManaInfusionRecipe recipe, CallbackInfo ci){
        tooltip = ((IInfusionRecipe)recipe).getTooltip();
        Map<StateIngredient, Float> map = ((IInfusionRecipe)recipe).getCatalystReplacements();
        map.forEach((ingredient, chance) -> {
            if(ingredient.getDisplayed().get(0).getBlock() instanceof LiquidBlock liquid){
                replacements.add(Pair.of(EmiStack.of(liquid.getFluid().getSource()), chance));
            } else replacements.add(Pair.of(EmiIngredient.of(ingredient.getDisplayed().stream().map(s -> EmiStack.of(s.getBlock())).toList()), chance));
        });
    }

    //EMI doesn't quite recognize fluid blockstates properly. this turns them into a fluid EmiStack instead.
    @Redirect(method = "lambda$new$0", at = @At(value = "INVOKE", target = "Ldev/emi/emi/api/stack/EmiStack;of(Lnet/minecraft/world/level/ItemLike;)Ldev/emi/emi/api/stack/EmiStack;"), remap = false)
    private static EmiStack checkForFluidCatalyst(ItemLike item){
        if(item instanceof LiquidBlock block){
            return EmiStack.of(block.getFluid().getSource());
        }
        return EmiStack.of(item);
    }

    //This is to give the slight extra spacing needed to fit in the catalyst nicely.
    @Inject(method = "getDisplayWidth", at = @At("HEAD"), cancellable = true, remap = false)
    private void widenForCatalyst(CallbackInfoReturnable<Integer> cir){
        if(!replacements.isEmpty()) cir.setReturnValue(118);
    }

    //This adds the tooltip icon, if a tooltip is present.
    @Inject(method = "addWidgets", at = @At("TAIL"), remap = false)
    private void addTooltip(WidgetHolder widgets, CallbackInfo ci){
        if(!tooltip.isEmpty()){
            Component text = Component.literal("[?]");
            Font font = Minecraft.getInstance().font;
            widgets.addText(text, 0,0,0x888888, true);
            widgets.addTooltipText(List.of(Component.translatable(tooltip)), 0,0, font.width(text.getVisualOrderText()), font.lineHeight);
        }
        if(!replacements.isEmpty()){
            SlotWidget slot = new EmiWeightedSlotWidget(replacements, 100,13);
            widgets.add(slot).drawBack(false);
        }

    }

}
