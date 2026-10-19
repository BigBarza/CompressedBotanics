package com.pression.compressedbotanics.mixin;

import com.pression.compressedbotanics.pebble.PebbleItem;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;
import vazkii.botania.common.item.BotaniaItems;

@Mixin(BotaniaItems.class)
public abstract class PebbleRegistryMixin {

    @Shadow(remap = false)
    private static <T extends Item> T make(ResourceLocation id, T item){
        return null;
    }

    @Redirect(method = "<clinit>", remap = false, at = @At(value = "NEW", target = "Lnet/minecraft/world/item/Item;", ordinal = 13))
    private static Item swapItem(Item.Properties properties){
        return new PebbleItem(BotaniaItems.defaultBuilder());

    }

/*
    @Redirect(method = "<clinit>", remap = false, at = @At(value = "INVOKE", target = "Lvazkii/botania/common/item/BotaniaItems;make(Lnet/minecraft/resources/ResourceLocation;Lnet/minecraft/world/item/Item;)Lnet/minecraft/world/item/Item;"))
    private static Item swapItemClass(ResourceLocation id, Item item){
        if(id.equals(PEBBLE_RL)){
            return make(id, new PebbleItem(BotaniaItems.defaultBuilder()));
        }
        else return make(id, item);
    }
*/
}
