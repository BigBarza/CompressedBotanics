package com.pression.compressedbotanics.pebble;

import com.pression.compressedbotanics.CommonConfig;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;


public class PebbleItem extends Item {

    public static final ResourceLocation PEBBLE_RL = new ResourceLocation("botania", "pebble");

    public PebbleItem (Item.Properties props) {
        super(props);
    }

    public UseAnim getUseAnimation(ItemStack stack) {
        return UseAnim.SPEAR;
    }

    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand){
        ItemStack stack = player.getItemInHand(hand);
        InteractionResultHolder<ItemStack> ret = net.minecraftforge.event.ForgeEventFactory.onArrowNock(stack, level, player, hand, !stack.isEmpty());
        if (ret != null) return ret;
        player.startUsingItem(hand);
        if(!CommonConfig.THROWABLE_PEBBLES.get()) return InteractionResultHolder.fail(stack);
        return InteractionResultHolder.consume(stack);
    }

    public void releaseUsing(ItemStack stack, Level level, LivingEntity entity, int time){
        if(entity instanceof Player player){
            int i = this.getUseDuration(stack) - time;

            //Idk what this does, but i would assume it helps it behave more nicely when other mods define bow behaviours.
            i = net.minecraftforge.event.ForgeEventFactory.onArrowLoose(stack, level, player, i, !stack.isEmpty() || player.getAbilities().instabuild);
            if (i < 0) return;

            float f = BowItem.getPowerForTime(i);
            if(f >= 0.1f && !level.isClientSide){
                ThrownPebbleEntity pebble = new ThrownPebbleEntity(player, f);
                //Adjust f here to make the throw stronger or weaker!
                pebble.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f, f, 10f);
                level.playSound((Player) null, player.getX(), player.getY(), player.getZ(), SoundEvents.SNOWBALL_THROW, SoundSource.PLAYERS, 0.5F, 0.4F / (player.level().getRandom().nextFloat() * 0.4F + 0.8F));
                level.addFreshEntity(pebble);
                if(!player.getAbilities().instabuild){
                    stack.shrink(1);
                    if(stack.isEmpty()) player.getInventory().removeItem(stack);
                }
                player.awardStat(Stats.ITEM_USED.get(this));

            }

        }
    }


}
