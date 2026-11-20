package com.pression.compressedbotanics.mixin.infusion;

import com.google.gson.JsonObject;
import com.pression.compressedbotanics.mixin_interface.IInfusionTooltip;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.common.crafting.ManaInfusionRecipe;

@Mixin(ManaInfusionRecipe.Serializer.class)
public class InfusionRecipeSerializerMixin {
    @Inject(method = "fromJson(Lnet/minecraft/resources/ResourceLocation;Lcom/google/gson/JsonObject;)Lvazkii/botania/common/crafting/ManaInfusionRecipe;", at = @At("RETURN"), remap = false, cancellable = true)
    private void tooltipFromJson(ResourceLocation id, JsonObject json, CallbackInfoReturnable<ManaInfusionRecipe> cir){
        if(json.has("tooltip")){
            ManaInfusionRecipe recipe = cir.getReturnValue();
            ((IInfusionTooltip)recipe).setTooltip(GsonHelper.getAsString(json, "tooltip"));
            cir.setReturnValue(recipe);
        }
    }

    @Inject(method = "fromNetwork(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/FriendlyByteBuf;)Lvazkii/botania/common/crafting/ManaInfusionRecipe;", at = @At("RETURN"), remap = false, cancellable = true)
    private void tooltipFromNetwork(ResourceLocation id, FriendlyByteBuf buf, CallbackInfoReturnable<ManaInfusionRecipe> cir){
        String tooltip = buf.readUtf();
        ManaInfusionRecipe recipe = cir.getReturnValue();
        ((IInfusionTooltip)recipe).setTooltip(tooltip);
        cir.setReturnValue(recipe);
    }

    @Inject(method = "toNetwork(Lnet/minecraft/network/FriendlyByteBuf;Lvazkii/botania/common/crafting/ManaInfusionRecipe;)V", at = @At("TAIL"), remap = false)
    private void tooltipToNetwork(FriendlyByteBuf buf, ManaInfusionRecipe recipe, CallbackInfo ci){
        String tooltip = ((IInfusionTooltip) recipe).getTooltip();
        buf.writeUtf(tooltip);
    }


}