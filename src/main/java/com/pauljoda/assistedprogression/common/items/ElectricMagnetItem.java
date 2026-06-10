package com.pauljoda.assistedprogression.common.items;

import com.pauljoda.nucleus.capabilities.energy.EnergyBank;
import com.pauljoda.nucleus.util.EnergyUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.transfer.access.ItemAccess;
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
 * @since 6/5/2022
 */
public class ElectricMagnetItem extends MagnetItem {
    // Variables
    private ItemStack heldStack;
    private EnergyBank localEnergy;

    // Max energy storage
    public static final int ENERGY_CAPACITY = 32000;

    // How much energy to drain per tick of use
    private static final int DRAIN_PER_TICK = 10;

    public ElectricMagnetItem(Properties properties) {
        super(properties);
        // Set as less destructive
        isCheapMagnet = false;
    }

    @Override
    protected void onMagnetize(ItemStack stack) {
        var energy = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        if(energy != null) {
            try (var transaction = Transaction.openRoot()) {
                energy.extract(DRAIN_PER_TICK, transaction);
                transaction.commit();
            }
        }
    }

    @Override
    protected boolean canMagnetize(ItemStack stack) {
        var hasEnergy = false;
        var energyStorage = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        if(energyStorage == null) return false;
        hasEnergy = energyStorage.getAmountAsLong() > 0;
        return super.canMagnetize(stack) && hasEnergy;
    }

    /*******************************************************************************************************************
     * Item                                                                                                            *
     *******************************************************************************************************************/

    @Override
    public int getBarWidth(ItemStack stack) {
        var energyItem = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        if(energyItem != null) {
            return (int) Math.min(13 * energyItem.getAmountAsLong() / energyItem.getCapacityAsLong(), 13);
        }
        return super.getBarWidth(stack);
    }

    @Override
    public int getBarColor(@NotNull ItemStack stack) {
        return 16733525;
    }

    public boolean isDamaged(ItemStack stack) {
        var energyCapability = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        if(energyCapability == null)
            return super.isDamaged(stack);
        return energyCapability.getAmountAsLong() != energyCapability.getCapacityAsLong();
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        var e = stack.getCapability(Capabilities.Energy.ITEM, ItemAccess.forStack(stack));
        return e == null ? super.isBarVisible(stack) : e.getAmountAsLong() != e.getCapacityAsLong();
    }

    public void appendHoverText(@NotNull ItemStack stack, @Nullable Level level,
                                @NotNull List<Component> toolTip, @NotNull TooltipFlag advanced) {
        EnergyUtils.addToolTipInfo(stack, toolTip);
    }
}
