package com.pression.compressedbotanics.mixin.infusion;

import com.pression.compressedbotanics.mixin_interface.IInfusionRecipe;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import vazkii.botania.api.recipe.StateIngredient;
import vazkii.botania.common.crafting.ManaInfusionRecipe;

import java.util.HashMap;
import java.util.Map;

@Mixin(ManaInfusionRecipe.class)
public class InfusionRecipeMixin implements IInfusionRecipe {

    @Unique
    private String tooltip = "";

    @Unique
    private final Map<StateIngredient, Float> catalystReplacements = new HashMap<>();

    @Override
    public String getTooltip() {
        return tooltip;
    }

    @Override
    public void setTooltip(String tooltip) {
        this.tooltip = tooltip;
    }

    @Override
    public Map<StateIngredient, Float> getCatalystReplacements(){
        return catalystReplacements;
    }

    @Override
    public void setCatalystReplacements(Map<StateIngredient, Float> map){
        catalystReplacements.clear();
        catalystReplacements.putAll(map);
    }


}
