package com.pression.compressedbotanics.mixin_interface;

import vazkii.botania.api.recipe.StateIngredient;

import java.util.Map;

public interface IInfusionRecipe {
    String getTooltip();
    void setTooltip(String tooltip);
    Map<StateIngredient, Float> getCatalystReplacements();
    void setCatalystReplacements(Map<StateIngredient, Float> map);
}
