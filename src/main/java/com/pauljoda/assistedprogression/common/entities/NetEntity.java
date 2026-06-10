package com.pauljoda.assistedprogression.common.entities;

import com.pauljoda.assistedprogression.lib.Registration;
import com.pauljoda.assistedprogression.util.ItemStackData;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.boss.enderdragon.EnderDragon;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.throwableitemprojectile.ThrowableItemProjectile;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.phys.EntityHitResult;
import org.jetbrains.annotations.NotNull;

/**
 * This file was created for Nucleus
 * <p>
 * Nucleus is licensed under the
 * Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License:
 * http://creativecommons.org/licenses/by-nc-sa/4.0/
 *
 * @author Paul Davis - pauljoda
 * @since 6/10/2022
 */
public class NetEntity extends ThrowableItemProjectile {

    public NetEntity(EntityType<? extends ThrowableItemProjectile> entityType,
                     Level level) {
        super(entityType, level);
    }

    public NetEntity(Level level, LivingEntity entity) {
        super(com.pauljoda.assistedprogression.lib.Registration.NET_ENTITY.get(), entity, level, new ItemStack(com.pauljoda.assistedprogression.lib.Registration.NET_ITEM.get()));
    }

    @Override
    protected @NotNull Item getDefaultItem() {
        return com.pauljoda.assistedprogression.lib.Registration.NET_ITEM.get();
    }

    public static boolean canCaptureEntity(net.minecraft.world.entity.Entity entity) {
        return entity instanceof LivingEntity &&
                !(entity instanceof Player) &&
                !(entity instanceof EnderDragon) &&
                !(entity instanceof WitherBoss);
    }

    @Override
    protected void onHitEntity(@NotNull EntityHitResult result) {
        if(!level().isClientSide()) {
            var stack = new ItemStack(com.pauljoda.assistedprogression.lib.Registration.NET_ITEM.get(), 1);
            var entity = result.getEntity();

            // If hit a valid target, add tag
            if(canCaptureEntity(entity)) {
                var livingEntity = (LivingEntity) entity;
                var output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, level().registryAccess());
                livingEntity.save(output);
                CompoundTag tag = output.buildResult();
                tag.putString("type", BuiltInRegistries.ENTITY_TYPE.getKey(livingEntity.getType()).toString());
                livingEntity.remove(RemovalReason.KILLED);

                ItemStackData.setTag(stack, tag);
            }

            // Spawn item, with or without tag
            var itemEntity = new ItemEntity(level(), entity.getX(), entity.getY(), entity.getZ(), stack);
            level().addFreshEntity(itemEntity);
        }
        if (level() instanceof ServerLevel serverLevel) {
            this.kill(serverLevel);
        } else {
            this.discard();
        }
    }
}
