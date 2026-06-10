package com.pauljoda.assistedprogression.common.items;

import com.pauljoda.assistedprogression.util.ItemStackData;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemUseAnimation;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.SpawnerBlockEntity;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.phys.HitResult;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;

/**
 * This file was created for Nucleus
 * <p>
 * Nucleus is licensed under the
 * Creative Commons Attribution-NonCommercial-ShareAlike 4.0 International License:
 * http://creativecommons.org/licenses/by-nc-sa/4.0/
 *
 * @author Paul Davis - pauljoda
 * @since 6/4/2022
 */
public class SpawnerRelocatorItem extends BaseItem{

    public SpawnerRelocatorItem(Properties properties) {
        super(properties);
    }

    @Override
    public @NotNull ItemUseAnimation getUseAnimation(@NotNull ItemStack stack) {
        return ItemUseAnimation.BOW;
    }

    @Override
    public int getUseDuration(@NotNull ItemStack stack, @NotNull LivingEntity user) {
        return 7200;
    }

    /*******************************************************************************************************************
     * Item                                                                                                            *
     *******************************************************************************************************************/

    @Override
    public InteractionResult use(@NotNull Level level, Player player, @NotNull InteractionHand hand) {
        player.startUsingItem(hand);
        return InteractionResult.SUCCESS.heldItemTransformedTo(player.getItemInHand(hand));
    }

    @Override
    public boolean releaseUsing(@NotNull ItemStack stack, @NotNull Level level, @NotNull LivingEntity livingEntity, int timeLeft) {
        if (timeLeft <= 7180 && livingEntity instanceof Player player) {
            // Get what the player is looking at
            var blockHitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.NONE);

            // If it is a block
            if (blockHitResult.getType() == HitResult.Type.BLOCK) {
                // Get the location of the hit
                var pos = new BlockPos(blockHitResult.getBlockPos());

                // If no tag, try and pick up spawner, otherwise place
                if (!ItemStackData.hasTag(stack)) {
                    // Check if we are looking at spawner
                    var blockEntity = level.getBlockEntity(pos);
                    if (blockEntity instanceof SpawnerBlockEntity spawnerBlockEntity) {
                        var tag = spawnerBlockEntity.getUpdateTag(level.registryAccess());
                        ItemStackData.setTag(stack, tag);
                        level.removeBlock(pos, false);
                    }
                } else {
                    var newPosition = pos.relative(blockHitResult.getDirection());
                    if (!level.isEmptyBlock(newPosition)) return false;

                    var tag = ItemStackData.getTag(stack);
                    tag.putInt("x", newPosition.getX());
                    tag.putInt("y", newPosition.getY());
                    tag.putInt("z", newPosition.getZ());
                    level.setBlock(newPosition, Blocks.SPAWNER.defaultBlockState(), 11);
                    var spawnerBlockEntity = (SpawnerBlockEntity) level.getBlockEntity(newPosition);
                    if (spawnerBlockEntity != null) {
                        spawnerBlockEntity.loadWithComponents(TagValueInput.create(ProblemReporter.DISCARDING,
                                level.registryAccess(), tag));
                        spawnerBlockEntity.setChanged();
                        level.sendBlockUpdated(newPosition, level.getBlockState(newPosition), level.getBlockState(newPosition), 3);
                    }
                    ItemStackData.setTag(stack, null);

                    // If not creative, break item
                    if(!player.isCreative())
                        stack.shrink(1);
                }
            }
        }
        return false;
    }

    /*******************************************************************************************************************
     * Display Info                                                                                                    *
     *******************************************************************************************************************/

    @Override
    public boolean isFoil(ItemStack stack) {
        return ItemStackData.hasTag(stack);
    }

    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> toolTip, TooltipFlag advanced) {
        if (ItemStackData.hasTag(stack)) {
            var tag = ItemStackData.getTag(stack);
            var spawnData = tag.getCompound("SpawnData").orElse(new net.minecraft.nbt.CompoundTag());
            var entity = spawnData.getCompound("entity").orElse(new net.minecraft.nbt.CompoundTag());
            var entityType = BuiltInRegistries.ENTITY_TYPE.getValue(Identifier.parse(entity.getString("id").orElse("minecraft:pig")));
            var spawnType = I18n.get(entityType.toString());

            toolTip.add(Component.translatable(
                    I18n.get("assisted_progression.text.spawnerRelocator.type",
                            ChatFormatting.GOLD,
                            ChatFormatting.ITALIC,
                            spawnType)
            ));
        }
    }
}
