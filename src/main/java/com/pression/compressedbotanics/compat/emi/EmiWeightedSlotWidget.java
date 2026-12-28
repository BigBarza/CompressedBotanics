package com.pression.compressedbotanics.compat.emi;

import com.mojang.datafixers.util.Pair;
import dev.emi.emi.EmiPort;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.widget.SlotWidget;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.inventory.tooltip.ClientTooltipComponent;
import net.minecraft.network.chat.Component;
import vazkii.botania.client.integration.shared.OrechidUIHelper;

import java.util.List;

public class EmiWeightedSlotWidget extends SlotWidget {

    private final List<Pair<EmiIngredient, Float>> outputs;
    private final float totalChance;

    public EmiWeightedSlotWidget(List<Pair<EmiIngredient,Float>> outputs, int x, int y) {
        super(EmiIngredient.of(outputs.stream().map(Pair::getFirst).toList()), x, y);
        this.outputs = outputs;
        this.totalChance = outputs.stream().map(Pair::getSecond).reduce(0f, Float::sum);
    }

    @Override
    public EmiIngredient getStack(){
        return outputs.get(rollIndex()).getFirst();
    }

    @Override
    public List<ClientTooltipComponent> getTooltip(int mouseX, int mouseY) {
        List<ClientTooltipComponent> list = super.getTooltip(mouseX, mouseY);
        list.add(1, ClientTooltipComponent.create(EmiPort.ordered(Component.translatable("compressedbotanics.gui.catalyst_tooltip").withStyle(ChatFormatting.GREEN))));
        list.add(2, ClientTooltipComponent.create(EmiPort.ordered(Component.translatable("compressedbotanics.gui.catalyst_chance").append(OrechidUIHelper.getPercentageComponent(outputs.get(rollIndex()).getSecond()/totalChance)).withStyle(ChatFormatting.GOLD))));
        return list;
    }


    private int rollIndex(){
        return (int) (System.currentTimeMillis() / 1333 % outputs.size());
    }



}
