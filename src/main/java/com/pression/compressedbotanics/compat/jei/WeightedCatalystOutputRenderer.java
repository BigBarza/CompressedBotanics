package com.pression.compressedbotanics.compat.jei;

import com.mojang.datafixers.util.Pair;
import mezz.jei.api.ingredients.IIngredientRenderer;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import vazkii.botania.api.recipe.StateIngredient;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class WeightedCatalystOutputRenderer implements IIngredientRenderer<ItemStack> {

    private final List<Pair<StateIngredient, Float>> replacements = new ArrayList<>();
    private final float totalChance;
    private final RandomSource rng = RandomSource.create();

    public WeightedCatalystOutputRenderer(Map<StateIngredient, Float> outputs){
        outputs.forEach(((stateIngredient, aFloat) -> {
            replacements.add(Pair.of(stateIngredient, aFloat));
        }));
        this.totalChance = replacements.stream().map(Pair::getSecond).reduce(0f, Float::sum);
    }


    @Override
    public void render(GuiGraphics guiGraphics, ItemStack ingredient) {
        guiGraphics.renderItem(replacements.get(rollIndex()).getFirst().getDisplayedStacks().get(0), 0, 0);
    }

    @Override
    public List<Component> getTooltip(ItemStack ingredient, TooltipFlag tooltipFlag) {
        return List.of();

    }


    private int rollIndex(){
        return (int) (System.currentTimeMillis() / 1333 % replacements.size());
    }


}
