package com.pression.compressedbotanics.mixin;

import com.pression.compressedbotanics.CommonConfig;
import net.minecraft.recipebook.ServerPlaceRecipe;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(ServerPlaceRecipe.class)
public class ServerPlaceRecipeMixin {

    @Redirect(method = "clearGrid", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/Slot;set(Lnet/minecraft/world/item/ItemStack;)V"))
    private void blockRedundantClear(Slot slot, ItemStack stack){
        //This should greatly cut down on unnecessary hammering of the recipe manager from the manufactory halo
        if(slot.hasItem() || !CommonConfig.PATCH_CRAFTING_MENU.get()) slot.set(stack);
    }

}
