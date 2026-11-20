package com.pression.compressedbotanics.mixin.infusion;

import com.pression.compressedbotanics.mixin_interface.IInfusionTooltip;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import vazkii.botania.common.crafting.ManaInfusionRecipe;

@Mixin(ManaInfusionRecipe.class)
public class InfusionRecipeMixin implements IInfusionTooltip {

    @Unique
    private String tooltip = "";

    @Override
    public String getTooltip() {
        return tooltip;
    }

    @Override
    public void setTooltip(String tooltip) {
        this.tooltip = tooltip;
    }
}
