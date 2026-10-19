package com.pression.compressedbotanics.pebble;

import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;
import vazkii.botania.common.item.BotaniaItems;

public class ThrownPebbleEntity extends ThrowableItemProjectile {

    public static final RandomSource random = RandomSource.create();

    private float power;

    public ThrownPebbleEntity(LivingEntity thrower, float power) {
        super(PebbleRegistry.THROWN_PEBBLE.get(), thrower, thrower.level());
        this.power = power;
    }

    public ThrownPebbleEntity(Level world, double x, double y, double z, float power) {
        super(PebbleRegistry.THROWN_PEBBLE.get(), x, y, z, world);
        this.power = power;
    }

    public ThrownPebbleEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level, float power) {
        super(entityType, level);
        this.power = power;
    }

    public ThrownPebbleEntity(EntityType<? extends ThrowableItemProjectile> entityType, Level level) {
        super(entityType, level);
        this.power = 1;
    }


    @Override
    protected void onHitEntity(@NotNull EntityHitResult hit){
        super.onHitEntity(hit);
        Entity entity = hit.getEntity();
        if(entity instanceof LivingEntity living){

            //Deal between nothing and half a heart of damage
            living.hurt(this.damageSources().thrown(this, this.getOwner()),
                    (random.nextFloat()*2)+(power*2)
            );
        }
        this.discard();
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return BotaniaItems.pebble;
    }
}
