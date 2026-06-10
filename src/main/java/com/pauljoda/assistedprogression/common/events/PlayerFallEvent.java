package com.pauljoda.assistedprogression.common.events;

import com.pauljoda.assistedprogression.lib.Registration;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingFallEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;

/**
 * This file was created for Nucleus
 * <p>
 * Nucleus is licensed under the
 * Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License:
 * http://creativecommons.org/licenses/by-nc-sa/4.0/
 *
 * @author Paul Davis - pauljoda
 * @since 6/6/2022
 */
@EventBusSubscriber
public class PlayerFallEvent {

    private static final Vec3 STILL_VECTOR = new Vec3(0, 0, 0);

    @SubscribeEvent
    public static void playerFall(PlayerTickEvent.Post event) {
        if (event.getEntity() instanceof Player player &&
                player.level().isClientSide()) {
            if (!player.isFallFlying() &&
                    !player.getItemBySlot(EquipmentSlot.FEET).isEmpty() &&
                    player.getItemBySlot(EquipmentSlot.FEET).getItem() == Registration.PARASHOES_ITEM.get() &&
                    player.fallDistance > 2 &&
                    player.getDeltaMovement().y < -0.35D) {
                player.setDeltaMovement(player.getDeltaMovement().x, -0.35D, player.getDeltaMovement().z);
            }

            if (player.horizontalCollision &&
                    player.getInventory().contains(stack -> stack.getItem() == Registration.CLIMBING_GLOVES_ITEM.get())) {
                var currentDelta = player.getDeltaMovement();
                player.setDeltaMovement(currentDelta.x,
                        player.isShiftKeyDown() ? 0.0D : (!currentDelta.equals(STILL_VECTOR) ? 0.35D : currentDelta.y),
                        currentDelta.z);
            }
        }
    }

    @SubscribeEvent
    public static void playerFallDamage(LivingFallEvent event) {
        if (event.getEntity() instanceof Player player &&
                !player.level().isClientSide() &&
                !player.getItemBySlot(EquipmentSlot.FEET).isEmpty() &&
                player.getItemBySlot(EquipmentSlot.FEET).getItem() == Registration.PARASHOES_ITEM.get() &&
                event.getDistance() >= 2.0F) {
            event.setDistance(0.0F);
            player.getItemBySlot(EquipmentSlot.FEET).hurtAndBreak(1, player, EquipmentSlot.FEET);
        }
    }
}
