package com.pauljoda.assistedprogression.common.items;

import com.pauljoda.assistedprogression.lib.Registration;
import com.pauljoda.nucleus.client.gui.GuiColor;
import com.pauljoda.nucleus.util.ClientUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LiquidBlockContainer;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.SimpleFluidContent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;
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
 * @since 6/6/2022
 */
public class PipetteItem extends BaseItem {

    private static final int CAPACITY = 1000;

    public PipetteItem(Properties properties) {
        super(properties);
    }

    /*******************************************************************************************************************
     * Item                                                                                                            *
     *******************************************************************************************************************/

    @Override
    public InteractionResult use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level.isClientSide())
            return InteractionResult.SUCCESS.heldItemTransformedTo(stack);

        ResourceHandler<FluidResource> pipette = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
        if (pipette == null || !pipette.getResource(0).isEmpty())
            return super.use(level, player, hand);

        var hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.SOURCE_ONLY);
        if (hitResult.getType() == HitResult.Type.BLOCK && fillFromWorld(level, hitResult.getBlockPos(), pipette)) {
            level.playSound(null, hitResult.getBlockPos(), SoundEvents.BUCKET_FILL, SoundSource.BLOCKS, 0.7F, 1.0F);
            return InteractionResult.SUCCESS.heldItemTransformedTo(stack);
        }

        return super.use(level, player, hand);
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Level level = context.getLevel();
        if (level.isClientSide())
            return InteractionResult.PASS;

        ResourceHandler<FluidResource> pipette = stack.getCapability(Capabilities.Fluid.ITEM, ItemAccess.forStack(stack));
        if (pipette == null)
            return InteractionResult.PASS;

        Direction side = context.getClickedFace();
        ResourceHandler<FluidResource> target = level.getCapability(Capabilities.Fluid.BLOCK, context.getClickedPos(), side);

        boolean moved;
        if (target != null) {
            moved = pipette.getResource(0).isEmpty()
                    ? fillFromTarget(target, pipette)
                    : drainIntoTarget(pipette, target);
        } else {
            moved = pipette.getResource(0).isEmpty()
                    ? fillFromWorld(level, context.getClickedPos(), pipette)
                    : drainIntoWorld(level, context, pipette);
        }

        if (moved) {
            level.playSound(null, context.getClickedPos(), SoundEvents.BUCKET_EMPTY, SoundSource.BLOCKS, 0.7F, 1.0F);
            return InteractionResult.SUCCESS;
        }
        return InteractionResult.PASS;
    }

    public static boolean fillFromWorld(Level level, BlockPos pos, ResourceHandler<FluidResource> pipette) {
        var fluidState = level.getFluidState(pos);
        if (!fluidState.isSource() || fluidState.getType() == Fluids.EMPTY)
            return false;

        var resource = FluidResource.of(fluidState.getType());
        try (Transaction tx = Transaction.openRoot()) {
            int inserted = pipette.insert(resource, CAPACITY, tx);
            if (inserted != CAPACITY)
                return false;
            tx.commit();
        }

        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 11);
        return true;
    }

    private static boolean drainIntoWorld(Level level, UseOnContext context, ResourceHandler<FluidResource> pipette) {
        return drainIntoWorld(level, context.getClickedPos(), context.getClickedFace(), context.getPlayer(), pipette);
    }

    public static boolean drainIntoWorld(Level level, BlockPos clickedPos, Direction clickedFace, @Nullable Player player,
                                  ResourceHandler<FluidResource> pipette) {
        var resource = pipette.getResource(0);
        if (resource.isEmpty() || pipette.getAmountAsInt(0) < CAPACITY)
            return false;

        var placePos = level.getBlockState(clickedPos).canBeReplaced() ? clickedPos : clickedPos.relative(clickedFace);
        BlockState placeState = level.getBlockState(placePos);
        var fluid = resource.getFluid();
        var fluidState = fluid.defaultFluidState();
        if (!fluidState.isSource())
            return false;

        boolean placed;
        if (placeState.getBlock() instanceof LiquidBlockContainer container) {
            placed = container.canPlaceLiquid(player, level, placePos, placeState, fluid)
                    && container.placeLiquid(level, placePos, placeState, fluidState);
        } else if (placeState.canBeReplaced() || placeState.getFluidState().isSource()) {
            placed = level.setBlock(placePos, fluidState.createLegacyBlock(), 11);
        } else {
            return false;
        }

        if (!placed)
            return false;

        try (Transaction tx = Transaction.openRoot()) {
            int extracted = pipette.extract(resource, CAPACITY, tx);
            if (extracted == CAPACITY) {
                tx.commit();
                return true;
            }
        }
        return false;
    }

    private static boolean fillFromTarget(ResourceHandler<FluidResource> target, ResourceHandler<FluidResource> pipette) {
        for (int slot = 0; slot < target.size(); slot++) {
            FluidResource resource = target.getResource(slot);
            if (resource.isEmpty())
                continue;

            int amount = Math.min(CAPACITY, target.getAmountAsInt(slot));
            if (amount <= 0)
                continue;

            try (Transaction tx = Transaction.openRoot()) {
                int extracted = target.extract(slot, resource, amount, tx);
                if (extracted <= 0)
                    continue;
                int inserted = pipette.insert(resource, extracted, tx);
                if (inserted == extracted) {
                    tx.commit();
                    return true;
                }
            }
        }
        return false;
    }

    private static boolean drainIntoTarget(ResourceHandler<FluidResource> pipette, ResourceHandler<FluidResource> target) {
        FluidResource resource = pipette.getResource(0);
        if (resource.isEmpty())
            return false;

        int amount = pipette.getAmountAsInt(0);
        if (amount <= 0)
            return false;

        try (Transaction tx = Transaction.openRoot()) {
            int inserted = target.insert(resource, amount, tx);
            if (inserted <= 0)
                return false;
            int extracted = pipette.extract(resource, inserted, tx);
            if (extracted == inserted) {
                tx.commit();
                return true;
            }
        }
        return false;
    }

    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level, @NotNull List<Component> toolTip,
                                @NotNull TooltipFlag advanced) {
        toolTip.add(Component.literal(
                GuiColor.ORANGE +
                        ClientUtils.translate("assisted_progression.text.pipette.fluidStored")));

        SimpleFluidContent fluidContent = stack.getOrDefault(Registration.PIPETTE_FLUID.get(), SimpleFluidContent.EMPTY);
        if (fluidContent.isEmpty()) {
            toolTip.add(Component.literal("  "
                    + ChatFormatting.RED + ClientUtils.translate("assisted_progression.text.pipette.empty")));
        } else {
            var fluid = fluidContent.copy();
            toolTip.add(Component.literal("  " + ChatFormatting.AQUA + fluid.getAmount() + " mB ")
                    .append(fluid.getHoverName()));
        }
    }
}
