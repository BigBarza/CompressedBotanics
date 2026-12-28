package com.pression.compressedbotanics.mixin.infusion;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.pression.compressedbotanics.CompressedBotanics;
import com.pression.compressedbotanics.mixin_interface.IInfusionRecipe;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.GsonHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import vazkii.botania.api.recipe.StateIngredient;
import vazkii.botania.common.crafting.ManaInfusionRecipe;
import vazkii.botania.common.crafting.StateIngredientHelper;

import java.util.HashMap;
import java.util.Map;

@Mixin(ManaInfusionRecipe.Serializer.class)
public class InfusionRecipeSerializerMixin {
    @Inject(method = "fromJson(Lnet/minecraft/resources/ResourceLocation;Lcom/google/gson/JsonObject;)Lvazkii/botania/common/crafting/ManaInfusionRecipe;", at = @At("RETURN"), remap = false, cancellable = true)
    private void tooltipFromJson(ResourceLocation id, JsonObject json, CallbackInfoReturnable<ManaInfusionRecipe> cir){
        ManaInfusionRecipe recipe = cir.getReturnValue();
        if(json.has("tooltip")){
            ((IInfusionRecipe)recipe).setTooltip(GsonHelper.getAsString(json, "tooltip"));
        }
        if(json.has("catalyst_output")){
            JsonElement outputs = json.get("catalyst_output");
            if(outputs.isJsonArray()){
                Map<StateIngredient, Float> map = new HashMap<>();
                outputs.getAsJsonArray().forEach(output -> {
                    if(!output.isJsonObject() || !output.getAsJsonObject().has("chance") || !output.getAsJsonObject().has("replacement")){
                        CompressedBotanics.LOGGER.error("Catalyst replacement should be an object with a float 'chance' and a blockstate ingredient 'replacement'");
                    }else{
                        float chance = GsonHelper.getAsFloat(output.getAsJsonObject(), "chance");
                        StateIngredient replacement = StateIngredientHelper.deserialize(GsonHelper.getAsJsonObject(output.getAsJsonObject(), "replacement"));
                        map.put(replacement, chance);
                    }
                });
                ((IInfusionRecipe)recipe).setCatalystReplacements(map);
            } else if (outputs.isJsonObject() && outputs.getAsJsonObject().has("type")) {
                Map<StateIngredient, Float> map = new HashMap<>();
                map.put(StateIngredientHelper.deserialize(outputs.getAsJsonObject()), 1f);
                ((IInfusionRecipe)recipe).setCatalystReplacements(map);

            }
        }
        cir.setReturnValue(recipe);
    }

    @Inject(method = "fromNetwork(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/network/FriendlyByteBuf;)Lvazkii/botania/common/crafting/ManaInfusionRecipe;", at = @At("RETURN"), remap = false, cancellable = true)
    private void tooltipFromNetwork(ResourceLocation id, FriendlyByteBuf buf, CallbackInfoReturnable<ManaInfusionRecipe> cir){
        String tooltip = buf.readUtf();
        ManaInfusionRecipe recipe = cir.getReturnValue();
        ((IInfusionRecipe)recipe).setTooltip(tooltip);
        Map<StateIngredient, Float> map = new HashMap<>();
        int entries = buf.readInt();
        if(entries > 0){
            for(int i = 0; i<entries; i++){
                StateIngredient ingredient = StateIngredientHelper.read(buf);
                float chance = buf.readFloat();
                map.put(ingredient, chance);
            }
            ((IInfusionRecipe)recipe).setCatalystReplacements(map);
        }
        cir.setReturnValue(recipe);
    }

    @Inject(method = "toNetwork(Lnet/minecraft/network/FriendlyByteBuf;Lvazkii/botania/common/crafting/ManaInfusionRecipe;)V", at = @At("TAIL"), remap = false)
    private void tooltipToNetwork(FriendlyByteBuf buf, ManaInfusionRecipe recipe, CallbackInfo ci){
        String tooltip = ((IInfusionRecipe) recipe).getTooltip();
        buf.writeUtf(tooltip);
        Map<StateIngredient, Float> replacements = ((IInfusionRecipe)recipe).getCatalystReplacements();
        buf.writeInt(replacements.size());
        replacements.forEach((ingredient, chance) ->{
            ingredient.write(buf);
            buf.writeFloat(chance);
        });

    }


}