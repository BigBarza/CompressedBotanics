package com.pression.compressedbotanics.mixin.infusion;

import com.pression.compressedbotanics.mixin_interface.IInfusionRecipe;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;
import vazkii.botania.api.recipe.ManaInfusionRecipe;
import vazkii.botania.api.recipe.StateIngredient;
import vazkii.botania.common.block.block_entity.mana.ManaPoolBlockEntity;

import java.util.Map;

@Mixin(ManaPoolBlockEntity.class)
public class InfusionCatalystReplacementMixin {

    @Inject(method = "collideEntityItem", at = @At(value = "INVOKE", target = "Lvazkii/botania/common/block/block_entity/mana/ManaPoolBlockEntity;craftingEffect(Z)V"), remap = false, locals = LocalCapture.CAPTURE_FAILSOFT)
    private void checkForCatalystReplacement(ItemEntity item, CallbackInfoReturnable<Boolean> cir, ItemStack stack, ManaInfusionRecipe recipe, int mana, ItemStack output, ItemEntity outputItem){
        ManaPoolBlockEntity self = (ManaPoolBlockEntity)(Object)this;
        IInfusionRecipe recipeData = (IInfusionRecipe) recipe;
        if(recipeData.getCatalystReplacements().isEmpty()) return;
        BlockState newCatalyst = rollCatalystTable(recipeData.getCatalystReplacements());
        assert self.getLevel() != null;
        self.getLevel().setBlock(self.getBlockPos().below(), newCatalyst, 3);
    }

    @Unique
    private BlockState rollCatalystTable(Map<StateIngredient, Float> map){
        RandomSource rng = RandomSource.create();
        float totalChance = map.values().stream().reduce(0f, Float::sum);
        float roll = rng.nextFloat() * totalChance;
        for(Map.Entry<StateIngredient, Float> entry : map.entrySet()){
            roll -= entry.getValue();
            if(roll <= 0){
                BlockState result = entry.getKey().pick(rng);
                return result;
            }
        }
        //This should not happen.
        return map.entrySet().stream().findFirst().get().getKey().pick(rng);
    }


}
